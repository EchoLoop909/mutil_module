package bkav.com.springboot.models.mapper;

import bkav.com.springboot.models.Dto.TenantDto;
import bkav.com.springboot.models.Entities.Tenant;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class TenantMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static TenantDto toDto(Tenant t) {
        if (t == null) return null;

        TenantDto dto = new TenantDto();

        dto.setTenantId(t.getTenantId());
        dto.setDb_name(t.getDbName());
        dto.setDb_type(String.valueOf(t.getDbType()));
        dto.setSchemaName(t.getSchemaName());
        dto.setStatus(String.valueOf(t.getStatus()));
        dto.setName(t.getName());

        dto.setAddress(t.getAddress());
        dto.setEmail(t.getEmail());
        dto.setPhone(t.getPhone());
        dto.setGroupAgency(t.getGroupAgency());
        dto.setIdentifier(t.getIdentifier());
        return dto;
    }
}
