package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataTableDto {

    private String id;
    private String name;
    private String schemaId;
    private String description;
//    private Date createdAt;
//    private String createdBy;
//    private Date updatedAt;
//    private String updatedBy;

}
