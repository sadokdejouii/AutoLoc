package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.ContratRequestDTO;
import tn.esprit.autoloc.DTO.ContratResponseDTO;
import tn.esprit.autoloc.Entities.Contrat;

/**
 * Mapper MapStruct Contrat <-> DTO.
 * L'implementation (ContratMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = PaiementMapper.class
)
public interface ContratMapper {

    Contrat toEntity(ContratRequestDTO dto);

    ContratResponseDTO toDto(Contrat contrat);

    List<ContratResponseDTO> toDtoList(List<Contrat> contrats);
}
