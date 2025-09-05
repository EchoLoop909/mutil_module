package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.WorkspaceManage;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class WorkspaceDto {
    private Long id;
    private String name;
    private String description;
    private Date createDate;
    private Date updateDate;
    private WorkspaceManageDto workspaceManageList;
}
