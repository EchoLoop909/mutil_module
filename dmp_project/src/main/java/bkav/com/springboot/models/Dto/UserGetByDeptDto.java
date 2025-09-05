package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.Departments;
import bkav.com.springboot.models.Entities.RoleGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
public class UserGetByDeptDto {

    private Long id;

    private String jobTitlesName;

    private String positionName;

    private String createdBy;

    private String updatedBy;

    private Date createTime ;

    private Date updateTime;

    private String username;

    private String email;

    @JsonIgnore
    private String password;

    @JsonIgnore
    private int rememberPassword;

    @JsonIgnore
    private Set<RoleGroup> roles = new HashSet<RoleGroup>();

    @JsonIgnore
    private Set<Departments> departments = new HashSet<Departments>();


    private boolean status;

    private boolean delete;

    private String mobile;

    private Boolean gender;

    private String code;

    private String fullname;

    private String address;

    private Long jobtitleId;

    private Long posittionId;
}
