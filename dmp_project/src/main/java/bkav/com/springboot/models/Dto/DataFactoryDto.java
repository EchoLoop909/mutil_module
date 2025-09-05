package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Builder
@Data
public class DataFactoryDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String name;

    private String description;

    private String idAlias;

    private FactoryStatus factoryStatus;

    private FactoryType factoryType;

    private String queued;

    private String read;

    private String write;

    private Date createTime;

    private Date modifyTime;

    private String createBy;

    private String updateBy;

    private String glossaryManageId; // Ánh xạ ID của GlossaryManage
}