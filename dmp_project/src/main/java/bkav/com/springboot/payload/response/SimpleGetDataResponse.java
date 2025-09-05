package bkav.com.springboot.payload.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SimpleGetDataResponse extends Response {
    private List<Map<String, Object>> data;
    private int currentPage;
    private int size;
}
