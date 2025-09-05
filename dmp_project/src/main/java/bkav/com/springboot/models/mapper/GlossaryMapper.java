package bkav.com.springboot.models.mapper;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Explorer;
import bkav.com.springboot.models.Entities.Glossary;
import bkav.com.springboot.models.Entities.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;
@Mapper(componentModel = "spring")
public interface GlossaryMapper {
    // Entity -> DTO
//    @Mapping(source = "tenant.tenantId", target = "tenantId")
    GlossaryResponseDTO toDto(Glossary glossary);

    List<GlossaryResponseDTO> toDtoList(List<Glossary> glossaries);

    ExplorerDto toExplorerDto(Explorer explorer);

    List<ExplorerDto> toExplorerDtoList(List<Explorer> explorers);

    // DTO -> Entity
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "tenant", ignore = true),
//            @Mapping(target = "explorers", ignore = true)
    })
    Glossary toEntity(GlossaryCreateDTO dto);
}
