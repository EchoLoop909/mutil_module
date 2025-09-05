package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DashboardDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DatawarehousesDto;
import bkav.com.springboot.models.Entities.DataFactory;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Set;

@Builder
@Data
public class TagManageDto {
    private Long id;
//    private String tagId;
//    private List<AppsDto> apps;
//    private List<DashboardsDto> dashboards;
//    private List<DataFactoryDto> dataFactories;
//    private List<DatawarehouseDto> datawarehouses;
//    private List<DataSourceGetDto> dataSourceIntes;

    private Set<G_AppsDto> apps;
    private Set<G_DashboardDto> dashbroards;
    private Set<G_DataFactoryDto> dataFactoryDtos;
    private Set<G_DatawarehousesDto> datawarehouses;
    private Set <DataSourceInteGetlistDto> dataSourceIntes;

}
