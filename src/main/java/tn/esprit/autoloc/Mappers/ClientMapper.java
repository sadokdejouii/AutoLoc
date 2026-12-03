package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.ClientRequestDTO;
import tn.esprit.autoloc.DTO.ClientResponseDTO;
import tn.esprit.autoloc.Entities.Client;

/**
 * Mapper MapStruct Client <-> DTO.
 * L'implementation (ClientMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ClientMapper {

    Client toEntity(ClientRequestDTO dto);

    ClientResponseDTO toDto(Client client);

    List<ClientResponseDTO> toDtoList(List<Client> clients);
}
