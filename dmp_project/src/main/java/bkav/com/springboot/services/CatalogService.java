package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.CatalogInsertDto;
import org.springframework.http.ResponseEntity;


public interface CatalogService {

    ResponseEntity<?> getCatalogs(String name, String typeCatalog, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> createCatalog(CatalogInsertDto catalog, String ip);

}
