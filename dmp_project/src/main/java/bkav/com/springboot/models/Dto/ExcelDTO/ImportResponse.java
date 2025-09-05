package bkav.com.springboot.models.Dto.ExcelDTO;

import lombok.Data;

@Data
public class ImportResponse {
    Success success;
    Fail fail;
}
