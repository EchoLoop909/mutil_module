package bkav.com.springboot.services.impl;


import bkav.com.springboot.payload.request.GetDataRequest;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;

public class SortBuilderService {
    public void build(SearchSourceBuilder sourceBuilder, GetDataRequest request) {
        if (request.getSort() == null) {
            return;
        }

        String[] cons = request.getSort().split("~");
        for (String condition : cons) {
            String[] sortCons = condition.split(":");
            String sortField = sortCons[0];

            SortOrder sortOrder = SortOrder.DESC;
            if (sortCons.length > 1 && sortCons[1].equalsIgnoreCase("asc")) {
                sortOrder = SortOrder.ASC;
            }
            sourceBuilder.sort(new FieldSortBuilder(sortField).order(sortOrder));
        }
    }

}
