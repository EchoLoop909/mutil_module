package bkav.com.springboot.payload.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class FullGetDataResponse extends SimpleGetDataResponse {
    private long totalElements;
    private int totalPages;
}
