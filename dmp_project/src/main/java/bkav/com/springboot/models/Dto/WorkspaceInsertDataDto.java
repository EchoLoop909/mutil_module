package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Set;

@Data
public class WorkspaceInsertDataDto {
    private Long workspaceId;//id cua workspace manage
    private Set<String> sourceId; //id cua nguon du lieu
    private String type;
}
