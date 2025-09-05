package bkav.com.springboot.models.Dto.TrinoDto;

import lombok.Data;

@Data
public class TrinoError {
    private String message;
    private String errorName;
    private String errorType;
}
