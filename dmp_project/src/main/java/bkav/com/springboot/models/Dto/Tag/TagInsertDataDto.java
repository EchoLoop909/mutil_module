package bkav.com.springboot.models.Dto.Tag;

import lombok.Data;

import java.util.Set;

@Data
public class TagInsertDataDto {
    private Long tagId;//id cua workspace manage
    private Set<String> sourceId; //id cua nguon du lieu
    private String type;
}
