package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.DomainManageInsertDto;
import lombok.Data;

@Data
public class DomainInsertDto {
    private String name;
    private String description;
//    private DomainManageInsertDto domainManageInsertDto;
}
