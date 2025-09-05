package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class TenantRequestDto {
    private String name;
    private String address;
    private String email;
    private Long phone;
    private String groupAgency;
    private String identifier;
}
