package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class CreateFileOrFolderDto {
    private String parentId; // UUID của thư mục cha
    private String name; // Tên thư mục hoặc file mới
    private String type; // "FILE" hoặc "FOLDER"
    private String permission = "755"; // Mặc định quyền 755
    private String content; // Nội dung file (nếu là file)
}