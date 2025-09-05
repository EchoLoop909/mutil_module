package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class AuthorizationCode {
    private String code ;
    private String session_state ;
}
