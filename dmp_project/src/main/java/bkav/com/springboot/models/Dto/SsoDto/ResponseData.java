package bkav.com.springboot.models.Dto.SsoDto;

import lombok.Data;

@Data
public class ResponseData {
    private String message;
    private boolean is_user;
    private boolean is_admin ;
}
