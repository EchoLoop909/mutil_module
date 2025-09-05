package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Enum.DataSourceEngine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exported_database_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportedDatabaseInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "data_backup_id")
    private Long dataBackupId;

    @Column(name = "database_type")
    private int databaseType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "data_source_id", referencedColumnName = "Id", insertable = false, updatable = false)
    private DataSourceInte dataSource;

    @Column(name = "data_source_id")
    private Long dataSourceId;

    @Column(name = "database_type_name")
    private DataSourceEngine databaseTypeName;

    @Column(name = "connection_string", nullable = false)
    private String connectionString;

    @Column(name = "date_backup")
    private LocalDateTime dateBackup;

    @Column(name = "file_path", length = 1024)
    private String filePath;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "size", length = 50)
    private String size;
}
