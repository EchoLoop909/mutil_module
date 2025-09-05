package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
public class DeptInsertDto {

    private String departmentPath;

    @JsonIgnore
    private Long id;

    @JsonIgnore
    private String code;

    @JsonIgnore
    private String domain;

    @JsonIgnore
    private String name;

    @JsonIgnore
    private Long unit_Level;

    @JsonIgnore
    private Long parent_Id;

    @JsonIgnore
    private String departmenTextId;

    @JsonIgnore
    private String shortName;

    @JsonIgnore
    private Boolean status;

    @JsonIgnore
    private Date create_Time = new Date();

    @JsonIgnore
    private Date modify_Time = new Date();

    @JsonIgnore
    private String createBy;

    @JsonIgnore
    private String updateBy;

    @JsonIgnore
    private String level;

    @JsonIgnore
    private String dicstrinstCode;

    @JsonIgnore
    private String objectGuid;

    @JsonIgnore
    private String userManager;

    @JsonIgnore
    private String provinceCode;

    @JsonIgnore
    private Boolean isDelete;

    @JsonIgnore
    private String deptFullName;

}
