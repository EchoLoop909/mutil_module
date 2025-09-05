package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.BearTokenLogin;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.SettingRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.repository.UserRepository;
import bkav.com.springboot.security.auth.JwtService;
import bkav.com.springboot.security.auth.OAuth2Constants;
import bkav.com.springboot.security.auth.Oauth2Config;
import bkav.com.springboot.security.jwt.JwtUtils;
import bkav.com.springboot.security.services.UserDetailsServiceImpl;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.apache.oltu.oauth2.client.OAuthClient;
import org.apache.oltu.oauth2.client.URLConnectionClient;
import org.apache.oltu.oauth2.client.request.OAuthClientRequest;
import org.apache.oltu.oauth2.client.response.OAuthClientResponse;
import org.apache.oltu.oauth2.common.exception.OAuthProblemException;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.apache.oltu.oauth2.common.message.types.GrantType;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@CrossOrigin(maxAge = 3600)
@RestController
public class LoginController1 {

    @Autowired
    private UserRepository userRepository;



    private static final Logger logger = LoggerFactory.getLogger(LoginController1.class);
    @Autowired
    private RedisTemplate redisTemplate;


//    @Autowired
//    private AuthenticationManager authenticationManager;

    @Autowired
    Oauth2Config oauth2Config;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private RedisTemplate template;


    @Autowired
    private SettingRepository settingRepository;

    @Autowired
    private JwtUtils jwtUtils;


    @Autowired
    private ActivityLogRepository activityLogRepository;



    @Value("${OIDC_LOGOUT_ENDPOINT}")
    private String OIDC_LOGOUT ;

    @Value("${callBackUrlLogout}")
    private String callBackUrlLogout;


    @Value("${tokenEndpoint}")
    private String tokenEndpoint ;

    @Value("${consumerKey}")
    private String consumerKey ;

    @Value("${consumerSecret}")
    private String consumerSecret;

    @Value("${callBackUrlLogin}")
    private String callBackUrlLogin;

    private static final Logger LOGGER = (Logger) LoggerFactory.getLogger(LoginController1.class);
    @Autowired
    private TenantRepository tenantRepository;

    @GetMapping(value = "/login")
    public ResponseEntity<Object> getTokenEnd(HttpServletRequest request, HttpServletResponse response
            , @RequestParam(required = false, value = "code") String code, @RequestParam(value = "session_state", required = false) String session_state
    ) throws IOException, OAuthSystemException, OAuthProblemException {
        LOGGER.info("CALL  login AT "+ new Date());
        LOGGER.info("code "+code  );
        LOGGER.info("session_state "+session_state);
        System.out.println("code  " + code);
        System.out.println("session  " + session_state);
        BearTokenLogin tokenSSO = null;
        BearTokenLogin bearTokenLogin = new BearTokenLogin();
        if (session_state != null && code != null)
        {
            tokenSSO = getTokenSSO(request, response, code, session_state);
            return ResponseHelper.buildResponse(tokenSSO, HttpStatus.OK);
        }
        if (code == null || session_state == null) {
            LOGGER.info(" CODE HERE AT  "+new Date());
            OAuthClientRequest authRequest = oauth2Config.buildOauthRequest(request);
            bearTokenLogin.setToken(authRequest.getLocationUri());
            return ResponseHelper.buildFalseResponse(HttpStatus.BAD_REQUEST, new ResponseMess(400, "Login sso false "));
        }

        if (tokenSSO == null) {
            return ResponseHelper.buildFalseResponse(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(500, "Token not found"));
        } else {
            LOGGER.info("bearTokenLogin.toString() " + bearTokenLogin.toString());
            return ResponseHelper.buildResponse(bearTokenLogin, HttpStatus.OK);
        }
    }

    @GetMapping(value = "/AuthorUrl")
    public ResponseEntity<Object> getAuthorUrl(HttpServletRequest request, HttpServletResponse response) throws IOException, OAuthSystemException, OAuthProblemException {
        String content = "admin get author url";
        int type = 1;
        try {
            OAuthClientRequest authRequest = oauth2Config.buildOauthRequest(request);
            ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseImport(authRequest, HttpStatus.OK);
        } catch (Exception e) {
            ActivityLog activityLogSave = new ActivityLog(0, "127.0.0.1", 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseImport(null, HttpStatus.EXPECTATION_FAILED);
        }
        // response.sendRedirect(authRequest.getLocationUri());
    }

    @GetMapping(value = "/logoutSSO")
    public ResponseEntity<Object> logout111(HttpServletRequest request, HttpServletResponse response
            ,@RequestParam(value = "session_state" ) String session_state,
                                            @RequestParam(value = "idToken" ) String idToken
    ) {
        System.out.println("tesst -----------------");
        if (session_state == null || idToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        StringBuilder logoutUrl = new StringBuilder();

        if (session_state != null && idToken != null) {

            logoutUrl.append(OIDC_LOGOUT);
            logoutUrl.append("?id_token_hint=");
            logoutUrl.append(idToken);
            logoutUrl.append("&post_logout_redirect_uri=");
            logoutUrl.append(callBackUrlLogout);
//            logoutUrl.append("&state=");
//            logoutUrl.append(session_state);
            LOGGER.info( "logout url  "+ logoutUrl.toString());
        }

        return ResponseHelper.getResponseImport(logoutUrl.toString(), HttpStatus.OK);
    }


    private BearTokenLogin getTokenSSO(HttpServletRequest request, HttpServletResponse response, String code, String sessionState) {
        String organization = null;
        HttpSession session = request.getSession(false);
        String token = null;
        String jwt = "";
        String userClientKey = null;

        if (session == null) {
            session = request.getSession(true);
        }

        System.out.println("Code: " + code);
        System.out.println("Session state (input): " + sessionState);

        String idToken = null;

        try {
            // Lấy session_state từ request
            String sessionState1 = request.getParameter(OAuth2Constants.SESSION_STATE);
            System.out.println("Session state (param): " + sessionState1);

            // Tạo token request chuẩn (dùng body)
            final OAuthClientRequest accessRequest = OAuthClientRequest
                    .tokenLocation(tokenEndpoint)
                    .setGrantType(GrantType.AUTHORIZATION_CODE)
                    .setClientId(consumerKey)
                    .setClientSecret(consumerSecret)
                    .setRedirectURI(callBackUrlLogin)
                    .setCode(code)
                    .buildBodyMessage(); // ✅ Chuẩn OAuth2

            // Cấu hình SSL để tin tưởng mọi chứng chỉ (chỉ dùng DEV)
            try {
                SSLContext sc = SSLContext.getInstance("SSL");
                TrustManager[] trustAllCerts = new TrustManager[]{
                        new X509TrustManager() {
                            public X509Certificate[] getAcceptedIssuers() { return null; }
                            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                        }
                };
                sc.init(null, trustAllCerts, new SecureRandom());
                SSLContext.setDefault(sc);
                HttpsURLConnection.setDefaultHostnameVerifier((urlHostName, sessionSSL) -> true);
            } catch (Exception sslEx) {
                sslEx.printStackTrace();
            }

            // Gửi request lấy access token
            final OAuthClient oAuthClient = new OAuthClient(new URLConnectionClient());
            System.out.println("Sending token request...");
            final OAuthClientResponse oAuthResponse = oAuthClient.accessToken(accessRequest);

            // Parse response
            idToken = oAuthResponse.getParam("id_token");
            String username = "";
            String tenant = "";
            if (idToken != null) {
                LOGGER.info("✅ ID token received: " + idToken);
                DecodedJWT claims = JwtService.getClaims(idToken);
                username = claims.getSubject();
//                organization = claims.getClaim("organization").asString();
                tenant =  claims.getClaim("tenant").asString();
//                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//                template.opsForValue().set(userDetails.getUsername(), userDetails, 60, TimeUnit.MINUTES);
                template.opsForValue().set(jwt, jwt, 60, TimeUnit.MINUTES);



                LOGGER.info("✅ Username: " + username);
                LOGGER.info("✅ Organization: " + organization);
                LOGGER.info("Tenant: " + tenant);
            }

            // Lấy thông tin người dùng từ DB
            User user = new User();
            try {
                List<User> userList = userRepository.findUserByUseName(username);
                if (!userList.isEmpty()) {
                    user = userList.get(0);
                }
                LOGGER.info("User info: " + user);
            } catch (Exception dbEx) {
                LOGGER.warn("Error fetching user info: " + dbEx.getMessage());
            }
            // Trả về kết quả
            BearTokenLogin bearTokenLogin = new BearTokenLogin();
            bearTokenLogin.setUserName(username);
            bearTokenLogin.setOrganDomain(organization);
            bearTokenLogin.setUsers(user);
            bearTokenLogin.setSession_state(sessionState1); // ✅ dùng session state thực tế
            bearTokenLogin.setTenant(tenant);



            // Lấy role từ DB
            List<String> roles = userRepository.findRolesByUserId(user.getId(), tenant);
            bearTokenLogin.setRoles(roles);
//            if (!roles.isEmpty()) {
//                bearTokenLogin.setRole(roles.get(0));
//            }

            // Thêm thông tin thời gian
            bearTokenLogin.setCurrentTime(LocalDateTime.now());
            bearTokenLogin.setTokenExpireTime(LocalDateTime.now().plusMinutes(30));

            // Decode token gốc
            DecodedJWT decoded = JwtService.getClaims(idToken);

            // Sinh lại token mới từ thông tin cũ + mới
            String newToken = JwtService.createCustomTokenFromIdToken(decoded, bearTokenLogin, jwtSecret);
            bearTokenLogin.setToken(newToken); // Ghi đè token mới vào BearTokenLogin
            String tenantName = tenantRepository.findById(tenant)
                    .map(Tenant::getName)
                    .orElse("");
            bearTokenLogin.setTenantName(tenantName);

            return bearTokenLogin;


        } catch (Exception e) {
            LOGGER.error("❌ Error when getting token from SSO", e);
            return null;
        }


    }
    @Value("${bkav.app.jwtSecretTest}")
    private String jwtSecret;

    public static JSONObject requestToJson(final OAuthClientRequest accessRequest) {

        JSONObject obj = new JSONObject();
        obj.append("tokenEndPoint", accessRequest.getLocationUri());
        obj.append("request body", accessRequest.getBody());

        return obj;
    }

    public static JSONObject responseToJson(final OAuthClientResponse oAuthResponse) {

        JSONObject obj = new JSONObject();
        obj.append("status-code", "200");
        obj.append("id_token", oAuthResponse.getParam("id_token"));
        obj.append("access_token", oAuthResponse.getParam("access_token"));
        return obj;

    }



    private static String getClientIp(HttpServletRequest request) {

        String remoteAddr = "";

        if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }

        return remoteAddr;
    }







}