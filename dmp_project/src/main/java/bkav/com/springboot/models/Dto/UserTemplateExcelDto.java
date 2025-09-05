package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Set;

@Data
@AllArgsConstructor
public class UserTemplateExcelDto {
    @NotBlank
    @Size(min = 3, max = 20)
    private String username;

    @JsonIgnore
    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    private String roles;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;

    private String mobile;

    private String gender;
    @JsonIgnore
    private String code;

    private String fullname;

    private String address;


    public UserTemplateExcelDto(String username,String fullname, String password,  String mobile, String address, String gender,String roles ) {
        this.username = username;
        this.roles = roles;
        this.password = password;
        this.mobile = mobile;
        this.gender = gender;
        this.fullname = fullname;
        this.address = address;
    }
}
