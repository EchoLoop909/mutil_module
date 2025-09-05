package bkav.com.springboot.services.impl;


import bkav.com.springboot.payload.request.GetDataRequest;
import bkav.com.springboot.payload.util.Utilss;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.*;

@Slf4j
public class QueryBuilderService {

    public QueryBuilder build(GetDataRequest request) {
        BoolQueryBuilder builder = QueryBuilders.boolQuery();

        String q = request.getQ();

        if (Utilss.isEmpty(q)) {
            return QueryBuilders.matchAllQuery();
        }

        /*
         Filter: q=field:value~field:value,field:value,field:gte:date
         ~ : OR condition
         , : AND condition
         */
        String[] cons = q.split("~"); // OR condition
        for (String condition : cons) {
            QueryBuilder query = queryBuilder(condition);
            if (query != null) {
                builder.should(query);
            }
        }
        log.info("Build query -----> {}", builder);

        return builder;
    }

    private QueryBuilder queryBuilder(String condition) {
        String[] cons = condition.split(",");
        BoolQueryBuilder builder = QueryBuilders.boolQuery();

        if (cons.length > 1) {
            for (String con: cons) {
                String[] splot = con.split(":");
                buildQueryCondition(splot, builder);
            }
            return builder;
        } else {
            String[] splot = cons[0].split(":");
            buildQueryCondition(splot, builder);
            return builder;
        }
    }

    private void buildQueryCondition(String[] splot, BoolQueryBuilder builder) {
        // match condition
        if (splot.length == 1) {
            // For ES restHighLevelClient : "_all" -> "*"
            builder.must(QueryBuilders.multiMatchQuery(splot[0], "*"));
        } else if (splot.length == 2) {
            String subStr[] = splot[1].split("");
            if (subStr[0].equals("\"") && subStr[subStr.length - 1].equals("\"")) {
                String[] keyword = splot[1].split("\"");
                builder.must(QueryBuilders.matchPhraseQuery(splot[0], keyword[1]));
            } else {
                builder.must(QueryBuilders.matchQuery(splot[0], splot[1]).operator(Operator.OR));
            }
            //builder.must(QueryBuilders.matchQuery(splot[0], splot[1]));
        }

        // range condition, search in range of time
        if (splot.length == 3 && Utilss.isRangeCondition(splot[1])) {
            String field = splot[0];
            String operator = splot[1];
            String value = splot[2];

            RangeQueryBuilder rangeQuery = generateRange(field, operator, value);
            builder.must(rangeQuery);
        }
    }

    private RangeQueryBuilder generateRange(String field, String operator, String value) {
        RangeQueryBuilder rangeQuery = QueryBuilders.rangeQuery(field);
        switch (operator.toLowerCase()) {
            case "gt":
                rangeQuery.gt(value);
                break;
            case "gte":
                rangeQuery.gte(value);
                break;
            case "lt":
                rangeQuery.lt(value);
                break;
            case "lte":
                rangeQuery.lte(value);
                break;

            default:
                break;
        }

        return rangeQuery;
    }
}
