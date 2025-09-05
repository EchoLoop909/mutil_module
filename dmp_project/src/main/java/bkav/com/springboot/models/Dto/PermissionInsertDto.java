package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
public class PermissionInsertDto {
    private String namePermission;
    private String modulePermission;
    private String description;
    private List<Long> roleId;

}
