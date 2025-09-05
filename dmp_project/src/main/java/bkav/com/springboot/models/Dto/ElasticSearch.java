package bkav.com.springboot.models.Dto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ElasticSearch {
    private String hostname;
    private String scheme;
    private String bdxHostname;
    private String username;
    private String password;
    private int httpPort;
}
