package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class ExplorerCreateDTO {
    private Long parentId;
    private String pathSuffix;
    private Long length;
    private Long permission;
    private Long replication;
    private Long type;
    private String path;
    private Long blockSize;
    private Long accessTime;
    private Boolean isRoot;
    private Long owner;
    private Long ownerType;
    private Boolean isRecyleBin;
    private String summary;
    private Long tagId;
}
