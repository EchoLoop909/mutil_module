package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class CatalogDto {

    private String id;
    private String name;
    private String username;
    private String password;
    private String host;
    private String port;
    private String description;
    private String typeCatalog;

}
