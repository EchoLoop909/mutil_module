package bkav.com.springboot.ResHelper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrinoColumn {
    private String name;
    private String type;
}