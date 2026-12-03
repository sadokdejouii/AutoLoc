package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.AgenceRequestDTO;
import tn.esprit.autoloc.DTO.AgenceResponseDTO;
import tn.esprit.autoloc.Entities.Agence;

/**
 * Mapper MapStruct Agence <-> DTO.
 * L'implementation (AgenceMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AgenceMapper {

    Agence toEntity(AgenceRequestDTO dto);

    AgenceResponseDTO toDto(Agence agence);

    List<AgenceResponseDTO> toDtoList(List<Agence> agences);
}
