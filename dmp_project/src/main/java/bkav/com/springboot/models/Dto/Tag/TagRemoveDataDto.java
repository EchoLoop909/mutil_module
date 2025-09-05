package bkav.com.springboot.models.Dto.Tag;

import lombok.Data;

import java.util.Set;

@Data
public class TagRemoveDataDto {
    private Long tagId;//id cua  manage
    private Set<String> referenceId; //id cua nguon du lieu
}
