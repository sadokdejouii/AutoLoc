package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.EquipementRequestDTO;
import tn.esprit.autoloc.DTO.EquipementResponseDTO;
import tn.esprit.autoloc.Entities.Equipement;

/**
 * Mapper MapStruct Equipement <-> DTO.
 * L'implementation (EquipementMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EquipementMapper {

    Equipement toEntity(EquipementRequestDTO dto);

    EquipementResponseDTO toDto(Equipement equipement);

    List<EquipementResponseDTO> toDtoList(List<Equipement> equipements);
}
