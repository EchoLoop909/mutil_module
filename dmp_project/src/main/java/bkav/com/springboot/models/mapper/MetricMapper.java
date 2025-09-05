package bkav.com.springboot.models.mapper;

import bkav.com.springboot.models.Dto.MetricCreateDTO;
import bkav.com.springboot.models.Dto.MetricResponseDTO;
import bkav.com.springboot.models.Entities.Metric;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {MetricManageMapper.class})
public interface MetricMapper {
    Metric toEntity(MetricCreateDTO dto);

    @Mapping(target = "metricManageDTO", source = "metricManage")
    MetricResponseDTO toDto(Metric entity);

    List<MetricResponseDTO> toDtoList(List<Metric> list);
}

