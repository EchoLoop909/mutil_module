package bkav.com.springboot.config;

import bkav.com.springboot.models.Dto.ElasticSearch;
import bkav.com.springboot.models.Dto.EsOptions;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("app")
@Getter
@Setter
public class ConfigProps {

    @NestedConfigurationProperty
    private ElasticSearch es = new ElasticSearch();

    @NestedConfigurationProperty
    private EsOptions esOptions = new EsOptions();

}
