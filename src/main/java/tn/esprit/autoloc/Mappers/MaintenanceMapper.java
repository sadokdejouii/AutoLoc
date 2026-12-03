package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.MaintenanceRequestDTO;
import tn.esprit.autoloc.DTO.MaintenanceResponseDTO;
import tn.esprit.autoloc.Entities.Maintenance;

/**
 * Mapper MapStruct Maintenance <-> DTO.
 * L'implementation (MaintenanceMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface MaintenanceMapper {

    Maintenance toEntity(MaintenanceRequestDTO dto);

    @Mapping(source = "vehicule.immatriculation", target = "immatriculationVehicule")
    MaintenanceResponseDTO toDto(Maintenance maintenance);

    List<MaintenanceResponseDTO> toDtoList(List<Maintenance> maintenances);
}
