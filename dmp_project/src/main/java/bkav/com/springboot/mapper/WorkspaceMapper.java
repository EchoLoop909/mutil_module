package bkav.com.springboot.mapper;

import bkav.com.springboot.models.Dto.WorkspaceDto;
import bkav.com.springboot.models.Dto.WorkspaceManageDto;

import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DashboardDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DatawarehousesDto;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.Workspace;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;

// các join-entity (đổi package cho đúng dự án của bạn)
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageApp;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDashboard;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataFactory;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDatawarehouse;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataSourceInte;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class WorkspaceMapper {

    private WorkspaceMapper() {}

    /* ====================== PUBLIC API ====================== */

    public static WorkspaceDto toDto(Workspace ws) {
        if (ws == null) return null;

        return WorkspaceDto.builder()
                .id(ws.getId())
                .name(ws.getName())
                .description(ws.getDescription())
                .createDate(ws.getCreateDate())
                .updateDate(ws.getUpdateDate())
                .workspaceManageList(toManageDto(ws.getWorkspaceManage()))
                .build();
    }

    /* ====================== MANAGE ====================== */

    public static WorkspaceManageDto toManageDto(WorkspaceManage wm) {
        if (wm == null) return null;

        // ---------- Apps ----------
        Set<G_AppsDto> appSet = wm.getAppLinks() == null
                ? Collections.<G_AppsDto>emptySet()
                : wm.getAppLinks().stream()
//                .sorted(orderThenId(WorkspaceManageApp::getSortOrder, WorkspaceManageApp::getId))
                .map(WorkspaceMapper::toAppDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Dashboards ----------
        Set<G_DashboardDto> dashboardSet = wm.getDashboardLinks() == null
                ? Collections.<G_DashboardDto>emptySet()
                : wm.getDashboardLinks().stream()
                .map(WorkspaceMapper::toDashboardDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataFactories ----------
        Set<G_DataFactoryDto> dataFactorySet = wm.getDataFactoryLinks() == null
                ? Collections.<G_DataFactoryDto>emptySet()
                : wm.getDataFactoryLinks().stream()
                .map(WorkspaceMapper::toDataFactoryDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- Datawarehouses ----------
        Set<G_DatawarehousesDto> datawarehouseSet = wm.getDatawarehouseLinks() == null
                ? Collections.<G_DatawarehousesDto>emptySet()
                : wm.getDatawarehouseLinks().stream()
                .map(WorkspaceMapper::toDatawarehouseDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // ---------- DataSourceInte ----------
        Set<DataSourceInteGetlistDto> dataSourceSet = wm.getDataSourceLinks() == null
                ? Collections.<DataSourceInteGetlistDto>emptySet()
                : wm.getDataSourceLinks().stream()
                .map(WorkspaceMapper::toDataSourceInteDtoFromLink)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return WorkspaceManageDto.builder()
                .id(wm.getId())
                .apps(appSet)
                // nếu WorkspaceManageDto dùng key "dashbroards", hãy đảm bảo field trong DTO là "dashbroards"
                .dashbroards(dashboardSet)
                .dataFactoryDtos(dataFactorySet)
                .datawarehouses(datawarehouseSet)
                .dataSourceIntes(dataSourceSet)
                .build();
    }

    /* ====================== LINK → DTO ====================== */

    private static G_AppsDto toAppDtoFromLink(WorkspaceManageApp link) {
        if (link == null) return null;
        Apps a = link.getApp();
        if (a == null) return null;

        G_AppsDto dto = new G_AppsDto();
        dto.setId(a.getId());
        dto.setName(a.getName());
        dto.setDecscreption(a.getDecscreption());
        dto.setDateCreated(a.getDateCreated());
        dto.setDateModified(a.getDateModified());
        // Nếu cần thêm tagManageId từ link, mở rộng G_AppsDto rồi set vào đây
         dto.setReferenceId(String.valueOf(link.getId()));
        return dto;
    }

    private static G_DashboardDto toDashboardDtoFromLink(WorkspaceManageDashboard link) {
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
        dto.setReferenceId(String.valueOf(link.getId()));
        return dto;
    }

    private static G_DataFactoryDto toDataFactoryDtoFromLink(WorkspaceManageDataFactory link) {
        if (link == null) return null;
        DataFactory f = link.getDataFactory();
        if (f == null) return null;

        G_DataFactoryDto dto = new G_DataFactoryDto();
        dto.setId(f.getId());
        dto.setName(f.getName());
        dto.setDescription(f.getDescription());
        dto.setIdAlias(f.getIdAlias());
        dto.setFactoryStatus(f.getFactoryStatus()); // nếu là enum, G_DataFactoryDto nên là enum/string tương ứng
        dto.setFactoryType(f.getFactoryType());
        dto.setQueued(f.getQueued());
        dto.setRead(f.getRead());
        dto.setWrite(f.getWrite());
        dto.setCreateTime(f.getCreateTime());
        dto.setModifyTime(f.getModifyTime());
        dto.setCreateBy(f.getCreateBy());
        dto.setUpdateBy(f.getUpdateBy());
        dto.setReferenceId(String.valueOf(link.getId()));
        return dto;
    }

    private static G_DatawarehousesDto toDatawarehouseDtoFromLink(WorkspaceManageDatawarehouse link) {
        if (link == null) return null;
        Datawarehouse w = link.getDatawarehouse();
        if (w == null) return null;

        G_DatawarehousesDto dto = new G_DatawarehousesDto();
        dto.setId(w.getId());
        dto.setName(w.getName());
        dto.setDecscreption(w.getDecscreption());
        dto.setDateCreated(w.getDateCreated());
        dto.setDateModified(w.getDateModified());
        dto.setReferenceId(String.valueOf(link.getId()));
        return dto;
    }

    private static DataSourceInteGetlistDto toDataSourceInteDtoFromLink(WorkspaceManageDataSourceInte link) {
        if (link == null) return null;
        DataSourceInte s = link.getDataSourceInte();
        if (s == null) return null;

        return DataSourceInteGetlistDto.builder()
                .id(s.getId())
                .name(s.getName())
                .ds_type(s.getDataSource_type())
                .engine(s.getEngine() != null ? s.getEngine() : null)
                .url(s.getUrl()) // cân nhắc ẩn nếu nhạy cảm
                .referenceId(String.valueOf(link.getId()))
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
