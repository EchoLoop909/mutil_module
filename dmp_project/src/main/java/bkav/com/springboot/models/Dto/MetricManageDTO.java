package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import lombok.Data;

import java.util.List;

@Data
public class MetricManageDTO {

    private Long id;
    private Long metricId;

    // Danh sách ID của các entity con
    private List<AppsDto> apps;
    private List<DashboardsDto> dashboards;
    private List<G_DataFactoryDto> dataFactories;
    private List<DatawarehouseDto> datawarehouses;
    private List<DataSourceGetDto> dataSourceIntes;

}
