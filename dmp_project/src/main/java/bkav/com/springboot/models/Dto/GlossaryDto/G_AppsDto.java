package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class G_AppsDto {


    private Long id;
    private String name;
    private String decscreption;
    private Date dateCreated;
    private Date dateModified;
    private String referenceId;

}
