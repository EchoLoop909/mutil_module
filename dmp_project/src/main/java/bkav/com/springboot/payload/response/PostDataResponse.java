package bkav.com.springboot.payload.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PostDataResponse extends Response{
    private int statusCode;
    private String statusName;
    private int size;
}
