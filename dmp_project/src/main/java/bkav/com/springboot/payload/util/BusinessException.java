package bkav.com.springboot.payload.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 6133015129782642654L;

    private String code;
    private String message;
    private int httpStatus;

    public BusinessException(AppErrors error) {
        super(error.getMessage());
        this.message = error.getMessage();
        this.code = error.getCode();
        this.httpStatus = error.getHttpStatus();
    }
}
