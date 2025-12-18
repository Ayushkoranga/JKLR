package org.bisag.JKRevenue.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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

    public TransliterationUtil() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        this.proxyHttpClient = new OkHttpClient.Builder()
                .proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress("10.194.81.44", 8080)))
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    private OkHttpClient getClient() {
        return "dev".equalsIgnoreCase(activeProfile) ? httpClient :proxyHttpClient;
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


    // public Map<String, Object> transliterationText(String iText, String locale, boolean transRev) {
    //     try {
    //         OkHttpClient client = getClient();

    //         String url = HttpUrl.parse(transliterationTextUrl).newBuilder()
    //                 .addQueryParameter("IText", iText)
    //                 .addQueryParameter("Locale", locale)
    //                 .addQueryParameter("Transliteration", "ADDRESS")
    //                 .addQueryParameter("TransRev", String.valueOf(transRev))
    //                 .build()
    //                 .toString();

    //         Request request = new Request.Builder()
    //                 .url(url)
    //                 .get()
    //                 .addHeader("Content-Type", "application/json; charset=utf-8")
    //                 .build();

    //         try (Response response = client.newCall(request).execute()) {
    //             if (!response.isSuccessful()) {
    //                 return Map.of("error", "Request failed with status " + response.code());
    //             }

    //             return Map.of("afterData", response.body().string());
    //         }

    //     } catch (Exception e) {
    //         e.printStackTrace();
    //         return Map.of("error", e.getMessage());
    //     }
    // }


    public Map<String, Object> transliterationText(String iText, String locale, boolean transRev) {
        try {
            OkHttpClient client = getClient();
    
            Map<String, Object> requestBodyMap = new HashMap<>();
            requestBodyMap.put("IText", iText);
            requestBodyMap.put("Locale", locale);
            requestBodyMap.put("Transliteration", "NAME");
            requestBodyMap.put("TransRev", transRev);
    
            String jsonRequestBody = objectMapper.writeValueAsString(requestBodyMap);
    
            RequestBody requestBody = RequestBody.create(
                    jsonRequestBody,
                    MediaType.parse("application/json; charset=utf-8")
            );
    
            Request request = new Request.Builder()
                    .url(transliterationTextUrl)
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
                    
                    return Map.of("afterData", responseBody);
               
            }
    
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", e.getMessage());
        }
    }



    public List<Map<String, Object>> processTransliteration(List<Map<String, Object>> rows, String convertTo,
            boolean transrev) {

        return rows.stream()
                .map(row -> {
                    Map<String, Object> map = objectMapper.convertValue(row, new TypeReference<Map<String, Object>>() {
                    });

                    String owner = map.get("owner_str") == null ? "" : map.get("owner_str").toString();
                    String cultivator = map.get("kast_str") == null ? "" : map.get("kast_str").toString();
                    String hisOwner = map.get("history_owner_str") == null ? ""
                            : map.get("history_owner_str").toString();
                    String hisCultivator = map.get("history_kast_str") == null ? ""
                            : map.get("history_kast_str").toString();
                    String patti = map.get("taraf_patti_nm") == null ? ""
                            : map.get("taraf_patti_nm").toString();
                            String qismZameen = map.get("qism_zameen") == null ? ""
                            : map.get("qism_zameen").toString();

                    // Transliterate each field safely
                    map.put("owner_str", getSafeTransliteration(owner, convertTo, transrev));
                    map.put("kast_str", getSafeTransliteration(cultivator, convertTo, transrev));
                    map.put("history_owner_str", getSafeTransliteration(hisOwner, convertTo, transrev));
                    map.put("history_kast_str", getSafeTransliteration(hisCultivator, convertTo, transrev));
                    map.put("taraf_patti_nm", getSafeTransliteration(patti, convertTo, transrev));
                    map.put("qism_zameen", getSafeTransliteration(qismZameen, convertTo, transrev));
                    

                    return map;
                })
                .collect(Collectors.toList());
    }

    private String getSafeTransliteration(String text, String lang, boolean transrev) {
        if (text == null || text.isBlank()) {
            return text;
        }
        try {
            Map<String, Object> result = transliterationText(text, lang, transrev);
            String afterData = result.get("afterData") == null ? text : result.get("afterData").toString();

            // If API response is quoted JSON string, unquote it safely
            if (afterData.startsWith("\"") && afterData.endsWith("\"")) {
                return new ObjectMapper().readValue(afterData, String.class);
            }

            return afterData;

        } catch (Exception e) {
            e.printStackTrace();
            return text; // fallback to original if anything fails
        }
    }
    
}