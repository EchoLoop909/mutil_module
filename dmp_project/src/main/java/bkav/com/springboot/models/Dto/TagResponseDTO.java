package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.TagManage;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TagResponseDTO {
    private Long id;
    private String name;
    private Date dateCreated;
    private Date dateModified;
    private Boolean isActive;
//    private List<ExplorerDto> explorers;
    private TagManageDto tagManage;
}