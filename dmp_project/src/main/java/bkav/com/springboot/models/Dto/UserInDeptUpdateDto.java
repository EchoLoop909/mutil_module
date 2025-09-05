package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class UserInDeptUpdateDto {
    private Long deptId;
    private Long positionId;
    private Long jobtitleId;
    private Long userId;
}
