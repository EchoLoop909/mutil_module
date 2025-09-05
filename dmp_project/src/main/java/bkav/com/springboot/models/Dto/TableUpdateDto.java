package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Enum.CharacterSet;
import bkav.com.springboot.models.Enum.Collation;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class TableUpdateDto {

    private UUID id;
    private String name;
    private String engine;

}
