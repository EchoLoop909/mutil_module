package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.User;
import lombok.Data;

import java.util.List;

@Data
public class DeptUserInsertDto {

    private Long deptId;
    private List<Long> userIds;
    private Long jobtitleId;
    private Long posititonId;
}
