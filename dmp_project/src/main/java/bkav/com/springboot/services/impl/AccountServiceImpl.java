package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.captcha.VerifyCaptcha;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.helper.SsoHelper;
import bkav.com.springboot.mapper.DepartmentMapper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.SsoDto.SyncInfo;
import bkav.com.springboot.models.Dto.SsoDto.UserDtoSso;
import bkav.com.springboot.models.Dto.SsoDto.UserDtoSsoResponse;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.ExcelDTO.Success;
import bkav.com.springboot.payload.request.ChangePasswordRequest;
import bkav.com.springboot.payload.request.LoginRequest;
import bkav.com.springboot.payload.request.SignupRequest;
import bkav.com.springboot.payload.request.UpdateUserRequest;
import bkav.com.springboot.payload.response.JwtResponse;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.*;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.security.jwt.JwtUtils;
import bkav.com.springboot.security.services.UserDetailsImpl;
import bkav.com.springboot.services.AccountService;
import bkav.com.springboot.services.ActivityLogService;
import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.transaction.Transactional;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
//
//import static bkav.com.springboot.payload.util.Content.page;
//import static com.sun.nio.zipfs.ZipFileAttributeView.AttrID.size;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);
    @Autowired
    private SsoHelper ssoHelper;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartsmentRepository departmentRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;

    @Value("${sso_domain}")
    private String sso_domain;

    @Value("${external.api.get-user-db-url}")
    private String externalApiGetUserDbUrl;

    @Value("${token.url.keycloack}")
    private String tokenUrlKey;

    @Value("${keycloak.username}")
    private String keycloakUsername;

    @Value("${keycloak.password}")
    private String keycloakPassword;

    @Qualifier("bCryptPasswordEncoder")
    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private RedisTemplate template;

    @Autowired
    private SettingRepository settingRepository;
    @Autowired
    UserCurrent userCurrent;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private SessionRegistry sessionRegistry;

    private static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#&()–[{}]:;',?/*~$^+=<>]).{8,20}$";

    private static final Pattern pattern = Pattern.compile(PASSWORD_PATTERN);
    @Autowired
    private AccountService accountService;

    @Autowired
    private KeycloakClientService keycloakClientService;

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> registerAccount(SignupRequest signUpRequest, String ip) {
        String content = "admin user register";
        int type = 1;
        System.out.println(signUpRequest);
        try {
            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Tên người dùng đã được sử dụng!", true, false));
            }
            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Email đã được sử dụng!", true, false));
            }
            if (!isValid(signUpRequest.getPassword())) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Mật khẩu không đúng định dạng phải hơn 6 ký tự và có chữ in hoa và ký tự đặc biệt !", true, false));
            }
            if (containsSequences(signUpRequest.getUsername(), signUpRequest.getPassword())) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Mật khẩu chứa tên đăng nhập!", true, false));
            }
            User user = new User(signUpRequest.getUsername(), signUpRequest.getEmail(), encoder.encode(signUpRequest.getPassword()), signUpRequest.getAddress(), signUpRequest.getFullname(), signUpRequest.getCode(), signUpRequest.getGender(), signUpRequest.getMobile());
            System.out.println("AccountServiceIpml endcode: " + encoder.encode(signUpRequest.getPassword()));
            Set<Long> strRoles = signUpRequest.getRoles();
            Set<RoleGroup> roles = new HashSet<>();

            if (strRoles == null) {
                Optional<RoleGroup> roleGroup = roleRepository.findByName("permission-role");
                if (roleGroup.isPresent()) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.REGISTER_FAIL, true, false));
                }
                roles.add(roleGroup.get());
            } else {
                try {
                    strRoles.stream().forEach(id -> {
                        Optional<RoleGroup> roleGroup = roleRepository.findById(Long.valueOf(id));
                        roles.add(roleGroup.get());
                    });
                } catch (Exception E) {
                    logger.info("Some role id not exsit !");
                }
            }

            List<Long> deptIds_raw = signUpRequest.getDepartments();
            Set<Departments> departmentsList = new HashSet<>();
            for (int i = 0; i < deptIds_raw.size(); i++) {
                try {
                    Departments departments = departmentRepository.getById(deptIds_raw.get(i));
                    departmentsList.add(departments);
                } catch (Exception e) {
                    logger.info("Department id: " + deptIds_raw.get(i) + " not exsit !");
                }
            }

            user.setDepartments(departmentsList);
            user.setRoles(roles);

//            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//            System.out.println("----" + userDetails);
            user.setCreatedBy("username");
            user.setUpdatedBy("username");
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            user.setStatus(true);
            user.setDelete(false);

            System.out.println(TenantContextHolder.getTenantId());
            Tenant tenant = new Tenant();
            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
            user.setTenant(tenant);
            System.out.println(TenantContextHolder.getTenantId());



            userRepository.save(user);
//            createUserInKeycloak(signUpRequest);
            for (Departments departments : user.getDepartments()) {
                departmentRepository.insertUserToDept(departments.getId(), Long.valueOf(0), user.getId(), true, Long.valueOf(0));
            }
//            Optional<User> user1 = userRepository.findByUsername(userDetails.getUsername());
//            ActivityLog activityLog = new ActivityLog();
//            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
//                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
//                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.REGISTER);
//            } else {
//                activityLog.setActivityType(ActivityType.ADMIN_READ);
//                activityLog.setContent(Content.ADMIN + " " + Content.REGISTER);
//            }
//            activityLog.setUsername(userDetails.getUsername());
//            activityLog.setIp(ip);
//            activityLog.setUserId(user1.get().getId());
//            activityLogRepository.save(activityLog);

            // Tạo một HttpClient với cấu hình bỏ qua xác minh chứng chỉ SSL
            HttpClient httpClient = HttpClients.custom()
                    .setSSLContext(SSLContextBuilder.create().loadTrustMaterial((chain, authType) -> true).build())
                    .build();
            // Tạo header chứa thông tin xác thực
            HttpHeaders headers = new HttpHeaders();
            headers.set("accept", "application/scim+json");
            headers.set("Content-Type", "application/scim+json");
            headers.set("Authorization", "Basic YWRtaW46YWRtaW4=");
            // Tạo payload JSON dựa trên thông tin của người dùng mới tạo
            String jsonPayload = "{"
                    + "\"schemas\": [],"
                    + "\"name\": {},"
                    + "\"userName\": \"" + signUpRequest.getUsername() + "\","
                    + "\"password\": \"" + signUpRequest.getPassword() + "\","
                    + "\"emails\": [\"" + signUpRequest.getEmail() + "\"],"
                    + "\"phoneNumbers\": [{\"type\": \"mobile\", \"value\": \"" + signUpRequest.getMobile() + "\"}],"
                    + "\"urn:ietf:params:scim:schemas:extension:enterprise:2.0:User\": {\"organization\": \"Bkav\"}"
                    + "}";

            try {
                // Tạo đối tượng HttpPost với URL cần gửi yêu cầu
                HttpPost request = new HttpPost("https://is-dxp.demozone.vn/t/carbon.super/scim2/Users");
                // Lấy tất cả các tiêu đề từ HttpHeaders và đặt chúng vào yêu cầu HttpPost
                for (String key : headers.keySet()) {
                    String value = headers.getFirst(key);
                    request.addHeader(key, value);
                }
                // Đặt payload vào yêu cầu
                request.setEntity(new StringEntity(jsonPayload));
                // Gửi yêu cầu và nhận phản hồi
                HttpResponse response = httpClient.execute(request);
                // Kiểm tra mã trạng thái của phản hồi
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode >= 200 && statusCode < 300) {
                    logger.info("User created on SSO successfully.");
                } else {
                    logger.info("Failed to create user on SSO.");
                }
            } catch (IOException e) {
                // Xử lý ngoại lệ khi gửi yêu cầu
                e.printStackTrace();
            }

            logger.info("insert success activity log");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(5, e.getMessage()));
        }
    }


//    public void createUserInKeycloak(SignupRequest signUpRequest) {
//        try {
//            String token = getAccessTokenFromKeycloak();
//
//            String url = "https://is-bvh.demozone.vn/admin/realms/master/users";
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setBearerAuth(token);
//            headers.setContentType(MediaType.APPLICATION_JSON);
//
//            // Payload người dùng
//            Map<String, Object> userPayload = new HashMap<>();
//            userPayload.put("enabled", true);
//            userPayload.put("username", signUpRequest.getUsername());
//            userPayload.put("email", signUpRequest.getEmail());
//            userPayload.put("firstName", signUpRequest.getFullname());
//
//            // Thuộc tính bổ sung (số điện thoại)
//            Map<String, Object> attributes = new HashMap<>();
//            attributes.put("mobile", Arrays.asList(signUpRequest.getMobile()));
//            userPayload.put("attributes", attributes);
//
//            // Mật khẩu
//            Map<String, Object> credential = new HashMap<>();
//            credential.put("type", "password");
//            credential.put("value", signUpRequest.getPassword());
//            credential.put("temporary", false);
//
//            List<Map<String, Object>> credentials = new ArrayList<>();
//            credentials.add(credential);
//            userPayload.put("credentials", credentials);
//
//            // Gửi yêu cầu
//            HttpEntity<Map<String, Object>> request = new HttpEntity<>(userPayload, headers);
//            RestTemplate restTemplate = new RestTemplate();
//            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
//
//            // Kiểm tra phản hồi
//            if (response.getStatusCode().is2xxSuccessful()) {
//                logger.info("✅ Đã tạo user trên Keycloak thành công.");
//            } else {
//                logger.warn("❌ Tạo user trên Keycloak thất bại. Status: " + response.getStatusCode());
//                logger.warn("Response body: " + response.getBody());
//            }
//        } catch (Exception ex) {
//            logger.error("❌ Lỗi khi gọi API Keycloak: ", ex);
//        }
//    }


    public String checkRegisterAccount(SignupRequest signUpRequest, String ip) {
        System.out.println(signUpRequest);
        try {


            if (userRepository.checkUserExists(signUpRequest.getUsername(), signUpRequest.getEmail(), signUpRequest.getMobile()) != 0) {
                return "2";
            }

            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                return "1";
            }
            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                return "1";
            }
            if (!isValid(signUpRequest.getPassword())) {
                return "1";
            }
            if (containsSequences(signUpRequest.getUsername(), signUpRequest.getPassword())) {
                return "1";
            }
            User user = new User(signUpRequest.getUsername(), signUpRequest.getEmail(), encoder.encode(signUpRequest.getPassword()), signUpRequest.getAddress(), signUpRequest.getFullname(), signUpRequest.getCode(), signUpRequest.getGender(), signUpRequest.getMobile());
            Set<Long> strRoles = signUpRequest.getRoles();
            Set<RoleGroup> roles = new HashSet<>();

            if (strRoles == null) {
                Optional<RoleGroup> roleGroup = roleRepository.findByName("permission-role");
                if (roleGroup.isPresent()) {
                    return "1";
                }
                roles.add(roleGroup.get());
            } else {
                try {
                    strRoles.stream().forEach(id -> {
                        Optional<RoleGroup> roleGroup = roleRepository.findById(Long.valueOf(id));
                        roles.add(roleGroup.get());
                    });
                } catch (Exception E) {
                    System.out.println(E);
                }
            }
            user.setRoles(roles);
            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = userDetails.getUsername();
            user.setCreatedBy(username);
            user.setUpdatedBy(username);
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            user.setStatus(true);
            user.setDelete(false);
            userRepository.save(user);
            Optional<User> user1 = userRepository.findByUsername(userDetails.getUsername());
            ActivityLog activityLog = new ActivityLog();
            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.REGISTER);
            } else {
                activityLog.setActivityType(ActivityType.ADMIN_READ);
                activityLog.setContent(Content.ADMIN + " " + Content.REGISTER);
            }
            activityLog.setUsername(userDetails.getUsername());
            activityLog.setIp(ip);
            activityLog.setUserId(user1.get().getId());
            activityLogRepository.save(activityLog);
            logger.info("insert success activity log");

            return "0";
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return "1";
        }
    }

    @Override
    public ResponseEntity<?> syncSSO(HttpServletResponse response, HttpServletRequest request) {
        int sync_success = 0;
        int exitedInfo = 0;
        int sync_false = 0;
        long totalInfo = userRepository.count();
        List<Success> successList = new ArrayList<>();
        List<Error> errorList = new ArrayList<>();
        List<User> UsersNotInSso = new ArrayList<>();
        UserDtoSsoResponse userDtoSsoResponses = new UserDtoSsoResponse();
        try {
            UsersNotInSso = userRepository.findBySsoFalse();
            userDtoSsoResponses = getUsers();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (UsersNotInSso != null) {
            for (User user : UsersNotInSso) {
                boolean check = false;
                for (UserDtoSso userDtoSso : userDtoSsoResponses.getResources()) {
                    if (userDtoSso.getUserName().equals(user.getUsername())) {
                        exitedInfo++;
                        check = true;
                    }
                }
                if (!check) {
                    int checkInserSso = 2;
                    try {
                        checkInserSso = ssoHelper.inserUser(user);

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                    if (checkInserSso == 1) {
                        sync_success++;
                        user.setSso(true);
                        userRepository.save(user);
                    } else if (checkInserSso == 0) {
                        user.setSso(true);
                        userRepository.save(user);
                        exitedInfo++;
                    } else if (checkInserSso == 2) {
                        sync_false++;
                    }
                }
            }
        }

        long syncedInfo = totalInfo - UsersNotInSso.size();

        return new ResponseEntity<>(new SyncInfo(sync_success, exitedInfo, sync_false, totalInfo, syncedInfo), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> login(HttpServletRequest request, LoginRequest loginRequest, boolean isRemember, String gRecaptchaResponse, String ip) {
        try {
            if (gRecaptchaResponse != null) {
                if (VerifyCaptcha.verify(gRecaptchaResponse) == false)
                    return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.CHECK_CAPTCHA, true, false));
            }
            Optional<User> userRequest = userRepository.findByUsername(loginRequest.getUsername());
            if (!userRequest.isPresent()) {
                if (countRequest(request))
                    return ResponseEntity.ok(new MessageResponse(Status.CAPTCHA, Message.LOGIN_CAPTCHA, true, false));

                else return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.LOGIN_FAIL, true, false));
            }
            boolean result = encoder.matches(loginRequest.getPassword(), userRequest.get().getPassword());
            System.out.println("---------result   " + result);
            if (result == false) {
                if (countRequest(request))
                    return ResponseEntity.ok(new MessageResponse(Status.CAPTCHA, Message.LOGIN_CAPTCHA, true, false));
                else return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.LOGIN_FAIL, true, false));
            }
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getUsername()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            int expiration_Token = 0;
            if (isRemember) {
                expiration_Token = 345600000;
            } else {
                Setting setting = settingRepository.getById(Long.valueOf(2));
                if (setting != null) {
                    expiration_Token = setting.getGiaTri();
                }
            }
            String jwt = jwtUtils.generateJwtToken(authentication, expiration_Token);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            // save redis
            template.opsForValue().set(userDetails.getUsername(), userDetails, 60, TimeUnit.MINUTES);
            template.opsForValue().set(jwt, jwt, 60, TimeUnit.MINUTES);

            logger.info("login success username: " + userDetails.getUsername());
            boolean status = false;
            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
            if (user.get().getRememberPassword() == 1) status = true;
            Optional<User> user1 = userRepository.findByUsername(userDetails.getUsername());
            ActivityLog activityLog = new ActivityLog();
            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
                activityLog.setActivityType(ActivityType.LOGIN);
                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.LOGIN);
            } else {
                activityLog.setActivityType(ActivityType.ADMIN_CREATE);
                activityLog.setContent(Content.ADMIN + " " + Content.LOGIN);
            }
            activityLog.setUsername(userDetails.getUsername());
            activityLog.setIp(ip);
            activityLog.setUserId(user1.get().getId());
            activityLogRepository.save(activityLog);
            logger.info("insert success activity log");
            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, new JwtResponse(jwt, userDetails.getUsername(), userDetails.getEmail(), status, Math.toIntExact(user.get().getId())), true, false));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.ok(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> logout(String token, String ip) {
        try {
//            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//            Optional<User> user1 = userRepository.findByUsername(userDetails.getUsername());
//            ActivityLog activityLog = new ActivityLog();
//            activityLog.setActivityType(ActivityType.LOGOUT);
//            activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.LOGOUT);
//            activityLog.setUsername(userDetails.getUsername());
//            activityLog.setIp(ip);
//            activityLog.setUserId(user1.get().getId());
//            activityLogRepository.save(activityLog);
//            logger.info("insert success activity log");
            template.delete(token);
            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.LOGOUT_SUCCESS, true, false));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.ok(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

//    @Override
//    @Transactional
//    public ResponseEntity<?> getList(String name, Long id, int page, int size, String ip) {
//        String content = "admin user get list";
//        int type = 1;
//        try {
////            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//            List<User> users = new ArrayList<>();
//            Pageable paging = PageRequest.of(page, size);
//            Page<User> pageUser = null;
//            Map<String, Object> response = new HashMap<>();
//            if (name == null && id == null) {
//                pageUser = userRepository.findAllByDeleteFalse(paging);
//                response.put("currentPage", (pageUser.getNumber() + 1));
//                users = pageUser.getContent();
//                response.put("totalPages", pageUser.getTotalPages());
//            } else if (id == null) {
//                pageUser = userRepository.search(name, TenantContextHolder.getTenantId() ,paging);
//                users = pageUser.getContent();
//                if (users.isEmpty()) {
//                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                            .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với tên: " + name, false, false));
//                }
//                response.put("currentPage", (pageUser.getNumber() + 1));
//                response.put("totalPages", pageUser.getTotalPages());
//            }
//            else {
//                users = userRepository.findAllByDeleteFalseAndId(id);
//                if (users.isEmpty()) {
//                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                            .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với ID: " + id, false, false));
//                }
//                response.put("currentPage", (1));
//                response.put("totalPages", 1);
//
//            }
//
//            // response.put("pages", users);
//            response.put("totalItems", userRepository.findAllByDeleteFalse().size());
//
//            System.out.println(response);
//            logger.info("get list page success page: " + page + " size: " + size);
////            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
////            ActivityLog activityLog = new ActivityLog();
////            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
////                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
////                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.GET_LIST_USER);
////            } else {
////                activityLog.setActivityType(ActivityType.ADMIN_READ);
////                activityLog.setContent(Content.ADMIN + " " + Content.GET_LIST_USER);
////            }
////            activityLog.setUsername(userDetails.getUsername());
////            activityLog.setIp(ip);
////            activityLog.setUserId(user.get().getId());
////            activityLogRepository.save(activityLog);
//            List<UserGetDto> listResults = new ArrayList<>();
//            for (int i = 0; i < users.size(); i++) {
//                UserGetDto results = modelMapper.map(users.get(i), UserGetDto.class);
//                results.setRoleName(userRepository.getNameOfRolesByUserId(users.get(i).getId()));
//                results.setDeptName(userRepository.getNameOfDeptByUserId(users.get(i).getId()));
//                listResults.add(results);
//            }
//            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponses(listResults, pageUser.getTotalElements(), pageUser.getTotalPages(), HttpStatus.OK);
//        } catch (Exception e) {
//            logger.error("error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//            activityLogRepository.save(activityLogSave);
//            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
//        }
//    }

@Override
@Transactional
public ResponseEntity<?> getList(String name, Long id, int page, int size, String ip) {
    String content = "admin user get list";
    int type = 1;
    try {
        List<User> users = new ArrayList<>();
        Pageable paging = PageRequest.of(page, size);
        Page<User> pageUser;
        Map<String, Object> response = new HashMap<>();

        // Trường hợp tìm tất cả
        if (name == null && id == null) {
            pageUser = userRepository.findAllByDeleteFalse(paging);
            users = pageUser.getContent();
        }
        // Trường hợp tìm theo name
        else if (id == null) {
            pageUser = userRepository.search(name, TenantContextHolder.getTenantId(), paging);
            users = pageUser.getContent();
            if (users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với tên: " + name, false, false));
            }
        }
        // Trường hợp tìm theo ID
        else {
            users = userRepository.findAllByDeleteFalseAndId(id);
            if (users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với ID: " + id, false, false));
            }
            // Tạo Page<User> thủ công từ List<User>
            pageUser = new PageImpl<>(users, PageRequest.of(0, users.size()), users.size());
        }

        // Mapping User -> UserGetDto
        List<UserGetDto> listResults = new ArrayList<>();
        for (User user : users) {
            UserGetDto dto = modelMapper.map(user, UserGetDto.class);
            dto.setRoleName(userRepository.getNameOfRolesByUserId(user.getId()));
            dto.setDeptName(userRepository.getNameOfDeptByUserId(user.getId()));
            listResults.add(dto);
        }

        // Ghi log hoạt động
        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
        activityLogRepository.save(activityLogSave);

        return ResponseHelper.getResponses(
                listResults,
                pageUser.getTotalElements(),
                pageUser.getTotalPages(),
                HttpStatus.OK
        );

    } catch (Exception e) {
        logger.error("error: " + e.getMessage(), e);
        ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
        activityLogRepository.save(activityLogSave);
        return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
    }
}


    @Override
    public ResponseEntity<?> update(UpdateUserRequest user, String ip) {
        String content = "admin user update";
        int type = 1;
        try {
            if (!userRepository.existsById(Long.valueOf(user.getId()))) {
                logger.info("user not exits id: " + user.getId());
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.status(HttpStatus.OK)
                        .body(new MessageResponse(Status.EXITS, "User with id " + user.getId() + " not found", false, false));
            } else {
//                UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//                String username = userDetails.getUsername();
                Set<Integer> strRoles = user.getRoles();
                User user2 = new User();
                if (strRoles == null) {
                    Optional<RoleGroup> roleGroup = roleRepository.findByName("ROLE_USER");
                    if (roleGroup.isPresent()) {
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                        activityLogRepository.save(activityLogSave);
                        return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.REGISTER_FAIL, true, false));
                    }
                    int idRole = Math.toIntExact(roleGroup.get().getId());
                    userRoleRepository.insertUserRole(user.getId(), idRole);
                } else {
                    try {
                        Set<RoleGroup> roleGroups = new HashSet<>();
                        strRoles.stream().forEach(idRole -> {
                            Optional<RoleGroup> roleGroup = roleRepository.findById(Long.valueOf(idRole));
                            roleGroups.add(roleGroup.get());
                        });
                        user2.setRoles(roleGroups);
                    } catch (Exception E) {
                        System.out.println(E);
                    }
                    List<Long> deptIds_raw = user.getDepartments();
                    Set<Departments> departmentsList = new HashSet<>();
                    for (int i = 0; i < deptIds_raw.size(); i++) {
                        try {
                            Departments departments = departmentRepository.getById(deptIds_raw.get(i));
                            departmentsList.add(departments);
                        } catch (Exception e) {
                            logger.info("Department id: " + deptIds_raw.get(i) + " not exsit !");
                        }
                    }

                    User user1 = userRepository.getById(Long.valueOf(user.getId()));
                    user2.setId(user1.getId());
                    if (userRepository.findUserByName(user.getUsername()) != null && !userRepository.findUserByName(user.getUsername()).getId().equals(user1.getId())) {
                        logger.info("username already exists: " + user.getUsername());
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                        activityLogRepository.save(activityLogSave);
                        return ResponseEntity.ok(new MessageResponse(Status.EXITS, "Username already exists", false, false));
                    }
                    user2.setUsername(user.getUsername());
                    user2.setPassword(user1.getPassword());
                    if (userRepository.findByEmail(user.getEmail()).isPresent() && !userRepository.findByEmail(user.getEmail()).get().getId().equals(user1.getId())) {
                        logger.info("email already exists: " + user.getEmail());
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                        activityLogRepository.save(activityLogSave);
                        return ResponseEntity.ok(new MessageResponse(Status.EXITS, "Email already exists", false, false));
                    }
                    user2.setEmail(user.getEmail());
                    user2.setRememberPassword(user1.getRememberPassword());
                    user2.setCreatedBy(user1.getCreatedBy());
                    user2.setUpdatedBy("username");
                    user2.setCreateTime(user1.getCreateTime());
                    user2.setUpdateTime(new Date());
                    user2.setStatus(user.isStatus());
                    user2.setDelete(user.isDelete());
                    user2.setMobile(user.getMobile());
                    user2.setGender(user.getGender());
                    user2.setCode(user.getCode());
                    user2.setFullname(user.getFullname());
                    user2.setAddress(user.getAddress());
                    BeanUtils.copyProperties(user2, user1);
                    user1.setDepartments(departmentsList);
                    Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                            .orElseThrow(() -> new RuntimeException("Tenant not found"));
                    user1.setTenant(tenant);
                    userRepository.saveAndFlush(user1);
                    userRepository.deleteRelationShipByUser(user1.getId());
                    for (Departments departments : user1.getDepartments()) {
                        departmentRepository.insertUserToDept(departments.getId(), Long.valueOf(0), user1.getId(), true, Long.valueOf(0));
                    }
                }
                logger.info("update success user id: " + user.getId());
//                Optional<User> user1 = userRepository.findByUsername(userDetails.getUsername());
                ActivityLog activityLog = new ActivityLog();
//                if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
//                    activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
//                    activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.UPDATE_USER);
//                } else {
//                    activityLog.setActivityType(ActivityType.ADMIN_UPDATE);
//                    activityLog.setContent(Content.ADMIN + " " + Content.UPDATE_USER);
//                }
//                activityLog.setUsername(userDetails.getUsername());
//                activityLog.setIp(ip);
//                activityLog.setUserId(user1.get().getId());
//                activityLogRepository.save(activityLog);
                logger.info("update success activity log");
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }

    }

    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin user delete";
        int type = 1;
        try {
//            if (!userRepository.existsById(Long.valueOf(deleteDto.getId()))) {
//                logger.info("user not exits id: " + deleteDto.getId());
//                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
//                activityLogRepository.save(activityLogSave);
//                return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                        .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với ID: " , false, false));
//            } else {
////                userRoleRepository.delete(deleteDto.getId());
//                User user = userRepository.getById(deleteDto.getId());
//                user.setDelete(true);
////                userRepository.deleteById(Long.valueOf(deleteDto.getId()));
//                userRepository.save(user);
//                userRepository.deleteRelationShipByUser(deleteDto.getId());
////                userRepository.delete(userRepository.findUserById(deleteDto.getId()));
//                logger.info("delete success page id: " + deleteDto.getId());
////                User user1 = userCurrent.getUser();
////                String type = ActivityType.DELETE + Content.user;
////                activityLogService.create(user1, ip, type, Content.DELETE_USER);
                User user = userRepository.getById(Long.valueOf(deleteDto.getId()));
            if (user == null) {
                logger.info("user not exits id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(Status.EXITS, "Không tìm thấy user với ID: " + deleteDto.getId(), false, false));
            }

            userRepository.deleteById(Long.valueOf(deleteDto.getId()));
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));

        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> changePassword(ChangePasswordRequest changePasswordRequest, String ip) {
        try {
            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
            User userDto = userRepository.getById(Long.valueOf(changePasswordRequest.getId()));
            if (userDto == null) {
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.USER_NOT_EXITS, true, false));
            }
            if (!isValid(changePasswordRequest.getPassword())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, Message.PASSWORD_FORMAT, true, false));
            }
            if (containsSequences(userDto.getUsername(), changePasswordRequest.getPassword())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, Message.PASSWORD_CONTAINS, true, false));
            }
            boolean result = encoder.matches(changePasswordRequest.getPassword(), userDto.getPassword());
            if (result) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, Message.PASSWORD_DUPLICATE, true, false));
            }
            User user2 = new User();
            user2.setId(userDto.getId());
            user2.setUsername(userDto.getUsername());
            user2.setPassword(encoder.encode(changePasswordRequest.getPassword()));
            user2.setEmail(userDto.getEmail());
            user2.setCreatedBy(userDto.getCreatedBy());
            user2.setUpdatedBy(user.get().getUsername());
            user2.setCreateTime(userDto.getCreateTime());
            user2.setUpdateTime(new Date());
            user2.setRoles(userDto.getRoles());
            user2.setStatus(true);
            user2.setDelete(false);
            BeanUtils.copyProperties(user2, userDto);
            userRepository.saveAndFlush(userDto);
            logger.info("change password success user id: " + changePasswordRequest.getId());
            ActivityLog activityLog = new ActivityLog();
            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.CHANGE_PASSWORD);
            } else {
                activityLog.setActivityType(ActivityType.CHANGE_PASSWORD);
                activityLog.setContent(Content.ADMIN + " " + Content.CHANGE_PASSWORD);
            }
            activityLog.setUsername(userDetails.getUsername());
            activityLog.setIp(ip);
            activityLog.setUserId(user.get().getId());
            activityLogRepository.save(activityLog);
            logger.info("insert success activity log");
            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.CHANGE_PASSWORD, true, false));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> resetPassword(ChangePasswordRequest changePasswordRequest, String ip) {
        try {
            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
            User userDto = userRepository.getById(Long.valueOf(changePasswordRequest.getId()));
            if (userDto == null) {
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.USER_NOT_EXITS, true, false));
            }
            if (!isValid(changePasswordRequest.getPassword())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, Message.PASSWORD_FORMAT, true, false));
            }
            if (containsSequences(userDto.getUsername(), changePasswordRequest.getPassword())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, Message.PASSWORD_CONTAINS, true, false));
            }
            User user2 = new User();
            user2.setId(userDto.getId());
            user2.setUsername(userDto.getUsername());
            user2.setPassword(encoder.encode(changePasswordRequest.getPassword()));
            user2.setEmail(userDto.getEmail());
            user2.setCreatedBy(userDto.getCreatedBy());
            user2.setUpdatedBy(user.get().getUsername());
            user2.setCreateTime(userDto.getCreateTime());
            user2.setUpdateTime(new Date());
            user2.setRoles(userDto.getRoles());
            user2.setStatus(true);
            user2.setDelete(false);
            BeanUtils.copyProperties(user2, userDto);
            userRepository.saveAndFlush(userDto);
            logger.info("change password success user id: " + changePasswordRequest.getId());
            ActivityLog activityLog = new ActivityLog();
            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.CHANGE_PASSWORD);
            } else {
                activityLog.setActivityType(ActivityType.CHANGE_PASSWORD);
                activityLog.setContent(Content.ADMIN + " " + Content.CHANGE_PASSWORD);
            }
            activityLog.setUsername(userDetails.getUsername());
            activityLog.setIp(ip);
            activityLog.setUserId(user.get().getId());
            activityLogRepository.save(activityLog);
            logger.info("insert success activity log");
            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.CHANGE_PASSWORD, true, false));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getUserOnline() {

        //List<Object> list1= sessionRegistry.;

        List<UserDetails> list = sessionRegistry.getAllPrincipals()
                .stream()
                .filter(principal -> principal instanceof UserDetails)
                .map(UserDetails.class::cast)
                .collect(Collectors.toList());

        List<UserDetails> listUser = new ArrayList<>();
        listUser.add(list.get(0));
        for (int i = 1; i < list.size(); i++) {
            int sum = 0;
            for (int j = 0; j < listUser.size(); j++) {
                if (list.get(i).getUsername().toString().equals(list.get(j).getUsername().toString())) {
                    sum++;
                }
            }
            if (sum == 0) {
                listUser.add(list.get(i));
            }
        }
        return ResponseHelper.getResponse(listUser, 1, HttpStatus.OK);


    }

    @Override
    public ResponseEntity<?> getSessionOnline() {
        List<Object> list1 = sessionRegistry.getAllPrincipals();

        List<UserDetails> list = sessionRegistry.getAllPrincipals()
                .stream()
                .filter(principal -> principal instanceof UserDetails)
                .map(UserDetails.class::cast)
                .collect(Collectors.toList());

        return ResponseHelper.getResponse(list, 1, HttpStatus.OK);
    }

    @Override
    @EnableTenantFilter
    public Object getListByDeptId(Long deptId, int pageIdx, int pageSize, String ip) {
        String content = "admin user get list by department";
        int type = 1;
        try {
            List<User> userList = new ArrayList<>();
            List<UserGetByDeptDto> results = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<User> pageTest;

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//            String name = authentication.getName();
            String name = null;

//            if (name.equals("anonymousUser")) {
//                name = new String("");
//            }

            System.out.println("name: " + name);
            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));
            pageTest = userRepository.findUserByDepartment(deptId, tenant.getTenantId() ,paging);
            userList = pageTest.getContent();
            for (int i = 0; i < userList.size(); i++) {
                UserGetByDeptDto dto = modelMapper.map(userList.get(i), UserGetByDeptDto.class);
//                dto.setPositionName(userRepository.getNameOfPositionByUserId(userList.get(i).getId(), deptId));
//                dto.setJobTitlesName(userRepository.getNameOfJobtitleByUserId(userList.get(i).getId(), deptId));
//                dto.setJobtitleId(userRepository.getJobtitleId(userList.get(i).getId(), deptId));
//                dto.setPosittionId(userRepository.getPositionId(userList.get(i).getId(), deptId));
                results.add(dto);
            }
            logger.info("get list User by DepartmentID success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(results, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    public boolean isValid(final String password) {
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }

    public boolean countRequest(HttpServletRequest request) {
        try {
            int count = 1;
            Setting setting_N = settingRepository.getById(Long.valueOf(3));
            int n_token = setting_N.getGiaTri();
            Setting setting_X = settingRepository.getById(Long.valueOf(4));
            int x_token = setting_X.getGiaTri();
            String ipAddress = request.getHeader("X-FORWARDED-FOR");
            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }
            logger.info("ipAddress: " + ipAddress);
            HttpSession session = request.getSession();
            logger.info("session: " + session.getId());
            if (template.opsForValue().get(ipAddress) != null) {
                int countOld = (int) template.opsForValue().get(ipAddress) + 1;
                template.opsForValue().set(ipAddress, countOld, template.getExpire(ipAddress, TimeUnit.SECONDS), TimeUnit.SECONDS);
            } else {
                template.opsForValue().set(ipAddress, count, (x_token * 60), TimeUnit.SECONDS);
            }
            if (template.opsForValue().get(session.getId()) != null) {
                int countOld = (int) template.opsForValue().get(session.getId()) + 1;
                template.opsForValue().set(session.getId(), countOld, template.getExpire(session.getId(), TimeUnit.SECONDS), TimeUnit.SECONDS);
            } else {
                template.opsForValue().set(session.getId(), count, (x_token * 60), TimeUnit.SECONDS);
            }
            logger.info("count ipAddress: " + template.opsForValue().get(ipAddress));
            logger.info("ipAddress time expire: " + template.getExpire(ipAddress, TimeUnit.SECONDS));
            logger.info("count session id: " + template.opsForValue().get(session.getId()));
            logger.info("session id time expire: " + template.getExpire(session.getId(), TimeUnit.SECONDS));
            if ((int) template.opsForValue().get(ipAddress) > n_token || (int) template.opsForValue().get(session.getId()) > n_token)
                return true;
            else return false;
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return false;
        }
    }

    public Boolean containsSequences(String uname, String pwd) {
        Boolean contains = false;
        int count = 0;
        for (int i = 0; i < pwd.length(); i++) {
            String kyTu = String.valueOf(pwd.charAt(i));
            if (uname.contains(kyTu)) {
                count++;
            }
        }
        if (count > 4) {
            contains = true;
        }
        return contains;
    }

    public UserDtoSsoResponse getUsers() {
        String apiUrl = sso_domain + "/scim2/Users/.search";
        HttpPost postRequest = new HttpPost(apiUrl);
        postRequest.setHeader("Authorization", "Basic YWRtaW46YWRtaW4=");
        postRequest.setHeader("Content-Type", "application/scim+json");

        try {
            // JSON body for the POST request
            String json = "{\n" +
                    "    \"schemas\": [\n" +
                    "        \"urn:ietf:params:scim:api:messages:2.0:SearchRequest\"\n" +
                    "    ],\n" +
                    "    \"startIndex\": 1,\n" +
                    "    \"count\": 100\n" +
                    "}";

            // Set the JSON body to the POST request
            StringEntity entity = new StringEntity(json);
            postRequest.setEntity(entity);

            // Setup SSL context to trust all certificates
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial((chain, authType) -> true)
                    .build();
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(sslContext)
                    .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                    .build();

            // Execute the POST request
            HttpResponse response = httpClient.execute(postRequest);
            org.apache.http.HttpEntity responseEntity = response.getEntity();
            String responseString = EntityUtils.toString(responseEntity);

            // Parse the JSON response to UserDtoSsoResponse
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(responseString, UserDtoSsoResponse.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getUsers11() {
        String apiUrl = sso_domain + "/wso2/scim/Users";
        HttpGet getRequest = new HttpGet(apiUrl);
        getRequest.setHeader("Authorization", "Basic YWRtaW46YWRtaW4=");
        getRequest.setHeader("Content-Type", "application/json");
        try {
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial((chain, authType) -> true)
                    .build();
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(sslContext)
                    .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                    .build();
            HttpResponse response = httpClient.execute(getRequest);
            org.apache.http.HttpEntity entity = response.getEntity();
            return EntityUtils.toString(entity);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @Service
    public class KeycloakClientService {

        public String getAccessToken() {
            String url = "https://is-bvh.demozone.vn/realms/master/protocol/openid-connect/token";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "password");
            body.add("client_id","lgsp_id");
            body.add("client_secret","jTxeRrgO39Fb5kRs5cMjDyzeyXGlpqHv");
            body.add("username", "admin");
            body.add("password", "admin");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            System.out.println(response.getBody().get("access_token"));
            return response.getBody().get("access_token").toString();
        }

        public List<Map<String, Object>> getUsersFromKeycloak(String token) {
            String url = "https://is-bvh.demozone.vn/admin/realms/master/users?enabled=true";

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

            HttpEntity<Void> request = new HttpEntity<>(headers);
            RestTemplate restTemplate = new RestTemplate();

            ResponseEntity<List> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    List.class
            );

            return response.getBody();
        }
    }

    private String getAccessTokenFromKeycloak() {
        String url = "https://is-bvh.demozone.vn/realms/master/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "lgsp_id");
        body.add("client_secret", "jTxeRrgO39Fb5kRs5cMjDyzeyXGlpqHv");
        body.add("username", "admin");
        body.add("password", "admin");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        return response.getBody().get("access_token").toString();
    }

    public List<User> getUserFromDb() {
        try {
            List<User> usersFromDb = userRepository.findAllByDeleteFalse();
            logger.debug("Retrieved {} users from database", usersFromDb.size());
            return usersFromDb;
        } catch (DataAccessException e) {
            logger.error("Database error while fetching users: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch users from database", e);
        }
    }

    @Override
    public ResponseEntity<?> compareUsersByUsername() {
        Map<String, List<String>> result = new HashMap<>();
        List<String> messages = new ArrayList<>();

        try {
            RestTemplate restTemplate = new RestTemplate();

        String endpoint = "api/auth/get_list_user_db";
        // Gọi API lấy danh sách từ DB
        String dbUrl = externalApiGetUserDbUrl + endpoint ;
        ResponseEntity<List> dbResponse = restTemplate.exchange(dbUrl, HttpMethod.GET, null, List.class);
        if (!dbResponse.getStatusCode().is2xxSuccessful() || dbResponse.getBody() == null) {
            messages.add("Không lấy được danh sách người dùng từ DB.");
            result.put("message", messages);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
        List<Map<String, Object>> dbUsers = dbResponse.getBody();

        String endpointKeycloack = "api/auth/keycloak_users";

        // Gọi API lấy danh sách từ Keycloak
        String keycloakUrl = externalApiGetUserDbUrl + endpointKeycloack;
        System.out.println(keycloakUrl);
        ResponseEntity<List> keycloakResponse = restTemplate.exchange(keycloakUrl, HttpMethod.GET, null, List.class);
        if (!keycloakResponse.getStatusCode().is2xxSuccessful() || keycloakResponse.getBody() == null) {
            messages.add(" Không lấy được danh sách người dùng từ Keycloak.");
            result.put("message", messages);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
        List<Map<String, Object>> keycloakUsers = keycloakResponse.getBody();

        // Tạo tập hợp username từ DB và Keycloak
        Set<String> keycloakUsernames = keycloakUsers.stream()
                .map(user -> user.get("username") != null ? user.get("username").toString() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> dbUsernames = dbUsers.stream()
                .map(user -> user.get("username") != null ? user.get("username").toString() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Lấy access token Keycloak
        String tokenUrl = tokenUrlKey + "realms/master/protocol/openid-connect/token";
        System.out.println(tokenUrl);
        HttpHeaders tokenHeaders = new HttpHeaders();
        tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> tokenBody = new LinkedMultiValueMap<>();
        tokenBody.add("grant_type", "password");
        tokenBody.add("client_id", "lgsp_id");
        tokenBody.add("client_secret", "jTxeRrgO39Fb5kRs5cMjDyzeyXGlpqHv");
        tokenBody.add("username", keycloakUsername);
        tokenBody.add("password", keycloakPassword);

        HttpEntity<MultiValueMap<String, String>> tokenRequest = new HttpEntity<>(tokenBody, tokenHeaders);
        ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(tokenUrl, tokenRequest, Map.class);
        String accessToken = tokenResponse.getBody().get("access_token").toString();

        // Email từ Keycloak
        Set<String> keycloakEmails = keycloakUsers.stream()
                .map(user -> user.get("email") != null ? user.get("email").toString() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Map username -> fullname
        Map<String, String> usernameToFullname = keycloakUsers.stream()
                .filter(user -> user.get("username") != null)
                .collect(Collectors.toMap(
                        user -> user.get("username").toString(),
                        user -> {
                            String firstName = user.get("firstName") != null ? user.get("firstName").toString() : "";
                            String lastName = user.get("lastName") != null ? user.get("lastName").toString() : "";
                            return (firstName + " " + lastName).trim();
                        },
                        (a, b) -> a // giữ giá trị đầu tiên nếu trùng username
                ));

        int countToKeycloak = 0;
        int countToDb = 0;

        // Đồng bộ từ DB -> Keycloak
        List<String> onlyInDb = dbUsernames.stream()
                .filter(username -> !keycloakUsernames.contains(username))
                .collect(Collectors.toList());

        for (String username : onlyInDb) {
            Optional<User> optionalUser = userRepository.findByUsername(username);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();

                String url =keycloakUrl + "admin/realms/master/users";
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(accessToken);
                headers.setContentType(MediaType.APPLICATION_JSON);

                Map<String, Object> userPayload = new HashMap<>();
                userPayload.put("username", user.getUsername());
                userPayload.put("enabled", true);
                userPayload.put("firstName", user.getFullname() != null ? user.getFullname() : "");
                userPayload.put("lastName", "");

                String email = user.getEmail();
                if (email != null && !keycloakEmails.contains(email)) {
                    userPayload.put("email", email);
                }

                Map<String, Object> credentials = new HashMap<>();
                credentials.put("type", "password");
                credentials.put("value", "123abc@A");
                credentials.put("temporary", false);
                userPayload.put("credentials", Collections.singletonList(credentials));

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(userPayload, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                if (response.getStatusCode().is2xxSuccessful()) {
                    countToKeycloak++;
                }
            }
        }

        // Đồng bộ từ Keycloak -> DB
        List<String> onlyInKeycloak = keycloakUsernames.stream()
                .filter(username -> !dbUsernames.contains(username))
                .collect(Collectors.toList());

        for (String username : onlyInKeycloak) {
            Optional<User> existingUserOpt = userRepository.findByUsername(username);
            if (existingUserOpt.isPresent() && !existingUserOpt.get().isDelete()) {
                continue;
            }

            User user = new User();
            user.setUsername(username);
            user.setFullname(usernameToFullname.getOrDefault(username, ""));
            user.setPassword("admin123456");
            user.setEmail(username + "@gmail.com");
            user.setCreatedBy("admin");
            user.setUpdatedBy("admin");
            user.setUpdateTime(new Date());
            user.setDelete(false);
            user.setStatus(true);
            userRepository.save(user);
            countToDb++;
        }

        messages.add("Đồng bộ thành công " + countToKeycloak + " người dùng vào Keycloak và " + countToDb + " người dùng vào CSDL.");
        result.put("message", messages);
        return ResponseEntity.ok(result);

    } catch (Exception e) {
        logger.error(" Lỗi khi đồng bộ người dùng: {}", e.getMessage());
        result.put("message", Collections.singletonList(" Lỗi khi đồng bộ: " + e.getMessage()));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
}

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> findAllUsersByTenant(Long roleId ,  int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<User> users;

        try {
            users = userRepository.findByTenantIdAndNotDeleted(TenantContextHolder.getTenantId(), pageable);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi khi truy vấn user.");
        }

        List<User> listUsers = users.getContent();

        // Nếu roleId null hoặc 0 thì trả toàn bộ list user
        if (roleId == null || roleId == 0) {
            List<UserDTO> userDTOs = listUsers.stream().map(UserMapper::convertToDTO).collect(Collectors.toList());
            return ResponseHelper.getResponses(userDTOs, users.getTotalElements(), users.getTotalPages(), HttpStatus.OK);
        }

        // Nếu có roleId → lọc
        List<UserRole> listUserRole = userRoleRepository.findByRoleId(roleId);
        Set<Integer> userIdsWithRole = listUserRole.stream()
                .map(userRole -> userRole.getFkUserRole().getUserId())
                .collect(Collectors.toSet());

        List<UserDTO> filteredUsers = listUsers.stream()
                .filter(user -> userIdsWithRole.contains(user.getId().intValue())) // ép Long -> int
                .map(UserMapper::convertToDTO)
                .collect(Collectors.toList());


        int totalFiltered = filteredUsers.size();
        int totalPages = (int) Math.ceil((double) totalFiltered / size);

        return ResponseHelper.getResponses(filteredUsers, totalFiltered, totalPages, HttpStatus.OK);
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<Object> findAllUsersNotInDepartment(Long departmentId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<User> users;

        try {
            System.out.println(departmentId + ", " + page + ", " + size);
            System.out.println(TenantContextHolder.getTenantId());
            users = userRepository.findByTenantIdAndNotInDepartment(departmentId,TenantContextHolder.getTenantId(), pageable);
            System.out.println(users.getTotalElements());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi khi truy vấn user.");
        }

        List<UserDTO> userDTOs = users.getContent()
                .stream()
                .map(UserMapper::convertToDTO)
                .collect(Collectors.toList());

        return ResponseHelper.getResponses(
                userDTOs,
                users.getTotalElements(),
                users.getTotalPages(),
                HttpStatus.OK
        );
    }

    @Override
    public ResponseEntity<?> removeUserFromDepartment(Long userId, Long departmentId, String ip) {
        String content = "admin remove user from department";
        int type = 1;

        try {
            Optional<User> userOptional = userRepository.findById(userId);
            Optional<Departments> departmentOptional = departmentRepository.findById(departmentId);

            if (!userOptional.isPresent() || !departmentOptional.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(404, "User or Department not found"));
            }

            User user = userOptional.get();
            Departments department = departmentOptional.get();

            // Xóa department ra khỏi danh sách của user
            if (user.getDepartments().contains(department)) {
                user.getDepartments().remove(department);
                userRepository.save(user);
            } else {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, "User not in this department"));
            }

            ActivityLog log = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(log);

            logger.info("Remove userId=" + userId + " from departmentId=" + departmentId + " success");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("Error when removing user from department: " + e.getMessage());
            ActivityLog log = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(log);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Internal server error"));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<Object> findDepartmentsUserNotIn(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Departments> departments;

        try {
            System.out.println(userId + ", " + page + ", " + size);
            System.out.println(TenantContextHolder.getTenantId());
            departments = userRepository.findDepartmentsUserNotIn(userId, TenantContextHolder.getTenantId(), pageable);
            System.out.println(departments.getTotalElements());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi khi truy vấn phòng ban.");
        }

        List<DeptInsertDto> departmentDTOs = departments.getContent()
                .stream()
                .map(DepartmentMapper::toDto)
                .collect(Collectors.toList());

        return ResponseHelper.getResponses(
                departmentDTOs,
                departments.getTotalElements(),
                departments.getTotalPages(),
                HttpStatus.OK
        );
    }



}


