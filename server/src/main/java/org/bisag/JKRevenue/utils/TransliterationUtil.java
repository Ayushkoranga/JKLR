package org.bisag.JKRevenue.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import jakarta.annotation.PreDestroy;

import static java.util.concurrent.TimeUnit.HOURS;

@Service
public class TransliterationUtil {

    @Autowired
    ObjectMapper objectMapper;

    @Value("${app.jklr.transliterationJson.url}")
    String transliterationJsonUrl;

    @Value("${app.jklr.transliterationText.url}")
    String transliterationTextUrl;

    @Value("${spring.profiles.active}")
    String activeProfile;

    private final OkHttpClient httpClient;
    private final OkHttpClient proxyHttpClient;

    public TransliterationUtil(
            ObjectMapper objectMapper,
            @Value("${app.jklr.transliterationJson.url}") String transliterationJsonUrl,
            @Value("${app.jklr.transliterationText.url}") String transliterationTextUrl,
            @Value("${spring.profiles.active}") String activeProfile) {
        this.objectMapper = objectMapper;
        this.transliterationJsonUrl = transliterationJsonUrl;
        this.transliterationTextUrl = transliterationTextUrl;
        this.activeProfile = activeProfile;

        this.httpClient = buildClient(null);
        this.proxyHttpClient = buildClient(
                new Proxy(Proxy.Type.HTTP, new InetSocketAddress("10.194.81.44", 8080)));
    }

    /*
     * ===========================
     * OkHttp client builder
     * ===========================
     */

    private OkHttpClient buildClient(Proxy proxy) {

        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(200); // for high concurrency
        dispatcher.setMaxRequestsPerHost(50);

        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES))
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS);

        if (proxy != null) {
            builder.proxy(proxy);
        }

        return builder.build();
    }

    private OkHttpClient getClient() {
        return "dev".equalsIgnoreCase(activeProfile)
                ? httpClient
                : proxyHttpClient;
    }

    public Map<String, Object> transliterationJson(Map<String, Object> data) {
        // System.out.println("inside api call...");
        try {

            OkHttpClient client = getClient();
            Object iText = data.get("data");

            // System.out.println("iTEXT: " + iText);

            if (!(iText instanceof List)) {
                System.out.println("Invalid input: 'data' must be a list");
                return Map.of("error", "Invalid input: 'data' must be a list");
            }

            Map<String, Object> requestBodyMap = new HashMap<>();
            requestBodyMap.put("IText", iText);
            requestBodyMap.put("Locale", "ur_in");
            requestBodyMap.put("Transliteration", "ADDRESS");
            requestBodyMap.put("TransRev", true);

            String jsonRequestBody = objectMapper.writeValueAsString(requestBodyMap);

            // System.out.println(jsonRequestBody);

            RequestBody requestBody = RequestBody.create(
                    jsonRequestBody,
                    MediaType.parse("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(transliterationJsonUrl)
                    .post(requestBody)
                    .addHeader("Content-Type", "application/json; charset=utf-8")
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.out.println("HTTP Status: " + response.code());
                    System.out.println("Response Body: " + response.body().string());
                    return Map.of("error", "Request failed with status " + response.code());
                }

                String responseBody = response.body().string();

                // System.out.println("RESPONSE: " + responseBody);

                // Step 1: responseBody is a JSON string wrapping an array, so deserialize to
                // String first
                String innerJsonArray = objectMapper.readValue(responseBody, String.class);

                // Step 2: Now deserialize the inner JSON array string into
                // List<Map<String,Object>>
                List<Map<String, Object>> afterData = objectMapper.readValue(innerJsonArray,
                        new TypeReference<List<Map<String, Object>>>() {
                        });

                // Return wrapped in a map with your desired key, e.g., "afterData"
                return Map.of("afterData", afterData);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", e.getMessage());
        }
    }

    // public Map<String, Object> transliterationText(String iText, String locale,
    // boolean transRev) {
    // try {
    // OkHttpClient client = getClient();

    // String url = HttpUrl.parse(transliterationTextUrl).newBuilder()
    // .addQueryParameter("IText", iText)
    // .addQueryParameter("Locale", locale)
    // .addQueryParameter("Transliteration", "ADDRESS")
    // .addQueryParameter("TransRev", String.valueOf(transRev))
    // .build()
    // .toString();

    // Request request = new Request.Builder()
    // .url(url)
    // .get()
    // .addHeader("Content-Type", "application/json; charset=utf-8")
    // .build();

    // try (Response response = client.newCall(request).execute()) {
    // if (!response.isSuccessful()) {
    // return Map.of("error", "Request failed with status " + response.code());
    // }

    // return Map.of("afterData", response.body().string());
    // }

    // } catch (Exception e) {
    // e.printStackTrace();
    // return Map.of("error", e.getMessage());
    // }
    // }

    // public Map<String, Object> transliterationText(String iText, String locale,
    // boolean transRev) {
    // try {
    // OkHttpClient client = getClient();

    // Map<String, Object> requestBodyMap = new HashMap<>();
    // requestBodyMap.put("IText", iText);
    // requestBodyMap.put("Locale", locale);
    // requestBodyMap.put("Transliteration", "NAME");
    // requestBodyMap.put("TransRev", transRev);

    // String jsonRequestBody = objectMapper.writeValueAsString(requestBodyMap);

    // RequestBody requestBody = RequestBody.create(
    // jsonRequestBody,
    // MediaType.parse("application/json; charset=utf-8")
    // );

    // Request request = new Request.Builder()
    // .url(transliterationTextUrl)
    // .post(requestBody)
    // .addHeader("Content-Type", "application/json; charset=utf-8")
    // .build();

    // try (Response response = client.newCall(request).execute()) {
    // if (!response.isSuccessful()) {
    // System.out.println("HTTP Status: " + response.code());
    // System.out.println("Response Body: " + response.body().string());
    // return Map.of("error", "Request failed with status " + response.code());
    // }

    // String responseBody = response.body().string();

    // return Map.of("afterData", responseBody);

    // }

    // } catch (Exception e) {
    // e.printStackTrace();
    // return Map.of("error", e.getMessage());
    // }
    // }

    // private static final List<String> TRANSLITERATION_FIELDS = List.of(
    // "owner_str",
    // "kast_str",
    // "history_owner_str",
    // "history_kast_str",
    // "taraf_patti_nm",
    // "qism_zameen",
    // "khewat_remark",
    // "khasra_remark",
    // "khata_remark"
    // );

    // public List<Map<String, Object>> processTransliteration(
    // List<Map<String, Object>> rows,
    // String convertTo,
    // boolean transrev
    // ) {
    // return rows.stream()
    // .map(row -> transliterateRow(row, convertTo, transrev))
    // .collect(Collectors.toList());
    // }

    // private Map<String, Object> transliterateRow(
    // Map<String, Object> row,
    // String convertTo,
    // boolean transrev
    // ) {
    // Map<String, Object> map = new HashMap<>(row);

    // for (String field : TRANSLITERATION_FIELDS) {
    // Object raw = map.get(field);

    // // ✅ Skip null, empty, or blank fields
    // if (raw == null) {
    // continue;
    // }

    // String value = raw.toString();
    // if (value.isBlank()) {
    // continue;
    // }

    // map.put(field, getSafeTransliteration(value, convertTo, transrev));
    // }

    // return map;
    // }

    // private String getSafeTransliteration(String text, String lang, boolean
    // transrev) {
    // try {
    // Map<String, Object> result = transliterationText(text, lang, transrev);
    // Object after = result.get("afterData");

    // if (after == null) {
    // return text;
    // }

    // String afterData = after.toString();

    // if (afterData.length() > 1 &&
    // afterData.charAt(0) == '"' &&
    // afterData.charAt(afterData.length() - 1) == '"') {
    // return objectMapper.readValue(afterData, String.class);
    // }

    // return afterData;

    // } catch (Exception e) {
    // // log.warn("Transliteration failed for: {}", text, e);
    // return text;
    // }
    // }

    private static final List<String> TRANSLITERATION_FIELDS = List.of(
            "owner_str",
            "kast_str",
            "history_owner_str",
            "history_kast_str",
            "taraf_patti_nm",
            "qism_zameen",
            "khewat_remark",
            "khasra_remark",
            "khata_remark",
            "mutation_type_list");

    /*
     * ===========================
     * Caffeine Cache
     * ===========================
     */

    private final Cache<String, String> transliterationCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(1, HOURS)
            .build();

    private String cacheKey(String text, String locale, boolean transRev) {
        return locale + "|" + transRev + "|" + text;
    }

    /*
     * ===========================
     * Executor (I/O tuned)
     * ===========================
     */

    private final ExecutorService executor = Executors.newFixedThreadPool(50); // tuned for I/O bound HTTP calls

    @PreDestroy
    public void shutdownExecutor() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /*
     * ===========================
     * Public entry point
     * ===========================
     */

    public List<Map<String, Object>> processTransliteration(
            List<Map<String, Object>> rows,
            String convertTo,
            boolean transrev) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }

        return rows.stream()
                .map(row -> transliterateRow(row, convertTo, transrev))
                .collect(Collectors.toList());
    }

    /*
     * ===========================
     * Row processing
     * ===========================
     */

    private Map<String, Object> transliterateRow(
            Map<String, Object> row,
            String convertTo,
            boolean transrev) {
        Map<String, Object> map = new HashMap<>(row);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (String field : TRANSLITERATION_FIELDS) {
            Object raw = map.get(field);

            if (!(raw instanceof String value) || value.isBlank()) {
                continue;
            }

            CompletableFuture<Void> future = transliterateAsync(value, convertTo, transrev)
                    .thenAccept(result -> map.put(field, result));

            futures.add(future);
        }

        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])).join();

        return map;
    }

    /*
     * ===========================
     * Async wrapper
     * ===========================
     */

    private CompletableFuture<String> transliterateAsync(
            String text,
            String locale,
            boolean transrev) {
        return CompletableFuture.supplyAsync(
                () -> transliterateSafely(text, locale, transrev),
                executor);
    }

    /*
     * ===========================
     * Safe transliteration
     * ===========================
     */

    private String transliterateSafely(
            String text,
            String locale,
            boolean transrev) {
        try {
            String key = cacheKey(text, locale, transrev);

            String cached = transliterationCache.getIfPresent(key);
            if (cached != null) {
                return cached;
            }

            Map<String, Object> result = transliterationText(text, locale, transrev);

            Object after = result.get("afterData");
            if (after == null) {
                return text;
            }

            String afterData = after.toString();

            if (afterData.length() > 1 &&
                    afterData.startsWith("\"") &&
                    afterData.endsWith("\"")) {
                afterData = objectMapper.readValue(afterData, String.class);
            }

            transliterationCache.put(key, afterData);
            return afterData;

        } catch (Exception e) {
            return text;
        }
    }

    /*
     * ===========================
     * HTTP API call
     * ===========================
     */

    public Map<String, Object> transliterationText(
            String iText,
            String locale,
            boolean transRev) throws IOException {

        Map<String, Object> requestBodyMap = Map.of(
                "IText", iText,
                "Locale", locale,
                "Transliteration", "NAME",
                "TransRev", transRev);

        RequestBody requestBody = RequestBody.create(
                objectMapper.writeValueAsString(requestBodyMap),
                MediaType.parse("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(transliterationTextUrl)
                .post(requestBody)
                .build();

        try (Response response = getClient().newCall(request).execute()) {

            if (!response.isSuccessful() || response.body() == null) {
                return Map.of();
            }

            return Map.of("afterData", response.body().string());
        }
    }

    public Object bhashiniTranslation(Map<String, Object> body) throws Exception {

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(1, TimeUnit.HOURS) // wait up to 1 hour to connect
                .writeTimeout(1, TimeUnit.HOURS) // wait up to 1 hour to send the request
                .readTimeout(2, TimeUnit.HOURS) // wait up to 2 hours for the response
                .build();

        ObjectMapper objectMapper = new ObjectMapper();

        String jsonBody = objectMapper.writeValueAsString(body);

        RequestBody requestBody = RequestBody.create(
                jsonBody,
                MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url("https://translation-plugin.bhashini.co.in/v1/translate-text")
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("auth-token",
                        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IldlYl9UcmFuc2xhdGlvbl91dGlsaXR5IiwiaWF0IjoxNTE2MjM5MDIyfQ.9lQKhariTqbASWQzLXpox8wh5MAW6ZrhIgkfJyP7rhU")
                .addHeader("Origin", "http://localhost:3000")
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response.code() +
                        " : " + (response.body() != null ? response.body().string() : ""));
            }

            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, Object.class);
        }
    }
}