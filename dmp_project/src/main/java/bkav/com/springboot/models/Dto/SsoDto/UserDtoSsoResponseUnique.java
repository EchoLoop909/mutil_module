package bkav.com.springboot.models.Dto.SsoDto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserDtoSsoResponseUnique {

    @JsonProperty("totalResults")
    private int totalResults;

    @JsonProperty("schemas")
    private List<String> schemas;

    @JsonProperty("Resources")
    private List<UserDtoSso> resources;
}
