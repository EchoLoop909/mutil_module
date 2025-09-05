package bkav.com.springboot.models.Dto.DynamicDto;

import lombok.*;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Builder
public class DataSet {
    private String label;
    private String backgroundColor;
    private String borderColor;
    private int borderWidth;
    private String hoverBackgroundColor;
    private String hoverBorderColor;
    private List<Integer> data;


}
