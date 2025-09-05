package bkav.com.springboot.models.Dto;

import lombok.Data;

import javax.validation.constraints.Pattern;

@Data
public class UserInsertDto {
    private String username;
    private String email;
    private String password;
    private String address;
    private String fullname;
    private String code;
    private Boolean gender;

    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits")
    private String mobile;
}
