package bkav.com.springboot.payload.util;

import bkav.com.springboot.services.AccountService;
import lombok.Data;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Data
public class WebClientConfig {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);

    private List<String> result;

    public WebClientConfig() {
    }


    public WebClientConfig(String url) {
        String json = WebClient.create()
                .get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block()
                .bodyToMono(String.class)
                .block();
        JSONObject jsonObject = new JSONObject("{}");
        List<String> keys = null;
        try {
            jsonObject = new JSONObject(json);
            jsonObject = jsonObject.getJSONObject("indices");
            Iterator<String> key = jsonObject.keys();
            keys = new ArrayList<>();
            while (key.hasNext()) {
                String x = key.next();
                logger.info(x);
                keys.add(x);

            }


        } catch (Exception e) {
            logger.error(e.getMessage());
        }
        this.result = keys;

    }


    public JSONObject GetColumn(String url,String index) {
        String json = WebClient.create()
                .get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block()
                .bodyToMono(String.class)
                .block();
        JSONObject jsonObject = new JSONObject("{}");
        List<String> columns = null;
        try {
            jsonObject = new JSONObject(json);
            JSONObject idex = jsonObject.getJSONObject(index);
            JSONObject mappings = idex.getJSONObject("mappings");
            jsonObject = mappings.getJSONObject("properties");
//            Iterator<String> column = jsonObject.keys();
//            columns = new ArrayList<>();
//            while (column.hasNext()) {
//                String x = column.next();
//                logger.info(x);
//                columns.add(x);
//
//            }
            return jsonObject;
        } catch (Exception e) {
            logger.error(e.getMessage());
        }

        return null;
    }
}
