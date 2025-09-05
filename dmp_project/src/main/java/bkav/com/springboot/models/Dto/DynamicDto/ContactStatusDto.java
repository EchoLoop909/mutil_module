package bkav.com.springboot.models.Dto.DynamicDto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContactStatusDto {
    private Long regisSum ;
    private Long rejectSum;
    private Long activeSum ;

}
