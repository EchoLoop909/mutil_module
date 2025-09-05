package bkav.com.springboot.ResHelper;

import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.payload.response.MessageResponse;

public class CustomResponseException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final ResponseMess responseMessage;

    public CustomResponseException(ResponseMess responseMessage) {
        super(responseMessage != null ? responseMessage.getMessage() : null);
        this.responseMessage = responseMessage;
    }

    public CustomResponseException(String message, ResponseMess responseMessage, Throwable cause) {
        super(message, cause);
        this.responseMessage = responseMessage;
    }

    public ResponseMess getResponseMessage() {
        return responseMessage;
    }

    @Override
    public String getMessage() {
        // đảm bảo luôn có message để log
        if (super.getMessage() != null) return super.getMessage();
        return responseMessage != null ? responseMessage.getMessage() : null;
    }
}
