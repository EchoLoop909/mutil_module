package bkav.com.springboot.models.Dto;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Builder
@Data
public class TagDto {
    private Long id;
    private String name;
    private Date dateCreated;
    private Date dateModified;
    private Boolean isActive;

    private TagManageDto tagManageDto;
    // Nếu muốn trả cả explorers thì có thể thêm list này
//    private List<ExplorerDTO> explorers;
}
