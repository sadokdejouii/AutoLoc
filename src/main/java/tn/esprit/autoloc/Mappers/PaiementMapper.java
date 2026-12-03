package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.PaiementRequestDTO;
import tn.esprit.autoloc.DTO.PaiementResponseDTO;
import tn.esprit.autoloc.Entities.Paiement;

/**
 * Mapper MapStruct Paiement <-> DTO.
 * L'implementation (PaiementMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PaiementMapper {

    Paiement toEntity(PaiementRequestDTO dto);

    @Mapping(source = "contrat.idContrat", target = "idContrat")
    PaiementResponseDTO toDto(Paiement paiement);

    List<PaiementResponseDTO> toDtoList(List<Paiement> paiements);
}
