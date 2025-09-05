package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;
import bkav.com.springboot.models.Dto.GlossaryDto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
public class WorkspaceManageDto {
    private Long id;
    private Set<G_AppsDto> apps;
    private Set<G_DashboardDto> dashbroards;
    private Set<G_DataFactoryDto> dataFactoryDtos;
    private Set<G_DatawarehousesDto> datawarehouses;
    private Set <DataSourceInteGetlistDto> dataSourceIntes;
}
