package bkav.com.springboot.models.ExcelDTO;

import lombok.Data;

@Data
public class ImportResponse {
    Success success;
    Fail fail;
}
