package bkav.com.springboot.services;

import bkav.com.springboot.models.Entities.DynamicContact;

public interface DynamicService {
    DynamicContact findByDomain(String domain) ;

    Object getList( String name, int pageIdx, int pageSize);
}
