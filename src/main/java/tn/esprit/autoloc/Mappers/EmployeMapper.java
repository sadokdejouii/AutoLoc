package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.EmployeRequestDTO;
import tn.esprit.autoloc.DTO.EmployeResponseDTO;
import tn.esprit.autoloc.Entities.Employe;

/**
 * Mapper MapStruct Employe <-> DTO.
 * L'implementation (EmployeMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface EmployeMapper {

    Employe toEntity(EmployeRequestDTO dto);

    @Mapping(source = "agence.nom", target = "nomAgence")
    EmployeResponseDTO toDto(Employe employe);

    List<EmployeResponseDTO> toDtoList(List<Employe> employes);
}
