package bkav.com.springboot.mapper;

import bkav.com.springboot.models.Dto.DomainDto;
import bkav.com.springboot.models.Dto.DomainManageDto;

import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DashboardDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DatawarehousesDto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.Domain;
import bkav.com.springboot.models.Entities.DomainManage;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.FK.Domain.*;


import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DomainMapper {

    private DomainMapper() {}

    /* ====================== PUBLIC API ====================== */

    public static DomainDto toDto(Domain domain) {
        if (domain == null) return null;

        return DomainDto.builder()
                .id(domain.getId())
                .name(domain.getName())
                .description(domain.getDescription())
                .createDate(domain.getCreatedDate())
                .updateDate(domain.getModifiedDate())
                .domainManageDto(toManageDto(domain.getDomainManage()))
                .build();
    }

    /* ====================== MANAGE ====================== */

    public static DomainManageDto toManageDto(DomainManage dm) {
        if (dm == null) return null;

        // ---------- Apps ----------
        Set<G_AppsDto> appSet = dm.getAppLinks() == null
                ? Collections.<G_AppsDto>emptySet()
                : dm.getAppLinks().stream()
                .map(DomainMapper::toAppDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Dashboards ----------
        Set<G_DashboardDto> dashboardSet = dm.getDashboardLinks() == null
                ? Collections.<G_DashboardDto>emptySet()
                : dm.getDashboardLinks().stream()
                .map(DomainMapper::toDashboardDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataFactories ----------
        Set<G_DataFactoryDto> dataFactorySet = dm.getDataFactoryLinks() == null
                ? Collections.<G_DataFactoryDto>emptySet()
                : dm.getDataFactoryLinks().stream()
                .map(DomainMapper::toDataFactoryDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Datawarehouses ----------
        Set<G_DatawarehousesDto> datawarehouseSet = dm.getDatawarehouseLinks() == null
                ? Collections.<G_DatawarehousesDto>emptySet()
                : dm.getDatawarehouseLinks().stream()
                .map(DomainMapper::toDatawarehouseDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataSourceInte ----------
        Set<DataSourceInteGetlistDto> dataSourceSet = dm.getDataSourceLinks() == null
                ? Collections.<DataSourceInteGetlistDto>emptySet()
                : dm.getDataSourceLinks().stream()
                .map(DomainMapper::toDataSourceInteDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return DomainManageDto.builder()
                .id(dm.getId())
                .apps(appSet)
                .dashbroards(dashboardSet)
                .dataFactoryDtos(dataFactorySet)
                .datawarehouses(datawarehouseSet)
                .dataSourceIntes(dataSourceSet)
                .build();
    }

    /* ====================== LINK → DTO ====================== */

    private static G_AppsDto toAppDtoFromLink(DomainManageApp link) {
        if (link == null) return null;
        Apps a = link.getApp();
        if (a == null) return null;

        G_AppsDto dto = new G_AppsDto();
        dto.setId(a.getId());
        dto.setName(a.getName());
        dto.setDecscreption(a.getDecscreption());
        dto.setDateCreated(a.getDateCreated());
        dto.setDateModified(a.getDateModified());
        dto.setReferenceId(link.getId());
        return dto;
    }

    private static G_DashboardDto toDashboardDtoFromLink(DomainManageDashboard link) {
        if (link == null) return null;
        Dashbroards d = link.getDashboard();
        if (d == null) return null;

        G_DashboardDto dto = new G_DashboardDto();
        dto.setId(d.getId());
        dto.setName(d.getName());
        dto.setDescription(d.getDescription());
        dto.setStatus(d.getStatus());
        dto.setTags(d.getTags());
        dto.setDashboardPageId(d.getDashboardPageId());
        dto.setDateCreate(d.getDateCreate());
        dto.setDateMotified(d.getDateMotified());
        dto.setDepartmentId(d.getDepartmentId());
        dto.setHasfrientUrl(d.getHasfrientUrl());
        dto.setInfographic(d.getInfographic());
        dto.setReferenceId(link.getId());
        return dto;
    }

    private static G_DataFactoryDto toDataFactoryDtoFromLink(DomainManageDataFactory link) {
        if (link == null) return null;
        DataFactory f = link.getDataFactory();
        if (f == null) return null;

        G_DataFactoryDto dto = new G_DataFactoryDto();
        dto.setId(f.getId());
        dto.setName(f.getName());
        dto.setDescription(f.getDescription());
        dto.setIdAlias(f.getIdAlias());
        dto.setFactoryStatus(f.getFactoryStatus());
        dto.setFactoryType(f.getFactoryType());
        dto.setQueued(f.getQueued());
        dto.setRead(f.getRead());
        dto.setWrite(f.getWrite());
        dto.setCreateTime(f.getCreateTime());
        dto.setModifyTime(f.getModifyTime());
        dto.setCreateBy(f.getCreateBy());
        dto.setUpdateBy(f.getUpdateBy());
        dto.setReferenceId(link.getId());
        return dto;
    }

    private static G_DatawarehousesDto toDatawarehouseDtoFromLink(DomainManageDatawarehouse link) {
        if (link == null) return null;
        Datawarehouse w = link.getDatawarehouse();
        if (w == null) return null;

        G_DatawarehousesDto dto = new G_DatawarehousesDto();
        dto.setId(w.getId());
        dto.setName(w.getName());
        dto.setDecscreption(w.getDecscreption());
        dto.setDateCreated(w.getDateCreated());
        dto.setDateModified(w.getDateModified());
        dto.setReferenceId(link.getId());
        return dto;
    }

    private static DataSourceInteGetlistDto toDataSourceInteDtoFromLink(DomainManageDataSourceInte link) {
        if (link == null) return null;
        DataSourceInte s = link.getDataSourceInte();
        if (s == null) return null;

        return DataSourceInteGetlistDto.builder()
                .id(s.getId())
                .name(s.getName())
                .referenceId(link.getId())
                .ds_type(s.getDataSource_type())
                .engine(s.getEngine() != null ? s.getEngine() : null)
                .url(s.getUrl())
                .build();
    }

    /* ====================== HELPERS ====================== */

    private static <T> Comparator<T> orderThenId(Function<T, Integer> sortFn,
                                                 Function<T, Long> idFn) {
        return Comparator
                .comparing((T t) -> {
                    Integer s = sortFn.apply(t);
                    return s == null ? Integer.valueOf(0) : s;
                })
                .thenComparing(t -> idFn.apply(t), Comparator.nullsLast(Long::compareTo));
    }
}
