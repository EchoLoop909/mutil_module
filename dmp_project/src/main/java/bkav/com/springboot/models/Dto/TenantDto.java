package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class TenantDto {
    private String db_name;
    private String db_type;
    private String name;
    private String tenantId;
    private String schemaName;
    private String status;

    private String address;
    private String email;
    private Long phone;
    private String groupAgency;
    private String identifier;
}
