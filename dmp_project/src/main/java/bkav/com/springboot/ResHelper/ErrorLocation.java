package bkav.com.springboot.ResHelper;

import lombok.Data;

@Data
public class ErrorLocation {
    private int lineNumber;
    private int columnNumber;
}
