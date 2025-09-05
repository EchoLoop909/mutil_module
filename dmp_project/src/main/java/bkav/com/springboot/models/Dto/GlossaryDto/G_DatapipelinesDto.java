package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

import java.util.Date;

@Data
public class G_DatapipelinesDto {

    private Long id;
    private String name;
    private String decscreption;
    private Date dateCreated;
    private Date dateModified;
}
