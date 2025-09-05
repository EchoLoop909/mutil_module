package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.Domain;
import bkav.com.springboot.models.Entities.Glossary;
import lombok.Data;

import java.util.Date;
@Data
public class DomeinResponseDTO {
    private Long id;
    private String name;
    private Date createdDate;
    private Date modifiedDate;
    private String description;
    private Domain parent;
    private DomainManageDto domainManage;

}
