package bkav.com.springboot.models.Dto.SsoDto;

import lombok.Data;

@Data
public class UserDtoSso {

    private String id;
    private String userName;
    private MetaDtoSso meta;
}
