package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DataFactoryInsertDto;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.DeleteNifiDto;
import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.repository.DataDactoryRepository;
import bkav.com.springboot.services.DataFactoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.DATA_FACTORY)
@CrossOrigin(maxAge = 3600)
public class DataFactoryController {

    @Autowired
    private DataFactoryService dataFactoryService;

    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getList(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) String id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) FactoryType factoryType,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataFactoryService.getList(keyword, id, factoryType, page-1, size, ip);
    }

    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody DataFactoryInsertDto factoryInsertDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataFactoryService.insert_data(factoryInsertDto,ip);
    }

    @PostMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteNifiDto deleteNifiDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataFactoryService.delete(deleteNifiDto, ip);
    }

    private static final String AIRFLOW_API = "https://air-dxp.demozone.vn/api/v1/dags?only_active=true"; // URL gốc của API Airflow
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin";

    public static void disableSSLVerification() throws NoSuchAlgorithmException, KeyManagementException {
        // Tạo TrustManager chấp nhận tất cả chứng chỉ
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

        // Cài đặt SSLContext với TrustManager không thực hiện kiểm tra chứng chỉ
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, trustAllCertificates, new java.security.SecureRandom());
        HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

        // Cài đặt hostname verifier luôn trả về true (chấp nhận tất cả hostname)
        HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
    }
    @Autowired
    private DataDactoryRepository dataDactoryRepository;

    @GetMapping("/airflow")
    public String getDagInfos() {
        try {
            disableSSLVerification();
            int offset = 0;  // Bắt đầu từ trang đầu tiên
            int limit = 100; // Giới hạn số lượng bản ghi mỗi lần
            boolean hasMoreData = true;
            StringBuilder result = new StringBuilder();

            while (hasMoreData) {
                // Tạo URL và kết nối với offset và limit
                String urlString = AIRFLOW_API + "&limit=" + limit + "&offset=" + offset;
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                // Thêm Header Authorization
                String auth = USERNAME + ":" + PASSWORD;
                String encodedAuth = java.util.Base64.getEncoder().encodeToString(auth.getBytes());
                connection.setRequestProperty("Authorization", "Basic " + encodedAuth);
                connection.setRequestProperty("Accept", "application/json");

                // Thiết lập phương thức GET
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                // Lấy mã phản hồi
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String inputLine;
                    StringBuilder response = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    // Xử lý JSON để lấy dag_display_name và description
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray dagsArray = jsonResponse.getJSONArray("dags");

                    // Duyệt qua từng DAG và in ra thông tin
                    for (int i = 0; i < dagsArray.length(); i++) {
                        JSONObject dag = dagsArray.getJSONObject(i);
                        String dagDisplayName = dag.getString("dag_display_name");
                        String description = dag.getString("description");
                        DataFactory df = new DataFactory();
                        df.setCreateBy("Admin");

                        String lastParsedTime = dag.getString("last_parsed_time");
                        DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
                        ZonedDateTime zonedDateTime = ZonedDateTime.parse(lastParsedTime, formatter);
                        Date utilDate = Date.from(zonedDateTime.toInstant());

                        df.setModifyTime(utilDate);
                        df.setDescription(description);
                        df.setFactoryType(FactoryType.Pipeline);
                        df.setName(dagDisplayName);
                        boolean isActive = dag.getBoolean("is_active");
                        if (isActive == true){
                            df.setFactoryStatus(FactoryStatus.Run);
                        } else{
                            df.setFactoryStatus(FactoryStatus.Stop);
                        }
                        df.setUpdateBy("Admin");
                        dataDactoryRepository.save(df);
                        // In ra kết quả
                        result.append("dag_display_name: ").append(dagDisplayName).append("\n");
                        result.append("description: ").append(description).append("\n");
                        result.append("----------------------------------------------------\n");
                    }

                    // Kiểm tra xem còn dữ liệu nữa không
                    hasMoreData = dagsArray.length() == limit;

                    // Tăng offset để lấy dữ liệu từ trang tiếp theo
                    offset += limit;
                } else {
                    System.err.println("API call failed with response code: " + responseCode);
                    hasMoreData = false;
                }
            }

            return result.toString();  // Trả về kết quả dưới dạng chuỗi
        } catch (Exception e) {
            e.printStackTrace();
            return "Error occurred while fetching DAG info.";
        }
    }

    @GetMapping("/nifi")
    public String getNifiInfos() {
        try {
            disableSSLVerification();
            String url = "https://cdc-lgsp.demozone.vn/nifi-api/process-groups/root/process-groups";
            URL obj = new URL(url);
            HttpURLConnection con = (HttpURLConnection) obj.openConnection();

            // Thiết lập method và headers
            con.setRequestMethod("GET");
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("Authorization", "Bearer eyJraWQiOiIyMTA5ZmMwMi03YzRhLTQyMTQtYjM3MS1kYzc0ODczNzdkMDMiLCJhbGciOiJQUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsImF1ZCI6Imh0dHBzOi8vMTAuMi4yMi4xNjM6ODQ0MyIsIm5iZiI6MTc0NjQ5Nzc0OCwiaXNzIjoiaHR0cHM6Ly8xMC4yLjIyLjE2Mzo4NDQzIiwiZ3JvdXBzIjpbXSwicHJlZmVycmVkX3VzZXJuYW1lIjoiYWRtaW4iLCJleHAiOjE3NDY1MjY1NDgsImlhdCI6MTc0NjQ5Nzc0OCwianRpIjoiZmU2MmU0NzctOTIyYy00OWEyLWFiNzgtYzY4NzdiZjI3MDBmIn0.KxC6sUZkeFzm1At6ZM7n6In7iuJ8Y1ZTg2VFdkN-8YtdgqWpvBMgoHrKGQAvjLumJnqtttkA-p8c9Q3QSMmTha5UuZznx-C1BC3l2IzGSSKYPa6RiS1DounX3M4K01BUOy0jwjSC4f7HMpF7mhZNtS4c9QKWJtGA-X0LJ6lta4O-yI62AEj3PLO4iJSL2h5u-IgifZ1BT7lOivxuiGMaMZxhgIo_puVhoc5cI0Nr3fYdz1jp_Vdd_X6-PwtS1noqt5bZ1uhBab5SDUEiwbTau-u3g5rCXCYR3ysu4NDSNSB-tzsHURwjcYwgv8gXFzq_ULkFp9YTqw5TMOqXKJsnmY33nlRYACS6dNIBz_HaCP0xx5Rl82blHef1Y44eSpyTKDtW0nJS4vMUr-YPec11GK1MFoBHJCfMByqtc4AidVKhKen54hifd7ZUkIC5Nafg4-NFhXSRCDddbWCaMpfGcZnza3SZEpM6F_FWt1VQdF2170cOHHcq6Jizgb9OjnaLQ5gso0zjmFVtVGk7GjbFkhzrVMe_67YHAiNe729atlGI95UdaWUeXrlv1DcXq2YjXrASd4lptJizeuhDWSdNSE8IzPRVPE_CcXtYIiOU-vMBDy_OVS5oKYgr7o0z30EKe13NwmnZwx7CoiG7gL68Yn87hNVvrmCgseY8r6CXBJo");

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(con.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // Parse JSON và in ra các giá trị "name"
                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray processGroups = jsonResponse.getJSONArray("processGroups");

                for (int i = 0; i < processGroups.length(); i++) {
                    JSONObject group = processGroups.getJSONObject(i);
                    JSONObject component = group.getJSONObject("component");
                    JSONObject status = group.getJSONObject("status");
                    JSONObject aggregateSnapshot = status.getJSONObject("aggregateSnapshot");

                    String name = component.getString("name");
                    String id = component.getString("id");
                    String queued = aggregateSnapshot.getString("queued");
                    String read = aggregateSnapshot.getString("read");
                    String written = aggregateSnapshot.getString("written");
                    DataFactory df = new DataFactory();
                    df.setCreateBy("Admin");
                    df.setFactoryType(FactoryType.DataFlow);
                    df.setName(name);
                    df.setFactoryStatus(FactoryStatus.Run);
                    df.setIdAlias(id);
                    df.setRead(read);
                    df.setWrite(written);
                    df.setQueued(queued);
                    dataDactoryRepository.save(df);
                }
            } else {
                System.out.println("Lỗi gọi API, mã: " + responseCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "oke";
    }

//    @Autowired
//    @Qualifier("hiveConnection")
//    private Connection hiveConnection;

//    @GetMapping("/show_table")
//    public ResponseEntity<String> testHiveConnection() {
//        try (Statement stmt = hiveConnection.createStatement();
//             ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
//
//            StringBuilder result = new StringBuilder("Tables:<br>");
//            while (rs.next()) {
//                result.append(rs.getString(1)).append("<br>");
//            }
//            return ResponseEntity.ok(result.toString());
//        } catch (SQLException e) {
//            return ResponseEntity.status(500).body("Hive query failed: " + e.getMessage());
//        }
//    }

//    @GetMapping("/location")
//    public ResponseEntity<String> getHiveTableLocation(@RequestParam String tableName) {
//        try (Statement stmt = hiveConnection.createStatement();
//             ResultSet rs = stmt.executeQuery("DESCRIBE FORMATTED " + tableName)) {
//
//            while (rs.next()) {
//                String colName = rs.getString(1).trim();
//                if ("Location:".equalsIgnoreCase(colName)) {
//                    String location = rs.getString(2).trim();
//                    return ResponseEntity.ok("Table Location: " + location);
//                }
//            }
//            return ResponseEntity.status(404).body("Location not found");
//        } catch (SQLException e) {
//            return ResponseEntity.status(500).body("Hive query failed: " + e.getMessage());
//        }
//    }


}
