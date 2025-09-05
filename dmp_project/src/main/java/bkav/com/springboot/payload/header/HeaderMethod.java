package bkav.com.springboot.payload.header;

import java.util.HashMap;
import java.util.Map;

public class HeaderMethod {
    public static void addHeaders(Map<String, String> headers) {
        headers.put(HeaderUtil.ACCESS_CONTROL_ALLOW_HEADERS, "hiasss");
        headers.put(HeaderUtil.ACCESS_CONTROL_ALLOW_METHODS, "PUT, POST");
    }
}
