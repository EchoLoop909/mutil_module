package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
public class PermissionRoleGetLIstDto {

    private Long id;

    private String nameRole;

    private String modulePermission;

    private String namePermission;

    private Date createTime = new Date();


    private Date updateTime = new Date();


    private String createBy;


    private String updateBy;

    @Value("true")
    private boolean status;

    private boolean delete;

    private boolean isRole;
}
