package bkav.com.springboot.payload.request;

import lombok.Data;

import java.util.Map;

@Data
public class CatalogRequest {
    private String catalogName;
    private String type;
    private Map<String, String> properties;
}
