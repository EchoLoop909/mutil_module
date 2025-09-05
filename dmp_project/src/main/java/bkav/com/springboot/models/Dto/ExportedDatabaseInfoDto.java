package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportedDatabaseInfoDto {
    private Long dataBackupId;
    private int databaseType;
    private int dataSourceId;
    private String databaseTypeName;
    private String connectionString;
    private LocalDateTime dateBackup;
    private String filePath;
    private String fileName;
    private String size;
}
