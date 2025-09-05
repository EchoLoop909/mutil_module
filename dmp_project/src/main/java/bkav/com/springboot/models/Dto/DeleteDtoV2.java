package bkav.com.springboot.models.Dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DeleteDtoV2 {

    @NotBlank
    @NotNull
    private String id;
}
