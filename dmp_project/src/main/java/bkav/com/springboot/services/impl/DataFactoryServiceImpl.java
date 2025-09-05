package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DataFactoryInsertDto;
import bkav.com.springboot.models.Dto.DeleteNifiDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.Jobtitles;
import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataDactoryRepository;
import bkav.com.springboot.services.DataFactoryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.HttpResponse;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.util.concurrent.TimeUnit;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DataFactoryServiceImpl implements DataFactoryService {

    private static final Logger logger = LoggerFactory.getLogger(DataFactoryService.class);

    @Autowired
    private DataDactoryRepository dataDactoryRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    ActivityLogRepository activityLogRepository;

    private String startWithRD = "DataFactory_";
    private static String id;
    private static String name;
    private static String queued;
    private static String read;
    private static String written;

    public static void disableSSLVerification() {
        try {
            // Disable SSL verification
            TrustManager[] trustAllCertificates = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            return null;
                        }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                        }
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                        }
                    }
            };

            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCertificates, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getNiFiAccessToken() throws IOException {
        disableSSLVerification();
        String url = "https://cdc-lgsp.demozone.vn/nifi-api/access/token";
        String username = "admin";
        String password = "admin123456789";

        String urlParameters = "username=" + URLEncoder.encode(username, "UTF-8") +
                "&password=" + URLEncoder.encode(password, "UTF-8");

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(urlParameters.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode < HttpURLConnection.HTTP_BAD_REQUEST)
                ? conn.getInputStream() : conn.getErrorStream();

        try (BufferedReader in = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            return response.toString(); // Trả về token hoặc lỗi
        } finally {
            conn.disconnect();
        }
    }

    public static boolean createProcessGroup(String token, String groupName, float posX, float posY) {
        try {
            // Tạo SSLContext bỏ qua chứng chỉ
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{
                    new X509TrustManager() {
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                        public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    }
            }, new java.security.SecureRandom());

            // Tạo HttpClient bỏ qua SSL
            SSLConnectionSocketFactory socketFactory = new SSLConnectionSocketFactory(
                    sslContext, (hostname, session) -> true);

            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLSocketFactory(socketFactory)
                    .build();

            String url = "https://cdc-lgsp.demozone.vn/nifi-api/process-groups/root/process-groups";

            String jsonBody = "{"
                    + "\"revision\": {\"version\": 0},"
                    + "\"component\": {"
                    + "\"name\": \"" + groupName + "\","
                    + "\"position\": {"
                    + "\"x\": " + posX + ","
                    + "\"y\": " + posY
                    + "}"
                    + "}"
                    + "}";

            HttpPost request = new HttpPost(url);
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Authorization", "Bearer " + token);
            request.setEntity(new StringEntity(jsonBody, "UTF-8"));

            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();

            if (statusCode >= 200 && statusCode < 300) {
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> responseMap = mapper.readValue(response.getEntity().getContent(), Map.class);
                Map<String, Object> component = (Map<String, Object>) responseMap.get("component");
                Map<String, Object> status = (Map<String, Object>) responseMap.get("status");
                Map<String, Object> snapshot = (Map<String, Object>) status.get("aggregateSnapshot");
                name = (String) component.get("name");
                id = (String) component.get("id");
                queued = (String) snapshot.get("queued");
                read = (String) snapshot.get("read");
                written = (String) snapshot.get("written");
                return true;
            } else {
                System.out.println("Failed to create process group. Status: " + statusCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private int getProcessGroupVersion(String token, String groupId) throws Exception {
        disableSSLVerification();
        String urlStr = "https://cdc-lgsp.demozone.vn/nifi-api/process-groups/" + groupId;
        URL url = new URL(urlStr);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Content-Type", "application/json");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new RuntimeException("Failed: HTTP error code : " + responseCode);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder responseBody = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            responseBody.append(inputLine);
        }
        in.close();
        conn.disconnect();

        Pattern pattern = Pattern.compile("\"revision\"\\s*:\\s*\\{[^}]*\"version\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(responseBody.toString());

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        } else {
            throw new RuntimeException("Could not extract version from response");
        }
    }

    private boolean deleteProcessGroup(String token, String groupId, int version) throws Exception {
        disableSSLVerification();
        String deleteUrl = String.format("%s/nifi-api/process-groups/%s?version=%d", "https://cdc-lgsp.demozone.vn", groupId, version);
        URL url = new URL(deleteUrl);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");

        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Content-Type", "application/json");

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            System.out.println("✅ Deleted process group successfully.");
            conn.disconnect();
            return true;
        } else {
            System.out.println("❌ Failed to delete. Response code: " + responseCode);
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            reader.close();
            conn.disconnect();
            return false;
        }
    }



    @Override
    public ResponseEntity<?> getList(String keyword, String id, FactoryType factoryType, int pageIdx, int pageSize, String ip) {
        int type = 1;
        String content = "admin data factory get_list";
        try {
            // Kiểm tra cache trong Redis
            String cacheKey = startWithRD + "page_" + pageIdx + "_size_" + pageSize + "_keyword_" + keyword + "_id_" + id + "_factoryType_" + factoryType;
            Map<String, Object> cachedData = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                List<DataFactory> contentC = (List<DataFactory>) cachedData.get("content");
                long totalElements = (long) cachedData.get("totalElements");
                int totalPages = (int) cachedData.get("totalPages");

                logger.info("Fetching from Redis cache: " + cacheKey);
                return ResponseHelper.getResponses(contentC, totalElements, totalPages, HttpStatus.OK);
            }

            List<DataFactory> results = new ArrayList<>();
            Page<DataFactory> dataFactories = Page.empty();
            Pageable paging = PageRequest.of(pageIdx, pageSize);

            if (id != null) {
                Optional<DataFactory> dataFactory = dataDactoryRepository.findById(id);
                if (!dataFactory.isPresent()) {
                    return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "Id not found"));
                }
                results.add(dataFactory.get());
                dataFactories = new PageImpl<>(results, paging, 1);
            } else if (keyword == null && dataFactories == null) {
                dataFactories = dataDactoryRepository.findAll(paging);
                results = dataFactories.getContent();
            } else {
                dataFactories = dataDactoryRepository.searchByKeywordAndFactoryType(
                        (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null,
                        (factoryType != null) ? factoryType.name() : null,
                        paging
                );
                results = dataFactories.getContent();
            }
            logger.info("get list data factory success from db, page: " + pageIdx + ", size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);

            // Lưu dữ liệu vào Redis
            Map<String, Object> cacheData = new HashMap<>();
            cacheData.put("content", results);
            cacheData.put("totalElements", dataFactories.getTotalElements());
            cacheData.put("totalPages", dataFactories.getTotalPages());
            redisTemplate.opsForValue().set(cacheKey, cacheData, 10, TimeUnit.MINUTES);
            logger.info("Fetching from DB and saving to Redis cache: " + cacheKey);

            return ResponseHelper.getResponses(results, dataFactories.getTotalElements(), dataFactories.getTotalPages(), HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert_data(DataFactoryInsertDto factoryInsertDto, String ip) {
        logger.info("data factory insert_data start !");
        String content = "admin data factory insert";
        int type = 1;
        try {
            DataFactory raw = dataDactoryRepository.findByName(factoryInsertDto.getName());
            if(raw != null){
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Name already exist"));
            }else{
                String token = getNiFiAccessToken();
                boolean insertOnNifi = createProcessGroup(token, factoryInsertDto.getName(), factoryInsertDto.getX(), factoryInsertDto.getY());
                if(insertOnNifi == false){
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT ON NIFI FAILED"));
                }
                DataFactory dataFactory =  new DataFactory();
                dataFactory.setFactoryType(FactoryType.DataFlow);
                dataFactory.setName(factoryInsertDto.getName());
                dataFactory.setIdAlias(id);
                dataFactory.setQueued(queued);
                dataFactory.setRead(read);
                dataFactory.setWrite(written);
                dataFactory.setDescription(factoryInsertDto.getDescription());
                dataFactory.setFactoryStatus(FactoryStatus.Run);
                dataFactory.setCreateBy("admin");
                dataFactory.setCreateTime(new Date());
                dataDactoryRepository.save(dataFactory);
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                deleteDataFactoryCache();
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
            }
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteNifiDto deleteNifiDto, String ip) {
        String content = "admin datafactory delete nifi";
        int type = 1;
        try {
            String token = getNiFiAccessToken();
            int version = getProcessGroupVersion(token,deleteNifiDto.getIdAlias());
            boolean deleteProcessGroup = deleteProcessGroup(token, deleteNifiDto.getIdAlias(), version);
            if(deleteProcessGroup == false){
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "DELETE FAIL"));
            }
            DataFactory dataFactory =  dataDactoryRepository.findByIdAlias(deleteNifiDto.getIdAlias());
            dataDactoryRepository.delete(dataFactory);
            deleteDataFactoryCache();
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            logger.info("delete datafactory_nifi success: " + deleteNifiDto.getIdAlias());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
        }
    }

    private void deleteDataFactoryCache() {
        Set<String> keys = redisTemplate.keys(startWithRD + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            logger.info("Deleted keys: " + keys);
        } else {
            logger.info("No matching keys found.");
        }
    }
}
