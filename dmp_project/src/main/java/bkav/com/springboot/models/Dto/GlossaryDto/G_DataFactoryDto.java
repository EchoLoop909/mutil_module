package bkav.com.springboot.models.Dto.GlossaryDto;

import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import java.util.Date;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class G_DataFactoryDto {

    private String id = UUID.randomUUID().toString().toString();

    private String name;


    private String description;


    private String idAlias;


    @Enumerated(EnumType.STRING)
    private FactoryStatus factoryStatus;


    @Enumerated(EnumType.STRING)
    private FactoryType factoryType;


    private String queued;


    private String read;


    private String write;


    private Date createTime;


    private Date modifyTime;


    private String createBy;


    private String updateBy;

    private String referenceId;
}
