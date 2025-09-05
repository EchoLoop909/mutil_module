package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Date;

@Data
public class ExplorerDto {
    private Long id;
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
    private Date dateCreated;
    private Date dateModified;
    private String summary;
    private Long tagId;
}
