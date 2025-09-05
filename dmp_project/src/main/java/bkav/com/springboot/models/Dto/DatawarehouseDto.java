package bkav.com.springboot.models.Dto;

import lombok.Data;
import java.util.Date;

@Data
public class DatawarehouseDto {
    private Long id;
    private String name;
    private String decscreption;
    private Date dateCreated;
    private Date dateModified;
    private Long tagManageId;
}
