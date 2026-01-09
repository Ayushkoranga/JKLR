package org.bisag.JKRevenue.services;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Time;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ElasticService {

    private final ElasticsearchClient client;

    private static final String ELASTICSEARCH_SQL_URL = "http://192.168.0.58:9200/_sql?format=json";

    public ElasticService(ElasticsearchClient client) {
        this.client = client;
    }

    // -------------------- INDEX / DOCUMENT OPERATIONS --------------------

    /** Index a single document */
    public <T> IndexResponse indexDocument(String index, String id, T document) throws IOException {
        return client.index(i -> i
                .index(index)
                .id(id)
                .document(document));
    }

    /** Get a document by ID */
    public <T> Optional<T> getDocument(String index, String id, Class<T> clazz) throws IOException {
        GetResponse<T> response = client.get(g -> g.index(index).id(id), clazz);
        return response.found() ? Optional.of(response.source()) : Optional.empty();
    }

    /** Delete a document by ID */
    public DeleteResponse deleteDocument(String index, String id) throws IOException {
        return client.delete(d -> d.index(index).id(id));
    }

    /** Update a document by ID (partial update) */
    public <T> UpdateResponse<Map> updateDocument(String index, String id, T partialDocument) throws IOException {
        return client.update(u -> u.index(index).id(id).doc(partialDocument), Map.class);
    }

    // -------------------- SEARCH --------------------

    /** Search with query + size limit */
    public <T> List<T> searchDocuments(String index, Query query, Class<T> clazz, int size) throws IOException {
        SearchResponse<T> response = client.search(s -> s
                .index(index)
                .query(query)
                .size(size), clazz);

        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    /** Get the total document count for an index */
    public long countDocuments(String index) throws IOException {
        CountResponse response = client.count(c -> c.index(index));
        return response.count();
    }

    // -------------------- GET ALL DOCUMENTS --------------------

    /**
     * Get all documents from an index in batches
     * Warning: use carefully for very large indexes
     */
    public <T> List<T> getAllDocuments(String index, Class<T> clazz, int batchSize) throws IOException {
        List<T> results = new ArrayList<>();
        int from = 0;
        List<T> batch;

        do {
            batch = searchDocuments(index, null, clazz, from, batchSize);
            results.addAll(batch);
            from += batchSize;
        } while (!batch.isEmpty());

        return results;
    }

    /**
     * Get all documents from an index using the Scroll API (safe for millions of
     * docs)
     */
    public <T> List<T> getAllDocumentsScroll(String index, Class<T> clazz, int batchSize) throws IOException {
        List<T> results = new ArrayList<>();

        // 1️⃣ Initial search with scroll
        SearchResponse<T> searchResponse = client.search(s -> s
                .index(index)
                .size(batchSize)
                .scroll(t -> t.time("2m")), clazz);

        // Store scrollId separately
        String scrollId = searchResponse.scrollId();
        String scrollId2 = null;
        List<Hit<T>> hits = searchResponse.hits().hits();

        // 2️⃣ Loop through all scroll pages
        while (hits != null && !hits.isEmpty()) {
            for (Hit<T> hit : hits) {
                results.add(hit.source());
            }

            // If no more scrollId, break
            if (scrollId == null || scrollId.isEmpty())
                break;

            // Create ScrollRequest using builder explicitly
            ScrollRequest scrollRequest = new ScrollRequest.Builder()
                    .scrollId(scrollId)
                    .scroll(t -> t.time("2m"))
                    .build();

            ScrollResponse<T> scrollResponse = client.scroll(scrollRequest, clazz);

            // Update scrollId and hits for next iteration
            scrollId2 = scrollResponse.scrollId();
            hits = scrollResponse.hits().hits();
        }

        // 3️⃣ Clear scroll context
        if (scrollId2 != null && !scrollId2.isEmpty()) {
            client.clearScroll(c -> c.scrollId(scrollId));
        }

        return results;
    }

    /** Search with pagination */
    public <T> List<T> searchDocuments(String index, Query query, Class<T> clazz, int from, int size)
            throws IOException {
        SearchResponse<T> response = client.search(s -> s
                .index(index)
                .query(query)
                .from(from)
                .size(size), clazz);

        return response.hits().hits().stream()
                .map(Hit::source)
                .collect(Collectors.toList());
    }

    // -------------------- REINDEX --------------------

    /**
     * Reindex documents from one index to another
     * (Fetches documents from sourceIndex and indexes them into targetIndex)
     */
    public void reindex(String sourceIndex, String targetIndex, int batchSize) throws IOException {
        int from = 0;
        List<Map> docs;

        do {
            docs = searchDocuments(sourceIndex, null, Map.class, from, batchSize);
            from += batchSize;

            for (Map<String, Object> doc : docs) {
                String id = doc.get("id") != null ? doc.get("id").toString() : UUID.randomUUID().toString();
                indexDocument(targetIndex, id, doc);
            }
        } while (!docs.isEmpty());
    }

    // -------------------- BULK OPERATIONS --------------------

    /** Bulk index a list of documents */
    public <T> BulkResponse bulkIndex(String index, Map<String, T> idDocumentMap) throws IOException {
        BulkRequest.Builder br = new BulkRequest.Builder();
        idDocumentMap.forEach((id, doc) -> br.operations(op -> op
                .index(idx -> idx.index(index).id(id).document(doc))));
        return client.bulk(br.build());
    }

    // -------------------- HEALTH / PING --------------------

    /** Check if Elasticsearch cluster is alive */
    public boolean ping() throws IOException {
        return client.ping().value();
    }

    /** Get cluster info */
    public Map<String, Object> info() throws IOException {
        var response = client.info();
        Map<String, Object> map = new HashMap<>();
        map.put("clusterName", response.clusterName());
        map.put("clusterUuid", response.clusterUuid());
        map.put("nodeName", response.name());
        map.put("version", response.version().number());
        map.put("buildType", response.version().buildType());
        return map;
    }

    public Map<String,Object> sampleSQL(){
  Map<String, Object> map = new HashMap<>();
    try {
            // Example SQL query
            String sqlQuery = "{ \"query\": \"SELECT count(*) FROM vw_khasra_with_totals LIMIT 5\" }";

            // Create URL object
            URL url = new URL(ELASTICSEARCH_SQL_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            // Configure connection
            conn.setRequestMethod("POST");             // SQL endpoint requires POST
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Write SQL query to request body
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = sqlQuery.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Read response
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line.trim());
                    }
                    System.out.println("Response from Elasticsearch:");
                    System.out.println(response.toString());
                }
            } else {
                System.out.println("Error: HTTP " + responseCode);
            }

            conn.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
  return map;
    }
}
