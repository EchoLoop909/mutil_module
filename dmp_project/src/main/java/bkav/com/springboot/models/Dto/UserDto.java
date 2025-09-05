package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.*;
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
public class UserDto {

    private Long id;


    private Long departmentid;


    private Long positionId;


    private Long jobtitleId;


    private String createdBy;


    private String updatedBy;


    private Date createTime = new Date();


    private Date updateTime;


    private String username;


    private String email;


    private String password;


    private int rememberPassword;


    private Set<RoleGroup> roles = new HashSet<RoleGroup>();





    private boolean status;


    private boolean delete;


    private String mobile;


    private Boolean gender;


    private String code;


    private String fullname;


    private String address;





}
