package ro.unitbv.chargegrid.station.dto;

import jakarta.validation.constraints.*;
import ro.unitbv.chargegrid.station.entity.ChargingStation;
import ro.unitbv.chargegrid.station.entity.Connector;
import ro.unitbv.chargegrid.station.entity.ConnectorStatus;
import ro.unitbv.chargegrid.station.entity.ConnectorType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** DTO-urile station-service, grupate într-un singur fișier. */
public final class StationDtos {
    private StationDtos() {
    }

    public record StationRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 200) String address,
            @NotBlank @Size(max = 60) String city,
            @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
            @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
            Long operatorUserId,
            Boolean active) {
    }

    public record StationDto(Long id, String name, String address, String city, BigDecimal latitude,
                             BigDecimal longitude, Long operatorUserId, boolean active,
                             List<ConnectorDto> connectors) {
        public static StationDto from(ChargingStation s) {
            return new StationDto(s.getId(), s.getName(), s.getAddress(), s.getCity(), s.getLatitude(),
                    s.getLongitude(), s.getOperatorUserId(), s.isActive(),
                    s.getConnectors().stream().map(ConnectorDto::from).toList());
        }
    }

    public record ConnectorRequest(
            @NotNull ConnectorType connectorType,
            @NotNull @Positive BigDecimal maxPowerKw,
            @NotNull Integer tariffId) {
    }

    public record ConnectorStatusRequest(@NotNull ConnectorStatus status) {
    }

    /** Folosit și de booking-service: prețul tarifului vine odată cu conectorul. */
    public record ConnectorDto(Long id, Long stationId, ConnectorType connectorType, BigDecimal maxPowerKw,
                               ConnectorStatus status, LocalDateTime statusUpdatedAt, Integer tariffId,
                               BigDecimal pricePerKwh, String currency) {
        public static ConnectorDto from(Connector c) {
            return new ConnectorDto(c.getId(), c.getStation().getId(), c.getConnectorType(), c.getMaxPowerKw(),
                    c.getStatus(), c.getStatusUpdatedAt(), c.getTariff().getId(),
                    c.getTariff().getPricePerKwh(), c.getTariff().getCurrency());
        }
    }

    public record TariffRequest(
            @NotBlank @Size(max = 50) String name,
            @NotNull @DecimalMin("0.0") BigDecimal pricePerKwh,
            @DecimalMin("0.0") BigDecimal idleFeePerMin,
            @Size(min = 3, max = 3) String currency) {
    }
}
