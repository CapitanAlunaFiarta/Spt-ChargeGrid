package ro.unitbv.chargegrid.booking.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.booking.client.StationClient;
import ro.unitbv.chargegrid.booking.client.StationClient.ConnectorInfo;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationRequest;
import ro.unitbv.chargegrid.booking.entity.Reservation;
import ro.unitbv.chargegrid.booking.entity.ReservationStatus;
import ro.unitbv.chargegrid.booking.entity.Vehicle;
import ro.unitbv.chargegrid.booking.repository.ReservationRepository;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.PageResponse;

import java.util.List;

@Service
public class ReservationService {
    /** Rezervările în aceste stări blochează intervalul pe conector. */
    static final List<ReservationStatus> BLOCKING = List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

    private final ReservationRepository reservations;
    private final VehicleService vehicleService;
    private final StationClient stationClient;

    public ReservationService(ReservationRepository reservations, VehicleService vehicleService,
                              StationClient stationClient) {
        this.reservations = reservations;
        this.vehicleService = vehicleService;
        this.stationClient = stationClient;
    }

    /** Fluxul din diagrama de secvență (Figura 6 din raport). */
    @Transactional
    public ReservationDto create(long userId, ReservationRequest req) {
        if (!req.endTime().isAfter(req.startTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ora de sfârșit trebuie să fie după ora de început");
        }
        Vehicle vehicle = vehicleService.findOwned(userId, req.vehicleId());
        if (reservations.existsOverlap(req.connectorId(), req.startTime(), req.endTime(), BLOCKING)) {
            throw new ApiException(HttpStatus.CONFLICT, "Conectorul este deja rezervat în acest interval");
        }
        ConnectorInfo connector = stationClient.getConnector(req.connectorId());
        if (!StationClient.AVAILABLE.equals(connector.status())) {
            throw new ApiException(HttpStatus.CONFLICT, "Conectorul nu este disponibil (" + connector.status() + ")");
        }
        requireCompatible(vehicle, connector);

        Reservation reservation = reservations.save(
                new Reservation(userId, req.connectorId(), vehicle, req.startTime(), req.endTime()));
        // Ultimul pas: dacă station-service nu răspunde, tranzacția se anulează și rezervarea nu rămâne salvată.
        stationClient.setStatus(req.connectorId(), StationClient.RESERVED);
        return ReservationDto.from(reservation);
    }

    /** Șoferul poate doar anula o rezervare activă; conectorul redevine disponibil. */
    @Transactional
    public ReservationDto updateStatus(long userId, long id, ReservationStatus status) {
        if (status != ReservationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "O rezervare poate fi doar anulată (CANCELLED)");
        }
        Reservation reservation = findOwned(userId, id);
        if (!BLOCKING.contains(reservation.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Rezervarea este deja " + reservation.getStatus());
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        stationClient.setStatus(reservation.getConnectorId(), StationClient.AVAILABLE);
        return ReservationDto.from(reservation);
    }

    /** ownerId null = toate rezervările (administrator). */
    @Transactional(readOnly = true)
    public PageResponse<ReservationDto> list(Long ownerId, ReservationStatus status, Pageable pageable) {
        return PageResponse.of(reservations.search(ownerId, status, pageable).map(ReservationDto::from));
    }

    public Reservation findOwned(long userId, long id) {
        return reservations.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Rezervarea " + id));
    }

    static void requireCompatible(Vehicle vehicle, ConnectorInfo connector) {
        if (!vehicle.getConnectorType().equalsIgnoreCase(connector.connectorType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vehiculul folosește conector " + vehicle.getConnectorType()
                    + ", iar conectorul ales este " + connector.connectorType());
        }
    }
}
