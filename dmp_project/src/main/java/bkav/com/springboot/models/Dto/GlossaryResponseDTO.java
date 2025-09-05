package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryDto;
import bkav.com.springboot.models.Entities.Glossary;
import lombok.Data;

import java.util.Date;
@Data
public class GlossaryResponseDTO {
    private Long id;
    private String name;
    private Date dateCreated;
    private Date dateModified;
 private String description;

    private GlossaryDto parent;
    //    private List<ExplorerDto> explorers;
    private GlossaryManageDto glossaryManage;
}
