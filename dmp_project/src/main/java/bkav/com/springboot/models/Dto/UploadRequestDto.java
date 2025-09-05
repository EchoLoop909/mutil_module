package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadRequestDto {
    private UUID id;
    private boolean overwriteExist;
}
