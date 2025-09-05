package bkav.com.springboot.ResHelper;

import lombok.Data;

@Data
public class TrinoError {
    private String message;
    private int errorCode;
    private String errorName;
    private String errorType;
    private ErrorLocation errorLocation;
    private FailureInfo failureInfo;
}
