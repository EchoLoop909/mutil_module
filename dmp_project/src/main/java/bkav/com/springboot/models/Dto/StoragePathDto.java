package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Date;
@Data
public class StoragePathDto {
    private String id;
    private String pathSuffix;
    private String path;
    private Boolean isRoot;
    private Double length;
    private Integer permission;
    private Integer replication;
    private Byte type;
    private Integer blockSize;
    private Integer accessTime;
    private Integer owner;
    private Integer ownerType;
    private Boolean isRecyleBin;
    private Date dateCreated;
    private Date dateModified;
}
