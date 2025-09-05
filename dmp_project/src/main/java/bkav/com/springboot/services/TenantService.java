package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.TenantIDRequestDto;
import bkav.com.springboot.models.Dto.TenantRequestDto;
import bkav.com.springboot.models.Entities.Tenant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface TenantService {

//    ResponseEntity<?> create(@RequestBody Tenant tenant);

    public Object getAll(String name, Boolean isActive, int pageIdx, int pageSize, String ip);

    ResponseEntity<Tenant> getById(String id);

    public ResponseEntity<?> update(TenantIDRequestDto dto, String ip);



    ResponseEntity<?> delete(String tenantId,  String ip);

    public boolean exists(String tenantId) ;

    public Tenant findByTenantId(String tenantId) ;

    public ResponseEntity<?> insert(TenantRequestDto dto, String ip);

}
