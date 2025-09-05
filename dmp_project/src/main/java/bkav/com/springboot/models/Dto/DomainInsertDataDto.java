package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Set;

@Data
public class DomainInsertDataDto {
    private Long domainId; //id cua domain
    private Set<String> sourceIds; //danh sach id cua source
    private String type;
}
