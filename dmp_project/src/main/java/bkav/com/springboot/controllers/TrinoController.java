package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.TrinoDto.*;
import bkav.com.springboot.payload.request.CatalogRequest;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.TrinoService;
import bkav.com.springboot.services.impl.TrinoQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(PathResources.Trino)

@CrossOrigin(maxAge = 3600)
public class TrinoController {

    @Autowired
    private TrinoService trinoService;

//    @Autowired
//    private TrinoQueryService trinoQueryService;

    @PostMapping(PathResources.CreateCatalog)
    public ResponseEntity<?> createCatalog(@RequestBody CatalogRequest request ) {
        return ResponseEntity.ok(trinoService.createCatalog(request));
    }


    @PostMapping(PathResources.ExecuteQuery)
    public ResponseEntity<?> execCuteQuery(@RequestBody ExecuteQueryDto dto) {
        try {
            return ResponseHelper.buildResponse(trinoService.execQuery(dto).getBody() , HttpStatus.OK);
        }
        catch (Exception e) {
            return ResponseHelper.buildResponse("Có lỗi "+e.getMessage(),HttpStatus.OK );
        }
    }

    @GetMapping("/{catalog}")
    public ResponseEntity<?> listByCatalog(@PathVariable String catalog) throws Exception {
       try {
           return ResponseHelper.buildResponse((Map.of("catalog", catalog, "schemas", trinoService.listSchemasByCatalog(catalog))),HttpStatus.OK);
       }catch (Exception e) {
           return ResponseHelper.buildResponse("Có lỗi "+e.getMessage(),HttpStatus.OK );
       }
    }

    @GetMapping("/{catalog}/{schema}/tables")
    public ResponseEntity<?> tables(@PathVariable String catalog,
                                      @PathVariable String schema) throws Exception {
      try {
          List<TableDto> tables = trinoService.listTables(catalog, schema);
          Map<String, Object> res = new HashMap<>();
          res.put("catalog", catalog);
          res.put("schema", schema);
          res.put("tables", tables);
          return ResponseHelper.buildResponse(res,HttpStatus.OK);
      }catch (Exception e) {
          return ResponseHelper.buildResponse("Có lỗi "+e.getMessage(),HttpStatus.OK );
      }
    }

    // GET /api/databases/{catalog}/{schema}/{table}/fields
    @GetMapping("/{catalog}/{schema}/{table}/fields")
    public ResponseEntity<?> fields(@PathVariable String catalog,
                                      @PathVariable String schema,
                                      @PathVariable String table) throws Exception {
        try {
        List<FieldDto> fields = trinoService.listFields(catalog, schema, table);
        Map<String, Object> res = new HashMap<>();
        res.put("catalog", catalog);
        res.put("schema", schema);
        res.put("table", table);
        res.put("fields", fields);
        return ResponseHelper.buildResponse(res,HttpStatus.OK);
        }catch (Exception e) {
            return ResponseHelper.buildResponse("Có lỗi "+e.getMessage(),HttpStatus.OK );
        }
    }


//    @PostMapping("/query")
//    public ResponseEntity<QueryResult> run(@RequestBody ExecuteQueryDataMartDto req) {
//        if (req.getSql() == null || req.getSql().trim().isEmpty()) {
//            return ResponseEntity.badRequest().build();
//        }
////        QueryResult res = trinoQueryService.execute(req);
//        return ResponseEntity.ok(res);
//    }


}
