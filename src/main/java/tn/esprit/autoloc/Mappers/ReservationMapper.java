package tn.esprit.autoloc.Mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import tn.esprit.autoloc.DTO.ReservationRequestDTO;
import tn.esprit.autoloc.DTO.ReservationResponseDTO;
import tn.esprit.autoloc.Entities.Reservation;

/**
 * Mapper MapStruct Reservation <-> DTO.
 * L'implementation (ReservationMapperImpl) est generee a la compilation dans target/generated-sources.
 * unmappedTargetPolicy = IGNORE : l'id et les associations ne viennent jamais du DTO de requete.
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ReservationMapper {

    Reservation toEntity(ReservationRequestDTO dto);

    @Mapping(source = "client.nom", target = "nomClient")
    @Mapping(source = "vehicule.immatriculation", target = "immatriculationVehicule")
    @Mapping(source = "contrat.idContrat", target = "idContrat")
    ReservationResponseDTO toDto(Reservation reservation);

    List<ReservationResponseDTO> toDtoList(List<Reservation> reservations);
}
