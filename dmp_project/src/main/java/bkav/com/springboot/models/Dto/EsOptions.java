package bkav.com.springboot.models.Dto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EsOptions {
    private int defaultFrom;
    private int defaultSize;
    private int timeout;
    private String ignoreScroll;
}
