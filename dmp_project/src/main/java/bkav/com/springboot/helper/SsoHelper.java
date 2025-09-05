package bkav.com.springboot.helper;

import bkav.com.springboot.models.Dto.SsoDto.UserDtoSsoResponse;
import bkav.com.springboot.models.Dto.SsoDto.UserDtoSsoResponseUnique;
import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.payload.util.Dynamic.PropsUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class SsoHelper {

    @Autowired
    private ObjectMapper objectMapper;

    public  int  inserUser (User users){
        String givenName = users.getFullname();
        String familyName = users.getFullname();
        String userName = users.getUsername();
        String password = users.getPassword();
        String emails = users.getEmail();
        String organization = users.getDynamicContact().getDomain();
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build())
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {
            String apiUrl = PropsUtil.get("sso_domain") + "/t/carbon.super/scim2/Users";
            HttpPost postRequest = new HttpPost(apiUrl);
            // Setting the request headers
            postRequest.setHeader("Accept", "application/scim+json");
            postRequest.setHeader("Content-Type", "application/scim+json");
            // Setting the Authorization header
            String credentials = PropsUtil.get("edoc.sso.auth");
            String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
            postRequest.setHeader("Authorization", "Basic " + encodedCredentials);
            // Creating the JSON request body
            String jsonInputString = "{\n" +
                    "    \"schemas\": [],\n" +
                    "    \"name\": {\n" +
                    "        \"givenName\":" + givenName + ",\n" +
                    "        \"familyName\":" + familyName + ",\n" +
                    "    },\n" +
                    "    \"userName\":" + userName + " ,\n" +
                    "    \"password\":" + password + ",\n" +
                    "    \"emails\": [\n" + emails + "\n" +
                    "    ],\n" +
                    "\"roles\": [{\"value\": \"Internal/everyone\"}]," +
                    "    \"urn:ietf:params:scim:schemas:extension:enterprise:2.0:User\": {\n" +
                    "        \"organization\":" + organization + "\n" +
                    "    }\n" +
                    "}";
            // Setting the JSON request body
            StringEntity entity = new StringEntity(jsonInputString);
            postRequest.setEntity(entity);

            // Executing the request
            try  {
                CloseableHttpResponse response = httpClient.execute(postRequest) ;
                int statusCode = response.getStatusLine().getStatusCode();
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                // Checking the response code
                if (statusCode == 201) { // HTTP_CREATED
                    System.out.println("User created successfully.");
                }
                if (statusCode == 400)
                {
                    return 0;
                }
            }
            catch ( Exception e ) {
                e.printStackTrace();
            }
         return 1;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println( e.getMessage() );
            return 2 ;
        }
    }

    public UserDtoSsoResponse getUsers() {
        String apiUrl = bkav.com.springboot.helper.PropsUtil.get("sso_domain") +"/wso2/scim/Users";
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
            String responseString = EntityUtils.toString(entity);

            // Parse the JSON response to UserDtoSsoResponse
            return objectMapper.readValue(responseString, UserDtoSsoResponse.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String updateUser(String userId, String emails, String organization) {
        String apiUrl = "https://is-dxp.demozone.vn/scim2/Users/" + userId;
        HttpPatch patchRequest = new HttpPatch(apiUrl);
        patchRequest.setHeader("Cache-Control", "no-cache");
        patchRequest.setHeader("Content-Type", "application/json");
        patchRequest.setHeader("Authorization", "Basic YWRtaW46YWRtaW4=");

        // Construct JSON data dynamically
        String patchData = "{\n" +
                "    \"schemas\": [\n" +
                "        \"urn:ietf:params:scim:api:messages:2.0:PatchOp\"\n" +
                "    ],\n" +
                "    \"Operations\": [\n" +
                "        {\n" +
                "            \"op\": \"replace\",\n" +
                "            \"value\": {\n" +
                "                \"emails\": [\n" +
                "                    \"" + emails + "\"\n" +
                "                ],\n" +
                "                \"urn:ietf:params:scim:schemas:extension:enterprise:2.0:User\": {\n" +
                "                    \"organization\": \"" + organization + "\"\n" +
                "                }\n" +
                "            }\n" +
                "        }\n" +
                "    ]\n" +
                "}";

        try {
            // Set the request body
            patchRequest.setEntity(new StringEntity(patchData));

            // Create SSLContext to trust all certificates
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial((chain, authType) -> true)
                    .build();

            // Create CloseableHttpClient with custom SSLContext and HostnameVerifier
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(sslContext)
                    .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                    .build();

            // Execute the request
            HttpResponse response = httpClient.execute(patchRequest);

            // Convert the response entity to a string and return it
            return EntityUtils.toString(response.getEntity());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public UserDtoSsoResponseUnique getUserByUserName(String userName)  {
        String authorization = Base64.getEncoder().encodeToString(PropsUtil.get("edoc.sso.auth").getBytes());

        String apiUrl = PropsUtil.get("sso_domain") + "/wso2/scim/Users?filter=userName+Eq+%22"+userName+"%22" ;

        HttpGet getRequest = new HttpGet(apiUrl);
        getRequest.setHeader("Authorization", "Basic "+authorization);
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
            String responseString = EntityUtils.toString(entity);

            // Parse the JSON response to UserDtoSsoResponse
            return objectMapper.readValue(responseString, UserDtoSsoResponseUnique.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
