package bkav.com.springboot.common;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class HadoopUrlEncoder {
    // Encode path để dùng trong WebHDFS
    private static String encodePath(String path) {
        try {
            String encoded = URLEncoder.encode(path, StandardCharsets.UTF_8.toString());
            encoded = encoded.replace("+", "%20");   // space thành %20
            encoded = encoded.replace("%2F", "/");   // giữ nguyên dấu /
            return encoded;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("Encoding path failed", e);
        }
    }

    // Encode giá trị query param (ví dụ destination)
    private static String encodeQueryValue(String value) {
        try {
            String encoded = URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
            encoded = encoded.replace("+", "%20");   // space thành %20
            return encoded;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("Encoding query value failed", e);
        }
    }

    /**
     * Xây dựng URL rename WebHDFS
     */
    public static String buildRenameUrl(
            String basePath ,
            String sourcePath,
            String destinationPath,
            String userName
    ) {
        // encode path
        String encodedSource = encodePath(sourcePath);
        String baseUrl =basePath + encodedSource;

        // encode value của destination
        String encodedDest = encodeQueryValue(destinationPath);

        // build query string
        return String.format(
                "%s?op=RENAME&destination=%s&user.name=%s",
                baseUrl, encodedDest, userName
        );
    }
}
