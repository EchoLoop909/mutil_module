package bkav.com.springboot.models.mapper;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface MetricManageMapper {

    @Mapping(target = "apps", source = "apps", qualifiedByName = "mapApps")
    @Mapping(target = "dashboards", source = "dashbroards", qualifiedByName = "mapDashboards")
    @Mapping(target = "dataFactories", source = "dataFactories", qualifiedByName = "mapDataFactories")
    @Mapping(target = "datawarehouses", source = "datawarehouses", qualifiedByName = "mapDatawarehouses")
    @Mapping(target = "dataSourceIntes", source = "dataSourceIntes", qualifiedByName = "mapDataSourceIntes")
    MetricManageDTO toDto(MetricManage entity);

    List<MetricManageDTO> toDtoList(List<MetricManage> entities);

    // --- Apps
    @Named("mapApps")
    default List<AppsDto> mapApps(List<Apps> apps) {
        return apps == null ? null : apps.stream().map(app -> {
            AppsDto dto = new AppsDto();
            dto.setId(app.getId());
            dto.setName(app.getName());
            dto.setDecscreption(app.getDecscreption());
            dto.setDateCreated(app.getDateCreated());
            dto.setDateModified(app.getDateModified());
            return dto;
        }).collect(Collectors.toList());
    }

    // --- Dashboards
    @Named("mapDashboards")
    default List<DashboardsDto> mapDashboards(List<Dashbroards> dashboards) {
        return dashboards == null ? null : dashboards.stream().map(dashboard -> {
            DashboardsDto dto = new DashboardsDto();
            dto.setId(dashboard.getId());
            dto.setName(dashboard.getName());
            dto.setStatus(dashboard.getStatus());
            dto.setTags(dashboard.getTags());
            dto.setDashboardPageId(dashboard.getDashboardPageId());
            dto.setDateCreate(dashboard.getDateCreate());
            dto.setDateMotified(dashboard.getDateMotified());
            dto.setDepartmentId(dashboard.getDepartmentId());
            dto.setDescription(dashboard.getDescription());
            dto.setHasfrientUrl(dashboard.getHasfrientUrl());
            dto.setInfographic(dashboard.getInfographic());
            return dto;
        }).collect(Collectors.toList());
    }

    // --- DataFactories (cái bạn đang thiếu)
    @Named("mapDataFactories")
    default List<G_DataFactoryDto> mapDataFactories(List<DataFactory> factories) {
        return factories == null ? null : factories.stream().map(factory -> {
            G_DataFactoryDto dto = new G_DataFactoryDto();
            dto.setId(factory.getId());
            dto.setName(factory.getName());
            dto.setDescription(factory.getDescription());
            dto.setIdAlias(factory.getIdAlias());
            dto.setFactoryStatus(factory.getFactoryStatus());
            dto.setFactoryType(factory.getFactoryType());
            dto.setQueued(factory.getQueued());
            dto.setRead(factory.getRead());
            dto.setWrite(factory.getWrite());
            dto.setCreateTime(factory.getCreateTime());
            dto.setModifyTime(factory.getModifyTime());
            dto.setCreateBy(factory.getCreateBy());
            dto.setUpdateBy(factory.getUpdateBy());
            return dto;
        }).collect(Collectors.toList());
    }

    // --- Datawarehouses
    @Named("mapDatawarehouses")
    default List<DatawarehouseDto> mapDatawarehouses(List<Datawarehouse> datawarehouses) {
        return datawarehouses == null ? null : datawarehouses.stream().map(dw -> {
            DatawarehouseDto dto = new DatawarehouseDto();
            dto.setId(dw.getId());
            dto.setName(dw.getName());
            dto.setDecscreption(dw.getDecscreption());
            dto.setDateCreated(dw.getDateCreated());
            dto.setDateModified(dw.getDateModified());
            return dto;
        }).collect(Collectors.toList());
    }

    // --- DataSourceIntes
    @Named("mapDataSourceIntes")
    default List<DataSourceGetDto> mapDataSourceIntes(List<DataSourceInte> intes) {
        return intes == null ? null : intes.stream().map(inte -> {
            DataSourceGetDto dto = new DataSourceGetDto();
            dto.setId(inte.getId());
            dto.setUrl(inte.getUrl());
            dto.setName(inte.getName());
            return dto;
        }).collect(Collectors.toList());
    }
}
