package bkav.com.springboot.models.Dto.DynamicDto;

import lombok.Data;

import java.util.List;
@Data
public class ChartDataDto {
    private List<String> labels;
    private List<DataSet> dataSets;
}
