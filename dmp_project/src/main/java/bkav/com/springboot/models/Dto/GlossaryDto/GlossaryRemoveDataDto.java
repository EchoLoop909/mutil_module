package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

import java.util.Set;

@Data
public class GlossaryRemoveDataDto {
    private Long glossaryId;//id cua workspace manage
    private Set<String> referenceId; //id cua nguon du lieu
}
