package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String fullname;
    private String mobile;
    private String code;
    private Boolean gender;
    private String address;
    private boolean status;
}
