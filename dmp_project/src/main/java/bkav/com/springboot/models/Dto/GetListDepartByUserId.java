package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class GetListDepartByUserId {
    private Long positionid;
    private Long jobtitleid;
    private String departmentname;
    private Long departmentid;
    private String positionname;
    private String jobtitlename;

    private Long user_id;
    private Boolean status;

}
