package bkav.com.springboot.models.Dto.SsoDto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserDtoSsoResponse {

    private int totalResults;
    @JsonProperty("Resources")
    private List<UserDtoSso> resources;
}
