package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.StoragePath;
import lombok.Data;

import java.util.List;

@Data
public class StoragePathTreeNodeDto {
    private String id;
    private String path;
    private String pathSuffix;
    private byte type; // 1: folder, 0: file
    private List<StoragePathTreeNodeDto> children;
    private StoragePath storagePath;

}
