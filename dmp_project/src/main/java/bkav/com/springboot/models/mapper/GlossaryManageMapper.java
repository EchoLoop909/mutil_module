package bkav.com.springboot.models.mapper;


import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GlossaryManageMapper {

    // Entity -> DTO
    GlossaryManageDto toDto(GlossaryManage entity);

    AppsDto toDto(Apps entity);
    DashboardsDto toDto(Dashbroards entity);
    DataFactoryDto toDto(DataFactory dataFactory);
    DatawarehouseDto toDto(Datawarehouse entity);
    DataSourceGetDto toDto(DataSourceInte entity);
    TagDto toDto(Tag entity);
    TenantDto toDto(Tenant entity);

    // DTO -> Entity
    TagManage toEntity(TagManageDto dto);

    Apps toEntity(AppsDto dto);
    Dashbroards toEntity(DashboardsDto dto);
    DataFactory dtoEntity(DataFactoryDto dto);
    Datawarehouse toEntity(DatawarehouseDto dto);
    DataSourceInte toEntity(DataSourceGetDto dto);
    Tag toEntity(TagDto dto);
    Tenant toEntity(TenantDto dto);

    // List mappers
    List<AppsDto> toAppsDtoList(List<Apps> entities);
    List<DashboardsDto> toDashbroardsDtoList(List<Dashbroards> entities);
    List<DataFactoryDto> toDataFactoryDtoList(List<DataFactory> entities);
    List<DatawarehouseDto> toDatawarehouseDtoList(List<Datawarehouse> entities);
    List<DataSourceGetDto> toDataSourceDtoList(List<DataSourceInte> entities);

    List<Apps> toAppsEntityList(List<AppsDto> dtoList);
    List<Dashbroards> toDashbroardsEntityList(List<DashboardsDto> dtoList);
    List<DataFactory> toDataFactoryEntityList(List<DataFactoryDto> dtoList);
    List<Datawarehouse> toDatawarehouseEntityList(List<DatawarehouseDto> dtoList);
    List<DataSourceInte> toDataSourceEntityList(List<DataSourceGetDto> dtoList);
}