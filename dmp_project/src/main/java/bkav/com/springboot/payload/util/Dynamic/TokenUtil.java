package bkav.com.springboot.payload.util.Dynamic;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class TokenUtil {
    private static final Logger logger = LoggerFactory.getLogger(TokenUtil.class);
    private static final String ALGORITHM = "HmacSHA1";

    public static String getRandomNumber(String organDomain, String organName) {
        try {
            String secretKey = UUID.randomUUID().toString();
            String baseString = organDomain + "/" + organName;

            SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            byte[] rawHmac = mac.doFinal(baseString.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(rawHmac);
        } catch (Exception e) {
            logger.error("Error when gen key for organization register" + e);
        }
        return "nodata";
    }
}
