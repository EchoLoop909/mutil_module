package bkav.com.springboot.services.impl;

import bkav.com.springboot.models.Entities.DynamicContact;
import bkav.com.springboot.repository.DynamicRepository;
import bkav.com.springboot.services.DynamicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DynamicServiceImpl implements DynamicService {
    @Autowired
    DynamicRepository dynamicRepository ;

    @Override
    public DynamicContact findByDomain(String domain) {
        DynamicContact dynamicContact  = dynamicRepository.findByDomain(domain);

        return dynamicContact;
    }

    @Override
    public Object getList( String name, int pageIdx, int pageSize) {
        Pageable paging = PageRequest.of(pageIdx, pageSize);

        Page<DynamicContact> dynamicContacts = dynamicRepository.findAll(paging);

        List<DynamicContact> dynamicContactList = new ArrayList<>();

        dynamicContactList  = dynamicContacts.getContent();

        return dynamicContactList ;


    }
}
