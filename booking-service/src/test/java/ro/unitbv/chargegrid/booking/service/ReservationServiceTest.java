package ro.unitbv.chargegrid.booking.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ro.unitbv.chargegrid.booking.client.StationClient;
import ro.unitbv.chargegrid.booking.client.StationClient.ConnectorInfo;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationRequest;
import ro.unitbv.chargegrid.booking.entity.Vehicle;
import ro.unitbv.chargegrid.booking.repository.ReservationRepository;
import ro.unitbv.chargegrid.common.ApiException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final VehicleService vehicleService = mock(VehicleService.class);
    private final StationClient stationClient = mock(StationClient.class);
    private final ReservationService service = new ReservationService(reservations, vehicleService, stationClient);

    private final Vehicle ccsCar = new Vehicle(7L, "BV01ABC", "Dacia", "Spring", new BigDecimal("27"), "CCS2");
    private final LocalDateTime start = LocalDateTime.now().plusHours(1);
    private final ReservationRequest request = new ReservationRequest(5L, 1L, start, start.plusHours(1));

    @Test
    void overlappingReservationIsRejectedWith409() {
        when(vehicleService.findOwned(7L, 1L)).thenReturn(ccsCar);
        when(reservations.existsOverlap(eq(5L), any(), any(), any())).thenReturn(true);

        ApiException e = assertThrows(ApiException.class, () -> service.create(7L, request));

        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(stationClient, never()).setStatus(anyLong(), anyString());
        verify(reservations, never()).save(any());
    }

    @Test
    void incompatibleConnectorIsRejectedWith400() {
        when(vehicleService.findOwned(7L, 1L)).thenReturn(ccsCar);
        when(stationClient.getConnector(5L)).thenReturn(
                new ConnectorInfo(5L, 1L, "TYPE2", new BigDecimal("22"), "AVAILABLE", new BigDecimal("1.5"), "RON"));

        ApiException e = assertThrows(ApiException.class, () -> service.create(7L, request));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        verify(reservations, never()).save(any());
    }

    @Test
    void endBeforeStartIsRejectedWith400() {
        ReservationRequest reversed = new ReservationRequest(5L, 1L, start, start.minusMinutes(30));

        ApiException e = assertThrows(ApiException.class, () -> service.create(7L, reversed));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }
}
