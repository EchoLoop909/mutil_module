package bkav.com.springboot.ResHelper;

import lombok.Data;

import java.util.List;

@Data
public class FailureInfo {
    private String type;
    private String message;
    private List<String> stack;
    private ErrorLocation errorLocation;
}
