package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Set;

@Data
public class WorkspaceRemoveDataDto {
    private Long workspaceId;//id cua workspace manage
    private Set<String> referenceId; //id cua nguon du lieu

}
