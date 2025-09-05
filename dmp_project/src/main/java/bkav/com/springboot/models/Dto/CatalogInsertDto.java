package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Enum.TypeCatalog;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CatalogInsertDto {

    private String name;
    private String username;
    private String password;
    private String host;
    private String port;
    private String description;
    private TypeCatalog typeCatalog;

}
