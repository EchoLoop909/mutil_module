package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.common.HadoopUrlEncoder;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.MoveRequestDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.StoragePath;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.repository.StoragePathRepository;
import bkav.com.springboot.services.StorageService;
import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClients;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.http.Header;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StorageServiceImpl implements StorageService {
    private static final Logger logger = LoggerFactory.getLogger(StorageServiceImpl.class);



    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Value("${hdfs.webhdfs}")
    private String webHdfsBase;

    @Value("${hadoop.webhdfs.url}")
    private String webHdfsBaseUrl;

    @Value("${hadoop.root.path}")
    private String hadoopRootPath;

    @Value("${hdfs.webhdfs.apiUrl}")
    private String hadoopApiUrl ;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private StoragePathRepository storagePathRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public static class HdfsResponse {
        private Boolean booleanResult;

        @JsonProperty("boolean")
        public Boolean getBooleanResult() {
            return booleanResult;
        }

        @JsonProperty("boolean")
        public void setBooleanResult(Boolean booleanResult) {
            this.booleanResult = booleanResult;
        }
    }

    @Value("${hdfs.host}")
    private String hdfsHost;

    @Value("${hadoop.root.path}")
    private String hdfsDir;

    @Value("${hdfs.port}")
    private String hdfsPort;

    @Value("${hdfs.user}")
    private String hdfsUser;

    private static final String WEBHDFS_PREFIX = "webhdfs/v1";

    @Override
    public ResponseEntity<?> uploadFileToHDFS(MultipartFile file, String id, boolean overwrite, String ip) {
        String content = "admin upload file to hdfs";

        try {
            // 1. Lấy thông tin đường dẫn từ DB
            Optional<StoragePath> storagePathOption = storagePathRepository.findById(id);
            if (!storagePathOption.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(50, "Storage path not found"));
            }

            String rawPath = storagePathOption.get().getPath();

            // 2. Encode path để giữ nguyên dấu "/"
            String[] pathParts = rawPath.split("/");
            StringBuilder encodedPathBuilder = new StringBuilder();
            for (String part : pathParts) {
                if (!part.trim().isEmpty()) {
                    if (encodedPathBuilder.length() > 0) {
                        encodedPathBuilder.append("/");
                    }
                    encodedPathBuilder.append(URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20"));
                }
            }

            // 3. Encode tên file
            String filename = file.getOriginalFilename();
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

            // 4. URL kiểm tra file tồn tại
            String checkUrl = String.format("%s/%s/%s?op=GETFILESTATUS",
                    webHdfsBase, encodedPathBuilder, encodedFilename);

            // 5. Gửi request HEAD/GET để kiểm tra file tồn tại
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpGet checkRequest = new HttpGet(checkUrl);
                HttpResponse checkResponse = httpClient.execute(checkRequest);
                int checkStatus = checkResponse.getStatusLine().getStatusCode();

                // Nếu file tồn tại và overwrite = false => trả về lỗi
                if (checkStatus == 200 && !overwrite) {
                    logger.warn("File already exists and overwrite=false");
                    return ResponseHelper.getResponseSearchMess(HttpStatus.CONFLICT, new ResponseMess(50, "File " + filename + " already exists in " + rawPath)
                    );
                }
            }

            // 6. URL gọi WebHDFS CREATE
            String createUrl = String.format("%s/%s/%s?op=CREATE&overwrite=%s",
                    webHdfsBase, encodedPathBuilder, encodedFilename, overwrite);

            logger.info("Step 1 - Create URL: {}", createUrl);

            try (CloseableHttpClient httpClient = HttpClients.createDefault();
                 InputStream inputStream = file.getInputStream()) {

                // 7. Bước 1: Gửi PUT request lần đầu -> nhận 307 redirect
                HttpPut createRequest = new HttpPut(createUrl);
                HttpResponse createResponse = httpClient.execute(createRequest);

                int createStatus = createResponse.getStatusLine().getStatusCode();
                if (createStatus != 307) {
                    logger.error("Unexpected response. Status: {}", createStatus);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Unexpected response from WebHDFS: " + createStatus));
                }
                // 8. Lấy URL redirect từ header "Location"
                Header locationHeader = createResponse.getFirstHeader("Location");
                if (locationHeader == null) {
                    logger.error("No Location header found in redirect response");
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "No redirect location from WebHDFS")
                    );
                }
                String redirectUrl = locationHeader.getValue();
                logger.info("Step 2 - Redirect URL: {}", redirectUrl);

                // 9. PUT file thật sự lên HDFS
                HttpPut uploadRequest = new HttpPut(redirectUrl);
                uploadRequest.setEntity(new InputStreamEntity(inputStream, file.getSize()));

                HttpResponse uploadResponse = httpClient.execute(uploadRequest);
                int uploadStatus = uploadResponse.getStatusLine().getStatusCode();

                if (uploadStatus >= 200 && uploadStatus < 300) {

                    Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId()).orElse(null);

                    // Nếu file đã tồn tại trong DB thì xóa đi
                    Optional<StoragePath> existingFileOpt = storagePathRepository.findByPath(rawPath + "/" + filename);
                    existingFileOpt.ifPresent(storagePathRepository::delete);

                    //luu thong tin khi upload thanh cong
                    StoragePath newFile = new StoragePath();

                    newFile.setId(UUID.randomUUID().toString());
                    newFile.setParent(storagePathOption.get());
                    newFile.setPathSuffix(filename);
                    newFile.setPath(rawPath + "/" + filename);
                    newFile.setLength((double) file.getSize());
                    newFile.setPermission(644);
                    newFile.setReplication(1);
                    newFile.setType((byte) 1); // 1 for file, 2 for directory
                    newFile.setBlockSize(128 * 1024 * 1024);
                    newFile.setAccessTime((int) (System.currentTimeMillis() / 1000));
                    newFile.setIsRoot(false);
                    newFile.setOwner(1);
                    newFile.setOwnerType(1);
                    newFile.setIsRecyleBin(false);
                    newFile.setDateCreated(new Date());
                    newFile.setDateModified(new Date());
                    newFile.setTenant(tenant);

                    storagePathRepository.save(newFile);

                    ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "File " + filename + " uploaded successfully to " + rawPath));
                } else {
                    logger.error("Upload failed. HTTP status: {}", uploadStatus);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Upload failed. Status code: " + uploadStatus));
                }
            }
        } catch (Exception e) {
            logger.error("Exception during file upload: {}", e.getMessage(), e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Exception: " + e.getMessage()));
        }
    }

//    @Override
//    public ResponseEntity<?> downloadFileById(String id,String ip) {
//        try {
//            // 1. Lấy thông tin StoragePath từ DB
//            Optional<StoragePath> storagePathOption = storagePathRepository.findById(id);
//            if (!storagePathOption.isPresent()) {
//                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND,
//                        new ResponseMess(50, "Không tìm thấy file với id = " + id));
//            }
//
//            StoragePath storagePath = storagePathOption.get();
//
//            // 2. Kiểm tra nếu là folder => không cho tải
//            if (storagePath.getType() == null || storagePath.getType() != 1) {
//                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
//                        new ResponseMess(50, "Đây là folder, không thể tải xuống!"));
//            }
//
//            // 3. Encode path để giữ nguyên dấu "/"
//            String[] pathParts = storagePath.getPath().split("/");
//            StringBuilder encodedPathBuilder = new StringBuilder();
//            for (String part : pathParts) {
//                if (!part.trim().isEmpty()) {
//                    if (encodedPathBuilder.length() > 0) {
//                        encodedPathBuilder.append("/");
//                    }
//                    encodedPathBuilder.append(
//                            URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20")
//                    );
//                }
//            }
//
//            // 4. Build URL để gọi WebHDFS OPEN API
//            String openUrl = String.format("%s/%s?op=OPEN", webHdfsBase, storagePath.getPath());
//            logger.info("Step 1 - Open URL: {}", openUrl);
//
//            // 5. Tạo HTTP client để gửi request
//            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
//                HttpGet openRequest = new HttpGet(openUrl);
//                HttpResponse openResponse = httpClient.execute(openRequest);
//
//                int statusCode = openResponse.getStatusLine().getStatusCode();
//
//                // 6. WebHDFS trả về redirect 307, cần follow sang DataNode
//                if (statusCode == 307) {
//                    Header locationHeader = openResponse.getFirstHeader("Location");
//                    if (locationHeader == null) {
//                        logger.error("Không tìm thấy header Location trong response");
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
//                                new ResponseMess(50, "Không tìm thấy location redirect từ WebHDFS"));
//                    }
//
//                    String redirectUrl = locationHeader.getValue();
//                    logger.info("Step 2 - Redirect URL: {}", redirectUrl);
//
//                    // 7. Gửi request đến DataNode để lấy file thật sự
//                    HttpGet redirectRequest = new HttpGet(redirectUrl);
//                    HttpResponse fileResponse = httpClient.execute(redirectRequest);
//
//                    int fileStatusCode = fileResponse.getStatusLine().getStatusCode();
//                    if (fileStatusCode >= 200 && fileStatusCode < 300) {
//                        // 8. Đọc dữ liệu file từ InputStream
//                        InputStream fileStream = fileResponse.getEntity().getContent();
//                        byte[] fileBytes = fileStream.readAllBytes();
//
//                        // 9. Trả file về client
//                        return ResponseEntity.ok()
//                                .header("Content-Disposition", "attachment; filename=\"" + storagePath.getPathSuffix() + "\"")
//                                .contentLength(fileBytes.length)
//                                .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                                .body(fileBytes);
//                    } else {
//                        logger.error("Tải file thất bại. HTTP status: {}", fileStatusCode);
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
//                                new ResponseMess(50, "Tải file thất bại. Status code: " + fileStatusCode));
//                    }
//                } else if (statusCode == 200) {
//                    // Trường hợp đặc biệt Hadoop trả về dữ liệu trực tiếp
//                    byte[] fileBytes = openResponse.getEntity().getContent().readAllBytes();
//                    return ResponseEntity.ok()
//                            .header("Content-Disposition", "attachment; filename=\"" + storagePath.getPathSuffix() + "\"")
//                            .contentLength(fileBytes.length)
//                            .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                            .body(fileBytes);
//                } else {
//                    logger.error("Không thể mở file. HTTP status: {}", statusCode);
//                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
//                            new ResponseMess(50, "Không thể mở file. Status code: " + statusCode));
//                }
//            }
//        } catch (Exception e) {
//            logger.error("Lỗi khi tải file: {}", e.getMessage(), e);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
//                    new ResponseMess(50, "Lỗi khi tải file: " + e.getMessage()));
//        }
//    }
@Override
public ResponseEntity<?> downloadFileById(String id, String ip) {
    try {
        // 1. Lấy thông tin StoragePath từ DB
        Optional<StoragePath> storagePathOption = storagePathRepository.findById(id);
        if (!storagePathOption.isPresent()) {
            return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND,
                    new ResponseMess(50, "Không tìm thấy file với id = " + id));
        }

        StoragePath storagePath = storagePathOption.get();

        // 2. Kiểm tra nếu là folder => không cho tải
        if (storagePath.getType() == null || storagePath.getType() != 1) {
            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                    new ResponseMess(50, "Đây là folder, không thể tải xuống!"));
        }

        // 3. Encode path từng phần để giữ nguyên dấu "/"
        String[] pathParts = storagePath.getPath().split("/");
        StringBuilder encodedPathBuilder = new StringBuilder();
        for (String part : pathParts) {
            if (!part.trim().isEmpty()) {
                if (encodedPathBuilder.length() > 0) {
                    encodedPathBuilder.append("/");
                }
                encodedPathBuilder.append(
                        URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20")
                );
            }
        }
        String encodedPath = encodedPathBuilder.toString();

        // 4. Build URL để gọi WebHDFS OPEN API (phải dùng encodedPath)
        String openUrl = String.format("%s/%s?op=OPEN", webHdfsBase, encodedPath);
        logger.info("Step 1 - Open URL: {}", openUrl);

        // 5. Tạo HTTP client để gửi request
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet openRequest = new HttpGet(openUrl);
            HttpResponse openResponse = httpClient.execute(openRequest);

            int statusCode = openResponse.getStatusLine().getStatusCode();

            // 6. WebHDFS trả về redirect 307, cần follow sang DataNode
            if (statusCode == 307) {
                Header locationHeader = openResponse.getFirstHeader("Location");
                if (locationHeader == null) {
                    logger.error("Không tìm thấy header Location trong response");
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                            new ResponseMess(50, "Không tìm thấy location redirect từ WebHDFS"));
                }

                String redirectUrl = locationHeader.getValue();
                logger.info("Step 2 - Redirect URL: {}", redirectUrl);

                // 7. Gửi request đến DataNode để lấy file thật sự
                HttpGet redirectRequest = new HttpGet(redirectUrl);
                HttpResponse fileResponse = httpClient.execute(redirectRequest);

                int fileStatusCode = fileResponse.getStatusLine().getStatusCode();
                if (fileStatusCode >= 200 && fileStatusCode < 300) {
                    // 8. Đọc dữ liệu file từ InputStream
                    InputStream fileStream = fileResponse.getEntity().getContent();
                    byte[] fileBytes = fileStream.readAllBytes();

                    // 9. Trả file về client
                    return ResponseEntity.ok()
                            .header("Content-Disposition", "attachment; filename=\"" + storagePath.getPathSuffix() + "\"")
                            .contentLength(fileBytes.length)
                            .contentType(MediaType.APPLICATION_OCTET_STREAM)
                            .body(fileBytes);
                } else {
                    logger.error("Tải file thất bại. HTTP status: {}", fileStatusCode);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                            new ResponseMess(50, "Tải file thất bại. Status code: " + fileStatusCode));
                }
            } else if (statusCode == 200) {
                // Trường hợp đặc biệt Hadoop trả về dữ liệu trực tiếp
                byte[] fileBytes = openResponse.getEntity().getContent().readAllBytes();
                return ResponseEntity.ok()
                        .header("Content-Disposition", "attachment; filename=\"" + storagePath.getPathSuffix() + "\"")
                        .contentLength(fileBytes.length)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(fileBytes);
            } else {
                logger.error("Không thể mở file. HTTP status: {}", statusCode);
                return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                        new ResponseMess(50, "Không thể mở file. Status code: " + statusCode));
            }
        }
    } catch (Exception e) {
        logger.error("Lỗi khi tải file: {}", e.getMessage(), e);
        return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                new ResponseMess(50, "Lỗi khi tải file: " + e.getMessage()));
    }
}


    // đảm bảo path tuyệt đối, bỏ double-slash
    private static String normalizeAbs(String p) {
        if (p == null || p.isBlank()) return "/";
        String s = p.trim();
        if (!s.startsWith("/")) s = "/" + s;
        // bỏ bớt // giữa chừng
        return s.replaceAll("/{2,}", "/");
    }

    private static String encPath(String raw) {
        // encode từng segment, giữ '/'
        return Arrays.stream(raw.split("/", -1))
                .map(seg -> {
                    try {
                        return URLEncoder.encode(seg, java.nio.charset.StandardCharsets.UTF_8.name())
                                .replace("+", "%20");
                    } catch (Exception e) { throw new RuntimeException(e); }
                })
                .collect(java.util.stream.Collectors.joining("/", "/", ""));
    }

    private static String encQuery(String raw) {
        try {
            return URLEncoder.encode(raw, java.nio.charset.StandardCharsets.UTF_8.name())
                    .replace("+", "%20");
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String encQueryNullable(String raw) {
        if (raw == null) return null;
        return encQuery(raw);
    }

    private static String encodePathSegments(String absPath) {
        // absPath ví dụ: "/BigLake/Sở Thông tin và Truyền thông/test tạo khoảng trắng"
        return Arrays.stream(absPath.split("/"))
                .filter(s -> !s.isEmpty())
                .map(s -> URLEncoder.encode(s, StandardCharsets.UTF_8))
                .collect(Collectors.joining("/", "/", "")); // giữ lại dấu '/' giữa các segment
    }

    @Override
    public ResponseEntity<?> move(MoveRequestDto request, String ip) {
        HttpURLConnection conn = null ;
        try {
            StoragePath srcp = storagePathRepository.findById(request.getSourceId()).orElse(null);
            StoragePath dstp = storagePathRepository.findById(request.getDestinationId()).orElse(null);
            if (srcp == null) return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND,
                    new ResponseMess(404, "Source not found"));
            if (dstp == null) return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND,
                    new ResponseMess(404, "Destination not found"));
            if (srcp.getPath() == null || dstp.getPath() == null) return ResponseHelper.getResponseSearchMess(
                    HttpStatus.BAD_REQUEST, new ResponseMess(400, "Path rỗng trong DB"));

            if (hdfsHost == null || hdfsPort == null) return ResponseHelper.getResponseSearchMess(
                    HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Missing HDFS config"));

            String base = (hdfsDir == null ? "" : hdfsDir);
            String srcAbs = normalizeAbs(base + "/" + srcp.getPath()); // tuyệt đối trong HDFS
            String dstAbs = normalizeAbs(base + "/" + dstp.getPath());

            String[] pathdir  = srcAbs.split("/");
            String lastpath  = pathdir[pathdir.length - 1];
            String destination = dstAbs ;

            if(srcp.getType() == 1 && lastpath.contains(".")   || srcp.getPermission() == 644  && lastpath.contains(".") ) {

               destination = dstAbs + "/"+lastpath;

            }



            // 1) PATH của URI = "/webhdfs/v1" + (srcAbs đã encode theo segment, KHÔNG encode '/')
            String baseUrl  = hadoopApiUrl ;

            // 2) Query: destination = encode toàn bộ chuỗi (encode cả '/')
//     String destination = URLEncoder.encode(dstAbs, StandardCharsets.UTF_8);

            String partUrl =   srcAbs + "?op=RENAME&destination=" + destination
                    + (hdfsUser != null ? "&user.name=" + URLEncoder.encode(hdfsUser, StandardCharsets.UTF_8) : "");
            System.out.println("part ban dau  "+partUrl );
            String fullUrl  = HadoopUrlEncoder.buildRenameUrl(baseUrl,srcAbs,destination, hdfsUser);

            System.out.println(fullUrl);

            URL url = new URL(fullUrl);

             conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            // Một số proxy yêu cầu body rỗng rõ ràng:
            conn.setDoOutput(false);

            int code = conn.getResponseCode();
            String body;
            try (InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream()) {
                body = (is != null) ? new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8) : "";
            }

            if (code == 200 && body.contains("\"boolean\":true")) {
                applyMoveInDb(srcp,dstp,storagePathRepository);

                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "Move OK"));
            } else {
                logger.error("WebHDFS move failed. code={} body={}", code, body);
                return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                        new ResponseMess(50, "failed. code=" + code + " body=" + body));
            }
        } catch (Exception e) {
            logger.error("❌ Move error: {}", e.getMessage(), e);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                    new ResponseMess(50, "Error occurred: " + e.getMessage()));
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private ResponseEntity<?> ensureParentPathExists(String parentId, Tenant tenant, String ip, String content) {
        if (parentId == null || parentId.isEmpty()) {
            logger.info("parentId is null, using tenant root folder");
            return null; // Root path, no parent
        }

        // Tìm parent StoragePath
        Optional<StoragePath> parentOpt = storagePathRepository.findById(parentId);
        if (!parentOpt.isPresent()) {
            logger.error("Không tìm thấy thư mục cha trong database: " + parentId);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Không tìm thấy thư mục cha: " + parentId));
        }

        StoragePath parentStoragePath = parentOpt.get();
        logger.info("ParentStoragePath ID: {}, Path: {}, Persistent: {}",
                parentStoragePath.getId(), parentStoragePath.getPath(),
                entityManager.contains(parentStoragePath));

        if (parentStoragePath.getType() == 0) {
            logger.error("Parent không thể là file: " + parentId);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Parent không thể là file"));
        }

        if (!parentStoragePath.getTenant().getTenantId().equals(tenant.getTenantId())) {
            logger.error("Thư mục cha không thuộc tenant: " + tenant.getTenantId());
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Thư mục cha không thuộc tenant"));
        }

        // Đảm bảo parentStoragePath ở trạng thái persistent
        if (!entityManager.contains(parentStoragePath)) {
            logger.warn("ParentStoragePath is detached, merging...");
            parentStoragePath = entityManager.merge(parentStoragePath);
            logger.info("After merge, ParentStoragePath Persistent: {}", entityManager.contains(parentStoragePath));
        }

        String parentPath = parentStoragePath.getPath();
        String fullParentPath = hadoopRootPath.startsWith("/")
                ? hadoopRootPath + "/" + parentPath
                : hadoopRootPath + "/" + parentPath;
        fullParentPath = fullParentPath.replaceAll("//+", "/");
        String hdfsParentPath = fullParentPath.startsWith("/") ? fullParentPath.substring(1) : fullParentPath;

        // Kiểm tra parent trên HDFS
        String webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=GETFILESTATUS", webHdfsBaseUrl, hdfsParentPath);
        boolean parentExistsOnHdfs = false;
        try {
            ResponseEntity<FileStatusResponse> statusResponse = restTemplate.getForEntity(webHdfsUrl, FileStatusResponse.class);
            if (statusResponse.getStatusCode() == HttpStatus.OK && statusResponse.getBody() != null
                    && statusResponse.getBody().getFileStatus() != null
                    && "DIRECTORY".equalsIgnoreCase(statusResponse.getBody().getFileStatus().getType())) {
                parentExistsOnHdfs = true;
            }
        } catch (RestClientException e) {
            if (!e.getMessage().contains("404")) {
                logger.error("Lỗi khi kiểm tra thư mục cha trên HDFS: " + hdfsParentPath + ", lỗi: " + e.getMessage(), e);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Lỗi khi kiểm tra thư mục cha trên HDFS: " + e.getMessage()));
            }
        }

        if (!parentExistsOnHdfs) {
            webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=MKDIRS&permission=755", webHdfsBaseUrl, hdfsParentPath);
            ResponseEntity<String> response = restTemplate.exchange(webHdfsUrl, HttpMethod.PUT, null, String.class);
            if (response.getStatusCode() != HttpStatus.OK) {
                logger.error("Không thể tạo thư mục cha trên HDFS: " + hdfsParentPath + ", mã trạng thái: " + response.getStatusCode());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không thể tạo thư mục cha trên HDFS, mã trạng thái: " + response.getStatusCode()));
            }
            try {
                ObjectMapper mapper = new ObjectMapper();
                HdfsResponse hdfsResponse = mapper.readValue(response.getBody(), HdfsResponse.class);
                if (hdfsResponse == null || !Boolean.TRUE.equals(hdfsResponse.getBooleanResult())) {
                    logger.error("Phản hồi MKDIRS không hợp lệ: " + response.getBody());
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Không thể tạo thư mục cha trên HDFS: Phản hồi không hợp lệ"));
                }
            } catch (Exception e) {
                logger.error("Lỗi khi parse phản hồi MKDIRS: " + e.getMessage(), e);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Lỗi khi parse phản hồi MKDIRS: " + e.getMessage()));
            }
        }

        return null;
    }

    private ResponseEntity<?> ensureTenantRootFolder(Tenant tenant, String ip, String content) {
        // Kiểm tra tên tenant hợp lệ
        if (tenant.getName() == null || tenant.getName().trim().isEmpty()) {
            logger.error("Tenant không có tên hợp lệ");
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Tenant không có tên hợp lệ"));
        }

        if (tenant.getName().contains("/")) {
            logger.error("Tên tenant không được chứa ký tự '/'");
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Tên tenant không được chứa ký tự '/'"));
        }

        // Kiểm tra thư mục gốc của tenant
        Optional<StoragePath> rootFolderOpt = storagePathRepository.findByTenantAndIsRootTrue(tenant);
        StoragePath rootFolder;

        if (rootFolderOpt.isPresent()) {
            rootFolder = rootFolderOpt.get();
            logger.info("RootFolder found: ID={}, Path={}, Persistent={}",
                    rootFolder.getId(), rootFolder.getPath(),
                    entityManager.contains(rootFolder));
            // Kiểm tra tính nhất quán
            if (!rootFolder.getPath().equals(tenant.getName())) {
                logger.error("Thư mục gốc tenant không khớp với tên tenant: " + tenant.getName());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Thư mục gốc tenant không khớp với tên tenant"));
            }
            // Đảm bảo rootFolder ở trạng thái persistent
            if (!entityManager.contains(rootFolder)) {
                logger.warn("RootFolder is detached, merging...");
                rootFolder = entityManager.merge(rootFolder);
                logger.info("After merge, RootFolder Persistent: {}", entityManager.contains(rootFolder));
            }
        } else {
            // Tạo thư mục gốc với tên tenant
            String tenantRootPath = tenant.getName();
            String fullTenantRootPath = hadoopRootPath.startsWith("/")
                    ? hadoopRootPath + "/" + tenantRootPath
                    : hadoopRootPath + "/" + tenantRootPath;
            fullTenantRootPath = fullTenantRootPath.replaceAll("//+", "/");
            String hdfsTenantRootPath = fullTenantRootPath.startsWith("/") ? fullTenantRootPath.substring(1) : fullTenantRootPath;

            // Kiểm tra trên HDFS
            String webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=GETFILESTATUS", webHdfsBaseUrl, hdfsTenantRootPath);
            boolean rootExistsOnHdfs = false;
            try {
                ResponseEntity<FileStatusResponse> statusResponse = restTemplate.getForEntity(webHdfsUrl, FileStatusResponse.class);
                if (statusResponse.getStatusCode() == HttpStatus.OK && statusResponse.getBody() != null
                        && statusResponse.getBody().getFileStatus() != null
                        && "DIRECTORY".equalsIgnoreCase(statusResponse.getBody().getFileStatus().getType())) {
                    rootExistsOnHdfs = true;
                }
            } catch (RestClientException e) {
                if (!e.getMessage().contains("404")) {
                    logger.error("Lỗi khi kiểm tra thư mục gốc tenant trên HDFS: " + hdfsTenantRootPath + ", lỗi: " + e.getMessage(), e);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi khi kiểm tra thư mục gốc tenant trên HDFS: " + e.getMessage()));
                }
            }

            if (!rootExistsOnHdfs) {
                webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=MKDIRS&permission=755", webHdfsBaseUrl, hdfsTenantRootPath);
                ResponseEntity<String> response = restTemplate.exchange(webHdfsUrl, HttpMethod.PUT, null, String.class);
                if (response.getStatusCode() != HttpStatus.OK) {
                    logger.error("Không thể tạo thư mục gốc tenant trên HDFS: " + hdfsTenantRootPath + ", mã trạng thái: " + response.getStatusCode());
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Không thể tạo thư mục gốc tenant trên HDFS, mã trạng thái: " + response.getStatusCode()));
                }
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    HdfsResponse hdfsResponse = mapper.readValue(response.getBody(), HdfsResponse.class);
                    if (hdfsResponse == null || !Boolean.TRUE.equals(hdfsResponse.getBooleanResult())) {
                        logger.error("Phản hồi MKDIRS không hợp lệ cho thư mục gốc tenant: " + response.getBody());
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Không thể tạo thư mục gốc tenant trên HDFS: Phản hồi không hợp lệ"));
                    }
                } catch (Exception e) {
                    logger.error("Lỗi khi parse phản hồi MKDIRS cho thư mục gốc tenant: " + e.getMessage(), e);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi khi parse phản hồi MKDIRS cho thư mục gốc tenant: " + e.getMessage()));
                }
            }

            // Tạo bản ghi thư mục gốc trong database
            rootFolder = new StoragePath();
            rootFolder.setPath(tenantRootPath);
            rootFolder.setPathSuffix(tenantRootPath);
            rootFolder.setPermission(755);
            rootFolder.setType((byte) 1); // Thư mục
            rootFolder.setLength(0.0);
            rootFolder.setReplication(1);
            rootFolder.setBlockSize(134217728);
            rootFolder.setAccessTime((int) (System.currentTimeMillis() / 1000));
            rootFolder.setIsRoot(true);
            rootFolder.setOwner(1000);
            rootFolder.setOwnerType(1);
            rootFolder.setIsRecyleBin(false);
            rootFolder.setDateCreated(new Date());
            rootFolder.setDateModified(new Date());
            rootFolder.setTenant(tenant);

            // Lưu và commit rootFolder
            rootFolder = storagePathRepository.saveAndFlush(rootFolder);
            logger.info("Đã tạo thư mục gốc tenant trong database: ID={}, Path={}, Persistent={}",
                    rootFolder.getId(), rootFolder.getPath(), entityManager.contains(rootFolder));
        }

        return null;
    }

    @Override
    @Transactional
    public ResponseEntity<?> createFileOrFolder(CreateFileOrFolderDto dto, String ip) {
        String content = "tạo " + dto.getType().toLowerCase() + " trong HDFS: " + dto.getName();
        try {
            // Validate input
            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                logger.error("Tên không được để trống");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Tên không được để trống"));
            }
            if (dto.getName().contains("/")) {
                logger.error("Tên không được chứa ký tự '/'");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Tên không được chứa ký tự '/'"));
            }
            if (dto.getType() == null || (!dto.getType().equalsIgnoreCase("FILE") && !dto.getType().equalsIgnoreCase("FOLDER"))) {
                logger.error("Loại phải là FILE hoặc FOLDER");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Loại phải là FILE hoặc FOLDER"));
            }
            if ("FOLDER".equalsIgnoreCase(dto.getType()) && !dto.getPermission().equals("755")) {
                logger.error("Quyền cho thư mục phải là 755");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Quyền cho thư mục phải là 755"));
            }
            if ("FILE".equalsIgnoreCase(dto.getType()) && !dto.getPermission().equals("644")) {
                logger.error("Quyền cho file phải là 644");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Quyền cho file phải là 644"));
            }

            // Lấy tenant
            String tenantId = TenantContextHolder.getTenantId().toString();
            if (tenantId == null) {
                logger.error("Tenant ID không được tìm thấy trong TenantContextHolder");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Tenant ID không được tìm thấy"));
            }
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new RuntimeException("Tenant không tồn tại: " + tenantId));
            logger.info("Tenant ID: {}, Name: {}", tenant.getTenantId(), tenant.getName());

            // Đảm bảo thư mục gốc tenant tồn tại
            ResponseEntity<?> rootFolderResult = ensureTenantRootFolder(tenant, ip, content);
            if (rootFolderResult != null) {
                return rootFolderResult;
            }

            // Xử lý parent và path
            String subPath;
            StoragePath parentStoragePath = null;
            Optional<StoragePath> rootFolderOpt = storagePathRepository.findByTenantAndIsRootTrue(tenant);
            if (!rootFolderOpt.isPresent()) {
                logger.error("Không tìm thấy thư mục gốc tenant: " + tenant.getName());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không tìm thấy thư mục gốc tenant"));
            }
            StoragePath rootFolder = rootFolderOpt.get();
            logger.info("RootFolder ID: {}, Path: {}, Persistent: {}",
                    rootFolder.getId(), rootFolder.getPath(),
                    entityManager.contains(rootFolder));

            if (dto.getParentId() != null && !dto.getParentId().isEmpty()) {
                ResponseEntity<?> parentResult = ensureParentPathExists(dto.getParentId(), tenant, ip, content);
                if (parentResult != null) {
                    return parentResult;
                }
                Optional<StoragePath> parentOpt = storagePathRepository.findById(dto.getParentId());
                if (parentOpt.isPresent()) {
                    parentStoragePath = parentOpt.get();
                    logger.info("ParentStoragePath ID: {}, Path: {}, Persistent: {}",
                            parentStoragePath.getId(), parentStoragePath.getPath(),
                            entityManager.contains(parentStoragePath));
                    // Đảm bảo parentStoragePath ở trạng thái persistent
                    if (!entityManager.contains(parentStoragePath)) {
                        logger.warn("ParentStoragePath is detached, merging...");
                        parentStoragePath = entityManager.merge(parentStoragePath);
                        logger.info("After merge, ParentStoragePath Persistent: {}",
                                entityManager.contains(parentStoragePath));
                    }
                    subPath = parentStoragePath.getPath() + "/" + dto.getName();
                } else {
                    logger.error("Không tìm thấy thư mục cha: " + dto.getParentId());
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Không tìm thấy thư mục cha: " + dto.getParentId()));
                }
            } else {
                // Nếu parentId là null, sử dụng thư mục gốc tenant
                parentStoragePath = rootFolder;
                subPath = tenant.getName() + "/" + dto.getName();
            }

            logger.info("Creating StoragePath with subPath: {}, parentId: {}",
                    subPath, parentStoragePath != null ? parentStoragePath.getId() : null);

            // Kiểm tra xem path đã tồn tại
            Optional<StoragePath> existingPathOpt = storagePathRepository.findByPathAndTenant(subPath, tenant);
            if (existingPathOpt.isPresent()) {
                logger.error("Đường dẫn đã tồn tại: " + subPath);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Đường dẫn đã tồn tại: " + subPath));
            }
            // Tạo StoragePath entity
            StoragePath storagePath = new StoragePath();
            storagePath.setPath(subPath);
            storagePath.setPathSuffix(dto.getName());
            storagePath.setPermission(Integer.parseInt(dto.getPermission()));
            storagePath.setType("FOLDER".equalsIgnoreCase(dto.getType()) ? (byte) 2 : (byte) 1);
            storagePath.setLength("FILE".equalsIgnoreCase(dto.getType()) && dto.getContent() != null ? (double) dto.getContent().length() : 0.0);
            storagePath.setReplication(1);
            storagePath.setBlockSize(134217728);
            storagePath.setAccessTime((int) (System.currentTimeMillis() / 1000));
            storagePath.setIsRoot(false);
            storagePath.setOwner(1000);
            storagePath.setOwnerType(1);
            storagePath.setIsRecyleBin(false);
            storagePath.setDateCreated(new Date());
            storagePath.setDateModified(new Date());
            storagePath.setTenant(tenant);
            storagePath.setParent(parentStoragePath);

            // Gọi WebHDFS
            String fullPath = hadoopRootPath.startsWith("/")
                    ? hadoopRootPath + "/" + subPath
                    : hadoopRootPath + "/" + subPath;
            fullPath = fullPath.replaceAll("//+", "/");
            String hdfsPath = fullPath.startsWith("/") ? fullPath.substring(1) : fullPath;

            String webHdfsUrl;
            if ("FOLDER".equalsIgnoreCase(dto.getType())) {
                webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=GETFILESTATUS", webHdfsBaseUrl, hdfsPath);
                boolean folderExists = false;
                try {
                    ResponseEntity<FileStatusResponse> statusResponse = restTemplate.getForEntity(webHdfsUrl, FileStatusResponse.class);
                    if (statusResponse.getStatusCode() == HttpStatus.OK && statusResponse.getBody() != null
                            && statusResponse.getBody().getFileStatus() != null
                            && "DIRECTORY".equalsIgnoreCase(statusResponse.getBody().getFileStatus().getType())) {
                        folderExists = true;
                    }
                } catch (RestClientException e) {
                    if (!e.getMessage().contains("404")) {
                        logger.error("Lỗi khi kiểm tra trạng thái thư mục: " + hdfsPath + ", lỗi: " + e.getMessage(), e);
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Lỗi khi kiểm tra trạng thái thư mục: " + e.getMessage()));
                    }
                }

                if (folderExists) {
                    logger.info("Thư mục đã tồn tại: " + hdfsPath);
                    storagePathRepository.save(storagePath);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseHelper.buildResponse("Thư mục đã tồn tại, metadata được lưu", HttpStatus.OK);
                }

                webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=MKDIRS&permission=%s",
                        webHdfsBaseUrl, hdfsPath, dto.getPermission());
                System.out.println("hdfsPath  : " + hdfsPath);
                System.out.println("Folder hdfs path: " + webHdfsUrl);
                ResponseEntity<String> response = restTemplate.exchange(
                        webHdfsUrl, HttpMethod.PUT, null, String.class);

                if (response.getStatusCode() == HttpStatus.OK) {
                    logger.info("Phản hồi từ MKDIRS: " + response.getBody());
                    logger.info("WebHDFS URL used for folder creation: {}", webHdfsUrl);
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        HdfsResponse hdfsResponse = mapper.readValue(response.getBody(), HdfsResponse.class);
                        if (hdfsResponse != null && Boolean.TRUE.equals(hdfsResponse.getBooleanResult())) {
                            storagePathRepository.save(storagePath);
                            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                            activityLogRepository.save(activityLog);
                            return ResponseHelper.buildResponse("Tạo thư mục thành công", HttpStatus.OK);
                        } else {
                            logger.error("Phản hồi MKDIRS không hợp lệ: " + response.getBody());
                            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                            activityLogRepository.save(activityLog);
                            return ResponseEntity.status(HttpStatus.OK)
                                    .body(new ResponseMess(50, "Không thể tạo thư mục: Phản hồi không hợp lệ"));
                        }
                    } catch (Exception e) {
                        logger.error("Lỗi khi parse phản hồi MKDIRS: " + e.getMessage(), e);
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Lỗi khi parse phản hồi MKDIRS: " + e.getMessage()));
                    }
                } else {
                    logger.error("Không thể tạo thư mục: " + hdfsPath + ", mã trạng thái: " + response.getStatusCode() + ", phản hồi: " + response.getBody());
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Không thể tạo thư mục, mã trạng thái: " + response.getStatusCode()));
                }
            } else {
                // Kiểm tra file không được làm parent
                if ("FILE".equalsIgnoreCase(dto.getType()) && storagePath.getId() != null && storagePathRepository.existsByParent(storagePath)) {
                    logger.error("File không được phép làm parent: " + subPath);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "File không được phép làm parent"));
                }

                webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=GETFILESTATUS", webHdfsBaseUrl, hdfsPath);
                boolean fileExists = false;
                try {
                    ResponseEntity<FileStatusResponse> statusResponse = restTemplate.getForEntity(webHdfsUrl, FileStatusResponse.class);
                    if (statusResponse.getStatusCode() == HttpStatus.OK && statusResponse.getBody() != null
                            && statusResponse.getBody().getFileStatus() != null
                            && "FILE".equalsIgnoreCase(statusResponse.getBody().getFileStatus().getType())) {
                        fileExists = true;
                    }
                } catch (RestClientException e) {
                    if (!e.getMessage().contains("404")) {
                        logger.error("Lỗi khi kiểm tra trạng thái file: " + hdfsPath + ", lỗi: " + e.getMessage(), e);
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Lỗi khi kiểm tra trạng thái file: " + e.getMessage()));
                    }
                }

                webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=CREATE&permission=%s%s",
                        webHdfsBaseUrl, hdfsPath, dto.getPermission(), fileExists ? "&overwrite=true" : "");

                ResponseEntity<String> createResponse = restTemplate.exchange(
                        webHdfsUrl, HttpMethod.PUT, null, String.class);

                if (createResponse.getStatusCode() == HttpStatus.TEMPORARY_REDIRECT) {
                    String redirectUrl = createResponse.getHeaders().getLocation().toString();
                    logger.info("WebHDFS URL used for file creation: {}", webHdfsUrl);
                    logger.info("WebHDFS redirect URL for file upload: {}", redirectUrl);
                    HttpEntity<String> entity = new HttpEntity<>(dto.getContent() != null ? dto.getContent() : "");
                    ResponseEntity<String> uploadResponse = restTemplate.exchange(
                            redirectUrl, HttpMethod.PUT, entity, String.class);

                    if (uploadResponse.getStatusCode() == HttpStatus.CREATED) {
                        storagePathRepository.save(storagePath);
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseHelper.buildResponse("Tạo file thành công", HttpStatus.OK);
                    } else {
                        logger.error("Không thể tạo file: " + hdfsPath + ", mã trạng thái: " + uploadResponse.getStatusCode() + ", phản hồi: " + uploadResponse.getBody());
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Không thể tạo file, mã trạng thái: " + uploadResponse.getStatusCode()));
                    }
                } else {
                    logger.error("Không thể khởi tạo file: " + hdfsPath + ", mã trạng thái: " + createResponse.getStatusCode() + ", phản hồi: " + createResponse.getBody());
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Không thể khởi tạo file, mã trạng thái: " + createResponse.getStatusCode()));
                }
            }
        } catch (Exception e) {
            logger.error("Lỗi khi tạo " + dto.getType().toLowerCase() + ": " + e.getMessage(), e);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage()));
        }
    }

    @Override
    public ResponseEntity<?> getStoragePathTree(String pathId, String ip)
    {
        String tenantId = TenantContextHolder.getTenantId();
        String content = "get storage path tree for tenant: " + tenantId;
        try {
            // Kiểm tra tenant tồn tại
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new RuntimeException("Tenant không tồn tại: " + tenantId));

            List<StoragePath> storagePaths;
            StoragePathTreeNodeDto rootNode = null;

            if (pathId == null || pathId.isEmpty()) {
                // Lấy tất cả StoragePath theo tenant
                storagePaths = storagePathRepository.findByTenant(tenant);
            } else {
                // Tìm StoragePath theo pathId
                StoragePath storagePath = storagePathRepository.findById(pathId)
                        .orElseThrow(() -> new RuntimeException("Not found ID: " + pathId));

                // Kiểm tra xem StoragePath có thuộc tenant không
                if (!storagePath.getTenant().getTenantId().equals(tenantId)) {
                    throw new RuntimeException("StoragePath không thuộc tenant: " + tenantId);
                }

                // Lấy tất cả StoragePath con (bao gồm chính nó) bắt đầu từ pathId
                storagePaths = storagePathRepository.findByTenantAndPathStartingWith(tenant, storagePath.getPath());
                rootNode = new StoragePathTreeNodeDto();
                rootNode.setId(storagePath.getId());
                rootNode.setPath(storagePath.getPath());
                rootNode.setPathSuffix(storagePath.getPathSuffix());
                rootNode.setType(storagePath.getType());
            }

            // Tạo map từ id sang node
            Map<String, StoragePathTreeNodeDto> nodeMap = new HashMap<>();
            List<StoragePathTreeNodeDto> rootNodes = new ArrayList<>();

            // Chuyển StoragePath thành StoragePathTreeNodeDto
            for (StoragePath path : storagePaths) {
                StoragePathTreeNodeDto node = new StoragePathTreeNodeDto();
                node.setId(path.getId());
                node.setPath(path.getPath());
                node.setPathSuffix(path.getPathSuffix());
                node.setType(path.getType());
                nodeMap.put(path.getId(), node);
                node.setStoragePath(path.getParent());
            }

            // Xây dựng cây
            for (StoragePath path : storagePaths) {
                StoragePathTreeNodeDto node = nodeMap.get(path.getId());
                if (pathId == null || pathId.isEmpty()) {
                    // Trường hợp không có pathId: thêm các node gốc
                    if (path.getParent() == null) {
                        rootNodes.add(node);
                    } else {
                        StoragePath parent = path.getParent();
                        if (parent.getId() != null) {
                            StoragePathTreeNodeDto parentNode = nodeMap.get(parent.getId());
                            if (parentNode != null) {
                                if (parentNode.getChildren() == null) {
                                    parentNode.setChildren(new ArrayList<>());
                                }
                                parentNode.getChildren().add(node);
                            }
                        }
                    }
                } else {
                    // Trường hợp có pathId: chỉ thêm node vào cây nếu nó là con của pathId
                    if (path.getId().equals(pathId)) {
                        rootNodes.add(node);
                    } else {
                        StoragePath parent = path.getParent();
                        if (parent != null && parent.getId() != null) {
                            StoragePathTreeNodeDto parentNode = nodeMap.get(parent.getId());
                            if (parentNode != null) {
                                if (parentNode.getChildren() == null) {
                                    parentNode.setChildren(new ArrayList<>());
                                }
                                parentNode.getChildren().add(node);
                            }
                        }
                    }
                }
            }

            // Ghi log hoạt động
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLog);

            // Trả về danh sách các node gốc (hoặc node bắt đầu từ pathId)
            return ResponseHelper.buildResponse(rootNodes, HttpStatus.OK);

        } catch (RuntimeException e) {
            logger.error("Lỗi khi lấy cây thư mục: " + e.getMessage(), e);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Lỗi khi lấy cây thư mục: " + e.getMessage()));
        }
         catch (Exception e) {
            logger.error("Lỗi không xác định khi lấy cây thư mục: " + e.getMessage(), e);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage()));
        }
    }

    private boolean checkPathExistsOnHdfs(String hdfsPath, String type) {
        String webHdfsPath = hdfsPath.startsWith("/") ? hdfsPath.substring(1) : hdfsPath; // Loại bỏ / đầu nếu có
        String webHdfsUrl = String.format("%s/%s?op=GETFILESTATUS&user.name=%s", webHdfsBaseUrl, WEBHDFS_PREFIX + encPath(webHdfsPath), encQueryNullable(hdfsUser));
        logger.info("Checking path existence with URL: {}", webHdfsUrl);
        try {
            ResponseEntity<FileStatusResponse> response = restTemplate.getForEntity(webHdfsUrl, FileStatusResponse.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null
                    && response.getBody().getFileStatus() != null) {
                String actualType = response.getBody().getFileStatus().getType();
                logger.info("Path {} exists, type: {}", hdfsPath, actualType);
                return type.equalsIgnoreCase(actualType);
            } else {
                logger.warn("Path {} check failed, status: {}, body: {}", hdfsPath, response.getStatusCode(), response.getBody());
            }
        } catch (RestClientException e) {
            logger.warn("Path {} does not exist or error checking status: {}", hdfsPath, e.getMessage());
        }
        return false;
    }

    @Override
    @Transactional
    public ResponseEntity<?> rename(RenameRequestDto request, String ip) {
        String content = "admin rename path in HDFS: " + request.getPathId() + " to " + request.getNewName();
        try {
            // Kiểm tra tenant
            String tenantId = TenantContextHolder.getTenantId();
            if (tenantId == null) {
                logger.error("Tenant ID không được tìm thấy trong TenantContextHolder");
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Tenant ID không được tìm thấy"));
            }
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new RuntimeException("Tenant không tồn tại: " + tenantId));
            logger.info("Tenant ID: {}, Name: {}", tenant.getTenantId(), tenant.getName());

            // Kiểm tra pathId
            Optional<StoragePath> storagePathOpt = storagePathRepository.findById(request.getPathId());
            if (!storagePathOpt.isPresent()) {
                logger.error("Không tìm thấy đường dẫn: " + request.getPathId());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không tìm thấy đường dẫn: " + request.getPathId()));
            }
            StoragePath storagePath = storagePathOpt.get();
            logger.info("StoragePath details: ID={}, Path={}, Type={}, ParentID={}, TenantID={}",
                    storagePath.getId(), storagePath.getPath(), storagePath.getType(),
                    storagePath.getParent() != null ? storagePath.getParent().getId() : null,
                    storagePath.getTenant().getTenantId());

            // Kiểm tra tenant
            if (!storagePath.getTenant().getTenantId().equals(tenantId)) {
                logger.error("Đường dẫn không thuộc về tenant: " + tenantId);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Đường dẫn không thuộc về tenant"));
            }

            // Kiểm tra không được đổi tên thư mục gốc tenant
            if (storagePath.getIsRoot()) {
                logger.error("Không thể đổi tên thư mục gốc tenant: " + request.getPathId());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không thể đổi tên thư mục gốc tenant"));
            }

            // Tạo đường dẫn HDFS từ StoragePath
            String basePath = hadoopRootPath.endsWith("/") ? hadoopRootPath.substring(0, hadoopRootPath.length() - 1) : hadoopRootPath;
            String srcHdfsPath = normalizeAbs(basePath + "/" + storagePath.getPath()).replaceAll("/+", "/");
            String parentPath = storagePath.getPath().substring(0, storagePath.getPath().lastIndexOf("/"));
            String dstHdfsPath = normalizeAbs(basePath + "/" + parentPath + "/" + request.getNewName()).replaceAll("/+", "/");

            logger.info("srcHdfsPath: {}, dstHdfsPath: {}, storagePathType: {}", srcHdfsPath, dstHdfsPath, storagePath.getType());

            // Chuẩn bị WebHDFS URL cho RENAME với đường dẫn đầy đủ
            String webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=RENAME&destination=%s%s",
                    webHdfsBaseUrl, srcHdfsPath, dstHdfsPath,
                    hdfsUser != null ? "&user.name=" + encQueryNullable(hdfsUser) : "");
            webHdfsUrl = webHdfsUrl.replaceAll("(?<!:)//+", "/"); // Loại bỏ / thừa
            logger.info("WebHDFS URL used for rename: {}", webHdfsUrl);

            // Cấu hình RestTemplate với CloseableHttpClient và retry
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultCookieStore(new BasicCookieStore())
                    .setRetryHandler(new DefaultHttpRequestRetryHandler(2, true)) // Retry 2 lần
                    .build();
            HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
            factory.setConnectTimeout(10000);
            factory.setReadTimeout(10000);
            RestTemplate restTemplate = new RestTemplate(factory);

            // Thêm header User-Agent
            HttpHeaders headers = new HttpHeaders();
            headers.add("User-Agent", "curl/7.68.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Gửi yêu cầu RENAME tới HDFS
            ResponseEntity<String> response = restTemplate.exchange(webHdfsUrl, HttpMethod.PUT, entity, String.class);
            logger.info("RENAME response: statusCode={}, request headers={}, response headers={}, full body={}",
                    response.getStatusCode(), entity.getHeaders(), response.getHeaders(), response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                String body = response.getBody();
                if (body == null || body.trim().isEmpty()) {
                    logger.error("Response body is null or empty");
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Response body is null or empty"));
                }

                ObjectMapper mapper = new ObjectMapper();
                try {
                    JsonNode jsonNode = mapper.readTree(body);
                    boolean isSuccess = jsonNode.path("boolean").asBoolean(true);
                    logger.info("Parsed isSuccess value: {}", isSuccess);
                    if (isSuccess) {
                        updatePathAfterRename(storagePath, request.getNewName(), tenant);
                        activityLogRepository.save(new ActivityLog(1, ip, 67L, "admin", content, new Date(), "PUT"));
                        return ResponseHelper.buildResponse("Đổi tên thành công: " + srcHdfsPath + " → " + dstHdfsPath, HttpStatus.OK);
                    }
                    else {
                        JsonNode remoteException = jsonNode.path("RemoteException");
                        String errorMessage = remoteException.isMissingNode() ? "Không xác định" : remoteException.path("message").asText();
                        if (!remoteException.isMissingNode()) {
                            logger.error("RemoteException details: exception={}, message={}",
                                    remoteException.path("exception").asText(), errorMessage);
                        } else {
                            logger.warn("No RemoteException found, possible causes: destination exists or session issue");
                        }
                        logger.error("Phản hồi RENAME không thành công: full body={}, Lỗi: {}", body, errorMessage);
                        ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                        activityLogRepository.save(activityLog);
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Không thể đổi tên: " + errorMessage));
                    }
                } catch (JsonProcessingException e) {
                    logger.error("Lỗi khi parse JSON response: {}", e.getMessage(), e);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi khi parse phản hồi JSON: " + e.getMessage()));
                } catch (Exception e) {
                    logger.error("Lỗi không xác định khi xử lý phản hồi: {}", e.getMessage(), e);
                    ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                    activityLogRepository.save(activityLog);
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi không xác định: " + e.getMessage()));
                }
            } else {
                logger.error("Không thể đổi tên: {} → {}, mã trạng thái: {}, phản hồi: {}",
                        srcHdfsPath, dstHdfsPath, response.getStatusCode(), response.getBody());
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không thể đổi tên, mã trạng thái: " + response.getStatusCode() + ", phản hồi: " + response.getBody()));
            }
        } catch (Exception e) {
            logger.error("Lỗi khi đổi tên: {}", e.getMessage(), e);
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLog);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage()));
        }
    }

    /**
     * Cập nhật lại đường dẫn trong DB sau khi rename trên HDFS thành công
     * @param storagePath StoragePath cần đổi tên
     * @param newName Tên mới
     * @param tenant Tenant hiện tại
     */
    @Transactional
    public void updatePathAfterRename(StoragePath storagePath, String newName, Tenant tenant) {
        String oldPath = storagePath.getPath();
        String parentPath = oldPath.substring(0, oldPath.lastIndexOf("/"));
        String newPath = parentPath + "/" + newName;

        storagePath.setPath(newPath);
        storagePath.setPathSuffix(newName);
        storagePath.setDateModified(new Date());

        if (storagePath.getType() == 2) { // thư mục
            List<StoragePath> children = storagePathRepository.findByTenantAndPathStartingWith(tenant, oldPath + "/");
            for (StoragePath child : children) {
                String childRelativePath = child.getPath().substring(oldPath.length());
                child.setPath(newPath + childRelativePath);
                child.setDateModified(new Date());
            }
            storagePathRepository.saveAll(children);
        }

        storagePathRepository.save(storagePath);
    }

    @Override
    @Transactional
    public ResponseEntity<?> delete(DeleteDtoV2 deleteDto, String ip) {
        String pathId = deleteDto.getId();
        String content = "admin delete path in HDFS: " + pathId;

        try {
            // Kiểm tra tenant
            String tenantId = TenantContextHolder.getTenantId();
            if (tenantId == null) {
                logger.error("Tenant ID không được tìm thấy trong TenantContextHolder");
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Tenant ID không được tìm thấy"));
            }
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new RuntimeException("Tenant không tồn tại: " + tenantId));
            logger.info("Tenant ID: {}, Name: {}", tenant.getTenantId(), tenant.getName());

            // Kiểm tra pathId
            Optional<StoragePath> storagePathOpt = storagePathRepository.findById(pathId);
            if (!storagePathOpt.isPresent()) {
                logger.error("Không tìm thấy đường dẫn: {}", pathId);
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không tìm thấy đường dẫn: " + pathId));
            }
            StoragePath storagePath = storagePathOpt.get();
            logger.info("StoragePath details: ID={}, Path={}, Type={}, ParentID={}, TenantID={}",
                    storagePath.getId(), storagePath.getPath(), storagePath.getType(),
                    storagePath.getParent() != null ? storagePath.getParent().getId() : null,
                    storagePath.getTenant().getTenantId());

            // Kiểm tra tenant
            if (!storagePath.getTenant().getTenantId().equals(tenantId)) {
                logger.error("Đường dẫn không thuộc về tenant: {}", tenantId);
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Đường dẫn không thuộc về tenant"));
            }

            // Kiểm tra không được xóa thư mục gốc tenant
            if (storagePath.getIsRoot()) {
                logger.error("Không thể xóa thư mục gốc tenant: {}", pathId);
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không thể xóa thư mục gốc tenant"));
            }

            // Tạo đường dẫn HDFS
            String basePath = hadoopRootPath.endsWith("/") ? hadoopRootPath.substring(0, hadoopRootPath.length() - 1) : hadoopRootPath;
            String hdfsPath = normalizeAbs(basePath + "/" + storagePath.getPath()).replaceAll("/+", "/");

            logger.info("hdfsPath: {}, storagePathType: {}", hdfsPath, storagePath.getType());

            // Chuẩn bị URL WebHDFS cho DELETE
            String webHdfsUrl = String.format("%s/webhdfs/v1/%s?op=DELETE&recursive=%s&skipTrash=true%s",
                    webHdfsBaseUrl,
                    hdfsPath,
                    storagePath.getType() == 2 ? "true" : "false",
                    hdfsUser != null ? "&user.name=" + encQueryNullable(hdfsUser) : "");
            webHdfsUrl = webHdfsUrl.replaceAll("(?<!:)//+", "/"); // loại bỏ // thừa
            logger.info("WebHDFS URL used for delete: {}", webHdfsUrl);

            // Cấu hình RestTemplate với HttpClient
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultCookieStore(new BasicCookieStore())
                    .setRetryHandler(new DefaultHttpRequestRetryHandler(2, true))
                    .build();
            HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
            factory.setConnectTimeout(10000);
            factory.setReadTimeout(10000);
            RestTemplate restTemplate = new RestTemplate(factory);

            // Header
            HttpHeaders headers = new HttpHeaders();
            headers.add("User-Agent", "curl/7.68.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Gửi request DELETE
            ResponseEntity<String> response = restTemplate.exchange(webHdfsUrl, HttpMethod.DELETE, entity, String.class);
            logger.info("DELETE response: statusCode={}, request headers={}, response headers={}, full body={}",
                    response.getStatusCode(), entity.getHeaders(), response.getHeaders(), response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                String body = response.getBody();
                if (body == null || body.trim().isEmpty()) {
                    logger.error("Response body is null or empty");
                    activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Response body is null or empty"));
                }

                ObjectMapper mapper = new ObjectMapper();
                try {
                    JsonNode jsonNode = mapper.readTree(body);
                    boolean isSuccess = jsonNode.path("boolean").asBoolean(false);
                    logger.info("Parsed isSuccess value: {}", isSuccess);
                    if (isSuccess) {
                        // Xóa DB sau khi HDFS thành công
                        if (storagePath.getType() == 2) {
                            List<StoragePath> children = storagePathRepository.findByTenantAndPathStartingWith(tenant, storagePath.getPath() + "/");
                            logger.info("Found {} child paths to delete for directory: {}", children.size(), storagePath.getPath());
                            storagePathRepository.deleteAll(children);
                        }
                        storagePathRepository.delete(storagePath);
                        activityLogRepository.save(new ActivityLog(1, ip, 67L, "admin", content, new Date(), "DELETE"));
                        return ResponseHelper.buildResponse("Xóa thành công: " + hdfsPath, HttpStatus.OK);
                    } else {
                        JsonNode remoteException = jsonNode.path("RemoteException");
                        String errorMessage = remoteException.isMissingNode() ? "Không xác định" : remoteException.path("message").asText();
                        if (!remoteException.isMissingNode()) {
                            logger.error("RemoteException details: exception={}, message={}",
                                    remoteException.path("exception").asText(), errorMessage);
                        }
                        logger.error("Phản hồi DELETE không thành công: full body={}, Lỗi: {}", body, errorMessage);
                        activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                        return ResponseEntity.status(HttpStatus.OK)
                                .body(new ResponseMess(50, "Không thể xóa: " + errorMessage));
                    }
                } catch (JsonProcessingException e) {
                    logger.error("Lỗi khi parse JSON response: {}", e.getMessage(), e);
                    activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi khi parse phản hồi JSON: " + e.getMessage()));
                } catch (Exception e) {
                    logger.error("Lỗi không xác định khi xử lý phản hồi: {}", e.getMessage(), e);
                    activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                    return ResponseEntity.status(HttpStatus.OK)
                            .body(new ResponseMess(50, "Lỗi không xác định: " + e.getMessage()));
                }
            } else {
                logger.error("Không thể xóa: {}, mã trạng thái: {}, phản hồi: {}",
                        hdfsPath, response.getStatusCode(), response.getBody());
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Không thể xóa, mã trạng thái: " + response.getStatusCode() + ", phản hồi: " + response.getBody()));
            }
        } catch (Exception e) {
            logger.error("Lỗi khi xóa: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage()));
        }
    }


    @Override
    public ResponseEntity<?> getStoragePathTreeById(String pathId, String ip) {

        {
            String tenantId = TenantContextHolder.getTenantId();
            String content = "get storage path tree for tenant: " + tenantId;
            try {
                // Kiểm tra tenant tồn tại
                Tenant tenant = tenantRepository.findById(tenantId)
                        .orElseThrow(() -> new RuntimeException("Tenant không tồn tại: " + tenantId));

                List<StoragePath> storagePaths;
                StoragePathTreeNodeDto rootNode = null;


                // Tìm StoragePath theo pathId
                List<StoragePath> storagePath =
                        storagePathRepository.findByStoragePath(pathId, tenantId); // theo Cách 1/2/3

                List<StoragePathDto> result = storagePath.stream()
                        .map(this::toDto)
                        .collect(Collectors.toList());

                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                return ResponseHelper.buildResponse(result, HttpStatus.OK);


//                // Kiểm tra xem StoragePath có thuộc tenant không
//                if (!storagePath.getTenant().getTenantId().equals(tenantId)) {
//                    throw new RuntimeException("StoragePath không thuộc tenant: " + tenantId);
//                }







                // Trả về danh sách các node gốc (hoặc node bắt đầu từ pathId)


            } catch (RuntimeException e) {
                logger.error("Lỗi khi lấy cây thư mục: " + e.getMessage(), e);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Lỗi khi lấy cây thư mục: " + e.getMessage()));
            } catch (Exception e) {
                logger.error("Lỗi không xác định khi lấy cây thư mục: " + e.getMessage(), e);
                ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLog);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage()));
            }
        }
    }




    public StoragePathDto toDto(StoragePath sp) {
        StoragePathDto dto = new StoragePathDto();
        dto.setId(sp.getId());
        dto.setPathSuffix(sp.getPathSuffix());
        dto.setPath(sp.getPath());
        dto.setIsRoot(sp.getIsRoot());
        dto.setLength(sp.getLength());
        dto.setPermission(sp.getPermission());
        dto.setReplication(sp.getReplication());
        dto.setType(sp.getType());
        dto.setBlockSize(sp.getBlockSize());
        dto.setAccessTime(sp.getAccessTime());
        dto.setOwner(sp.getOwner());
        dto.setOwnerType(sp.getOwnerType());
        dto.setIsRecyleBin(sp.getIsRecyleBin());
        dto.setDateCreated(sp.getDateCreated());
        dto.setDateModified(sp.getDateModified());

        // Nếu entity có quan hệ children

        return dto;
    }


    @Transactional
    public void applyMoveInDb(StoragePath srcp,
                              StoragePath dstp,
                              StoragePathRepository storagePathRepository) {

        // 1) Chuẩn hoá path
        final String spath = normalizeDbPath(srcp.getPath());
        final String dpath = normalizeDbPath(dstp.getPath());

        // 2) Chặn move vào chính subtree của mình
        if (dpath.equals(spath) || dpath.startsWith(spath + "/")) {
            throw new IllegalArgumentException("Destination is inside source subtree");
        }

        // 3) Tính path mới của node gốc khi DI CHUYỂN VÀO THƯ MỤC ĐÍCH (không đổi tên)
        final String srcBaseName = extractLastSegment(spath);
        final String newRootPath = normalizeDbPath(dpath + "/" + srcBaseName);

        // 4) Không cho va chạm đích
        if (storagePathRepository.findByPath(newRootPath).isPresent()) {
            throw new IllegalStateException("A node already exists at destination path: " + newRootPath);
        }

        // 5) Lấy subtree và khoá ghi (nếu có method forUpdate; nếu không, dùng method thường)
        final List<StoragePath> subtree;
        List<StoragePath> subtree1;
        try {
            subtree1 = storagePathRepository.findAllByPathWithPrefixForUpdate(spath);
        } catch (Exception ignoreIfNoLockMethod) {
            // fallback nếu bạn chưa tạo method có @Lock
            subtree1 = storagePathRepository.findAllByPathWithPrefix(spath);
        }

        subtree = subtree1;
        final java.util.Date now = new java.util.Date();

        // 6) Duyệt và thay thế prefix + cập nhật parent cho node gốc
        for (StoragePath node : subtree) {
            String oldPath = normalizeDbPath(node.getPath());
            String updated;

            if (oldPath.equals(spath)) {
                // node gốc: set path = newRootPath, parent = dstp
                updated = newRootPath;
                node.setParent(dstp);
            } else if (oldPath.startsWith(spath + "/")) {
                String tail = oldPath.substring(spath.length()); // bắt đầu bằng "/..."
                updated = normalizeDbPath(newRootPath + tail);
            } else {
                continue; // không thuộc subtree (hiếm khi xảy ra với query prefix)
            }

            node.setPath(updated);
            node.setPathSuffix(extractLastSegment(updated));
            node.setDateModified(now);
        }

        // 7) Lưu lại một lần
        storagePathRepository.saveAll(subtree);
    }

    /* ================== Utils ngắn gọn ================== */
    private static String normalizeDbPath(String p) {
        if (p == null || p.isEmpty()) return "";
        String s = p.trim().replaceAll("/{2,}", "/");
        if (s.length() > 1 && s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static String extractLastSegment(String normalizedPath) {
        if (normalizedPath == null || normalizedPath.isEmpty()) return "";
        int slash = normalizedPath.lastIndexOf('/');
        return (slash >= 0) ? normalizedPath.substring(slash + 1) : normalizedPath;
    }

}