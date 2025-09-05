package bkav.com.springboot.services.impl.DataSource;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ElasticsearchServiceImpl {
    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchServiceImpl.class);
    public HashMap<String, Object> searchByKeyword(String esUrl, String indexName, List<String> fieldNames, String keyword, int page, int size) {
        logger.info("searchByKeyword start !");
        HashMap<String, Object> responseMap = new HashMap<>();
        List<Map<String, Object>> results = new ArrayList<>();
        int totalElements = 0;
        int totalPages = 0;

        try {
            int from = page * size;

            // Tạo JSON query
            String queryJson = buildQueryJson(fieldNames, keyword, from, size);
            String url_raw = esUrl + "/" + indexName + "/_search";
            URL url = new URL(url_raw);

            // Kết nối HTTP
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Gửi request body
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = queryJson.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            // Đọc response
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse JSON response
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonResponse = objectMapper.readTree(response.toString());

            // Lấy tổng số bản ghi
            JsonNode totalNode = jsonResponse.path("hits").path("total").path("value");
            if (totalNode.isNumber()) {
                totalElements = totalNode.asInt();
            }

            // Tính tổng số trang
            totalPages = (int) Math.ceil((double) totalElements / size);

            // Lấy danh sách hits
            JsonNode hits = jsonResponse.path("hits").path("hits");
            if (hits.isArray()) {
                for (JsonNode doc : hits) {
                    Map<String, Object> docData = new HashMap<>();
                    JsonNode source = doc.path("_source");

                    // Lấy toàn bộ thông tin của bản ghi
                    docData = objectMapper.convertValue(source, Map.class);

                    results.add(docData);
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }

        // Đưa dữ liệu vào HashMap để trả về
        responseMap.put("object", results);
        responseMap.put("totalElements", totalElements);
        responseMap.put("totalPages", totalPages);
        logger.info("searchByKeyword success !");
        return responseMap;
    }

    private String buildQueryJson(List<String> fieldNames, String keyword, int from, int size) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String fieldsJson = objectMapper.writeValueAsString(fieldNames);
            return "{\n" +
                    "  \"from\": " + from + ",\n" +
                    "  \"size\": " + size + ",\n" +
                    "  \"query\": {\n" +
                    "    \"multi_match\": {\n" +
                    "      \"query\": \"" + keyword + "\",\n" +
                    "      \"fields\": " + fieldsJson + "\n" +
                    "    }\n" +
                    "  }\n" +
                    "}";
        } catch (Exception e) {
            throw new RuntimeException("Error building Elasticsearch query JSON", e);
        }
    }


}
