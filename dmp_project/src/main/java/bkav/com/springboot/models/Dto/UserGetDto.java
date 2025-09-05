package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.Departments;
import bkav.com.springboot.models.Entities.RoleGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class UserGetDto {

    private Long id;

    private Set<Departments> departments = new HashSet<Departments>();

    @JsonIgnore
    private Long positionId;

    @JsonIgnore
    private Long jobtitleId;

    private String createdBy;

    private String updatedBy;

    private Date createTime = new Date();

    private Date updateTime;

    private String username;

    private String email;

    @JsonIgnore
    private String password;

    @JsonIgnore
    private int rememberPassword;

    private Set<RoleGroup> roles = new HashSet<RoleGroup>();

    private boolean status;

    private boolean delete;

    private String mobile;

    private Boolean gender;

    private String code;

    private String fullname;

    private String address;

    private List<String> roleName;
    private List<String> deptName;
}
