package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class FileStatusResponse {
    private FileStatus FileStatus;

    @Data
    public static class FileStatus {
        private String pathSuffix;
        private String type; // "FILE" hoặc "FOLDER"
    }
}