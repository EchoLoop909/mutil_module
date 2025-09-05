package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.TrinoDto.ExecuteQueryDto;
import bkav.com.springboot.models.Dto.TrinoDto.FieldDto;
import bkav.com.springboot.models.Dto.TrinoDto.TableDto;
import bkav.com.springboot.payload.request.CatalogRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;


public interface TrinoService {
    public ResponseEntity<String> createCatalog(CatalogRequest request) ;

    public ResponseEntity<?> execQuery(ExecuteQueryDto query) ;

    public List<String> listSchemasByCatalog(String catalog) throws SQLException;

    public List<TableDto> listTables(String catalog, String schema) throws SQLException;

    public List<FieldDto> listFields(String catalog, String schema, String table) throws SQLException;
}
