package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class UserUpdateDto {
    private Long id;
    private String username;
    private String email;
//    private String password;
    private String address;
    private String fullname;
    private String code;
    private Boolean gender;
    private String mobile;
}
