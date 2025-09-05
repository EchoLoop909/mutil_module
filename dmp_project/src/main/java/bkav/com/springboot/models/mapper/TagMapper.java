package bkav.com.springboot.models.mapper;

import bkav.com.springboot.models.Dto.TagDto;
import bkav.com.springboot.models.Dto.TagManageDto;

import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DashboardDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DatawarehousesDto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.Tag;
import bkav.com.springboot.models.Entities.TagManage;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;

// các join-entity (đổi sang Tag)
import bkav.com.springboot.models.Entities.FK.Tag.TagManageApp;
import bkav.com.springboot.models.Entities.FK.Tag.TagManageDashboard;
import bkav.com.springboot.models.Entities.FK.Tag.TagManageDataFactory;
import bkav.com.springboot.models.Entities.FK.Tag.TagManageDatawarehouse;
import bkav.com.springboot.models.Entities.FK.Tag.TagManageDataSourceInte;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TagMapper {

    private TagMapper() {}

    /* ====================== PUBLIC API ====================== */

    public static TagDto toDto(Tag tag) {
        if (tag == null) return null;

        return TagDto.builder()
                .id(tag.getId())
                .name(tag.getName())
                .isActive(tag.getIsActive())
                .dateCreated(tag.getDateCreated())
                .dateModified(tag.getDateModified())
                // giữ đúng key: TagDto nên có field "tagManageList"
                .tagManageDto(toManageDto(tag.getTagManage()))
                .build();
    }

    /* ====================== MANAGE ====================== */

    public static TagManageDto toManageDto(TagManage tm) {
        if (tm == null) return null;

        // ---------- Apps ----------
        Set<G_AppsDto> appSet = tm.getAppLinks() == null
                ? Collections.<G_AppsDto>emptySet()
                : tm.getAppLinks().stream()
                .map(TagMapper::toAppDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Dashboards ----------
        Set<G_DashboardDto> dashboardSet = tm.getDashboardLinks() == null
                ? Collections.<G_DashboardDto>emptySet()
                : tm.getDashboardLinks().stream()
                .map(TagMapper::toDashboardDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataFactories ----------
        Set<G_DataFactoryDto> dataFactorySet = tm.getDataFactoryLinks() == null
                ? Collections.<G_DataFactoryDto>emptySet()
                : tm.getDataFactoryLinks().stream()
                .map(TagMapper::toDataFactoryDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Datawarehouses ----------
        Set<G_DatawarehousesDto> datawarehouseSet = tm.getDatawarehouseLinks() == null
                ? Collections.<G_DatawarehousesDto>emptySet()
                : tm.getDatawarehouseLinks().stream()
                .map(TagMapper::toDatawarehouseDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataSourceInte ----------
        Set<DataSourceInteGetlistDto> dataSourceSet = tm.getDataSourceLinks() == null
                ? Collections.<DataSourceInteGetlistDto>emptySet()
                : tm.getDataSourceLinks().stream()
                .map(TagMapper::toDataSourceInteDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return TagManageDto.builder()
                .id(tm.getId())
                .apps(appSet)
                .dashbroards(dashboardSet)
                .dataFactoryDtos(dataFactorySet)
                .datawarehouses(datawarehouseSet)
//                .dataSourceIntes(dataSourceSet)
                .build();
    }

    /* ====================== LINK → DTO ====================== */

    private static G_AppsDto toAppDtoFromLink(TagManageApp link) {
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

    private static G_DashboardDto toDashboardDtoFromLink(TagManageDashboard link) {
        if (link == null) return null;
        Dashbroards d = link.getDashbroards();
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

    private static G_DataFactoryDto toDataFactoryDtoFromLink(TagManageDataFactory link) {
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

    private static G_DatawarehousesDto toDatawarehouseDtoFromLink(TagManageDatawarehouse link) {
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

    private static DataSourceInteGetlistDto toDataSourceInteDtoFromLink(TagManageDataSourceInte link) {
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
