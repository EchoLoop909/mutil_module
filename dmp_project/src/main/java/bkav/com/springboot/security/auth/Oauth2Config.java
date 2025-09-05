package bkav.com.springboot.security.auth;

import bkav.com.springboot.helper.PropsUtil;
import org.apache.oltu.oauth2.client.request.OAuthClientRequest;
import org.apache.oltu.oauth2.common.exception.OAuthSystemException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Component
public class Oauth2Config {



    @Value("${authzEndpoint}")
    private String authzEndpoint ;

    @Value("${consumerKey}")
    private String consumerKey ;

    @Value("${authzGrantType}")
    private String authzGrantType ;

    @Value("${scope}")
    private String scope ;

    @Value("${callBackUrlLogin}")
    private String callBackUrl ;

    public  OAuthClientRequest buildOauthRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            session = request.getSession(true);
        }
        logger.info("authzEndpoint test code -------- "+authzEndpoint);

        session.setAttribute(OAuth2Constants.OAUTH2_GRANT_TYPE, authzGrantType);
        session.setAttribute(OAuth2Constants.CONSUMER_KEY, consumerKey);
        session.setAttribute(OAuth2Constants.SCOPE, scope);
        session.setAttribute(OAuth2Constants.CALL_BACK_URL, callBackUrl);
        session.setAttribute(OAuth2Constants.OAUTH2_AUTHZ_ENDPOINT, authzEndpoint);

        OAuthClientRequest.AuthenticationRequestBuilder oAuthAuthenticationRequestBuilder =
                new OAuthClientRequest.AuthenticationRequestBuilder(authzEndpoint);

        logger.info(String.valueOf(oAuthAuthenticationRequestBuilder));
        oAuthAuthenticationRequestBuilder
                .setClientId(consumerKey)
                .setRedirectURI(callBackUrl)
                .setScope(scope)
                .setResponseType(authzGrantType);


        // Build the new response mode with form post.
        OAuthClientRequest authzRequest = null;

        try {
            authzRequest = oAuthAuthenticationRequestBuilder.buildQueryMessage();

        } catch (OAuthSystemException e) {
            throw new RuntimeException(e);
        }
        return authzRequest;

    }
    private    final Logger logger = (Logger) LoggerFactory.getLogger(Oauth2Config.class);
}