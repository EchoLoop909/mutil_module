package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Set;

@Data
public class DomainRemoveDataDto {
    private Long domainId;//id cua  manage
    private Set<String> referenceId; //id cua nguon du lieu
}
