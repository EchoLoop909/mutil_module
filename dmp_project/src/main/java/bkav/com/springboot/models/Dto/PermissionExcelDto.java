package bkav.com.springboot.models.Dto;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.EntityListeners;

@Data
@Builder(toBuilder = true)
@EntityListeners(AuditingEntityListener.class)
public class PermissionExcelDto {
    private String nameRole;
    private String namePermission;
    private String modulePermission;
    private String description;
}
