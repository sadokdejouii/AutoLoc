package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.VehiculeRequestDTO;
import tn.esprit.autoloc.DTO.VehiculeResponseDTO;
import tn.esprit.autoloc.Entities.Vehicule;

/**
 * Mapper MapStruct Vehicule <-> DTO.
 * L'implementation (VehiculeMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = EquipementMapper.class
)
public interface VehiculeMapper {

    Vehicule toEntity(VehiculeRequestDTO dto);

    @Mapping(source = "agence.nom", target = "nomAgence")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    List<VehiculeResponseDTO> toDtoList(List<Vehicule> vehicules);
}
