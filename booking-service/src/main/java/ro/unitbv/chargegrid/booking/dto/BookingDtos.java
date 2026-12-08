package ro.unitbv.chargegrid.booking.dto;

import jakarta.validation.constraints.*;
import ro.unitbv.chargegrid.booking.entity.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO-urile booking-service, grupate într-un singur fișier. */
public final class BookingDtos {
    private BookingDtos() {
    }

    public record VehicleRequest(
            @NotBlank @Size(max = 15) String plateNumber,
            @NotBlank @Size(max = 40) String brand,
            @NotBlank @Size(max = 40) String model,
            @Positive BigDecimal batteryKwh,
            @NotBlank @Pattern(regexp = "TYPE2|CCS2|CHADEMO", message = "trebuie să fie TYPE2, CCS2 sau CHADEMO")
            String connectorType) {
    }

    public record VehicleDto(Long id, Long userId, String plateNumber, String brand, String model,
                             BigDecimal batteryKwh, String connectorType) {
        public static VehicleDto from(Vehicle v) {
            return new VehicleDto(v.getId(), v.getUserId(), v.getPlateNumber(), v.getBrand(), v.getModel(),
                    v.getBatteryKwh(), v.getConnectorType());
        }
    }

    public record ReservationRequest(
            @NotNull Long connectorId,
            @NotNull Long vehicleId,
            @NotNull @Future LocalDateTime startTime,
            @NotNull @Future LocalDateTime endTime) {
    }

    public record ReservationStatusRequest(@NotNull ReservationStatus status) {
    }

    public record ReservationDto(Long id, Long userId, Long connectorId, Long vehicleId, LocalDateTime startTime,
                                 LocalDateTime endTime, ReservationStatus status, LocalDateTime createdAt) {
        public static ReservationDto from(Reservation r) {
            return new ReservationDto(r.getId(), r.getUserId(), r.getConnectorId(), r.getVehicle().getId(),
                    r.getStartTime(), r.getEndTime(), r.getStatus(), r.getCreatedAt());
        }
    }

    public record SessionStartRequest(@NotNull Long connectorId, @NotNull Long vehicleId, Long reservationId) {
    }

    /** Oprirea sesiunii: energia citită de încărcător. */
    public record SessionStopRequest(@NotNull @DecimalMin("0.0") @Digits(integer = 5, fraction = 3) BigDecimal energyKwh) {
    }

    public record SessionDto(Long id, Long reservationId, Long userId, Long connectorId, Long vehicleId,
                             LocalDateTime startedAt, LocalDateTime endedAt, BigDecimal energyKwh,
                             SessionStatus status, Long invoiceId) {
        public static SessionDto from(ChargingSession s) {
            return new SessionDto(s.getId(), s.getReservation() == null ? null : s.getReservation().getId(),
                    s.getUserId(), s.getConnectorId(), s.getVehicle().getId(), s.getStartedAt(), s.getEndedAt(),
                    s.getEnergyKwh(), s.getStatus(), s.getInvoice() == null ? null : s.getInvoice().getId());
        }
    }

    public record InvoicePaymentRequest(@NotNull PaymentStatus paymentStatus) {
    }

    public record InvoiceDto(Long id, Long sessionId, Long userId, BigDecimal pricePerKwhApplied,
                             BigDecimal totalAmount, String currency, PaymentStatus paymentStatus,
                             LocalDateTime issuedAt) {
        public static InvoiceDto from(Invoice i) {
            return new InvoiceDto(i.getId(), i.getSession().getId(), i.getUserId(), i.getPricePerKwhApplied(),
                    i.getTotalAmount(), i.getCurrency(), i.getPaymentStatus(), i.getIssuedAt());
        }
    }

    public record StatsDto(long reservations, long sessions, long activeSessions, BigDecimal energyKwh,
                           long invoices, BigDecimal paidRevenue) {
    }
}
