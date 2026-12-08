package ro.unitbv.chargegrid.booking.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.booking.client.StationClient;
import ro.unitbv.chargegrid.booking.client.StationClient.ConnectorInfo;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.SessionDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.SessionStartRequest;
import ro.unitbv.chargegrid.booking.entity.*;
import ro.unitbv.chargegrid.booking.repository.SessionRepository;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.PageResponse;

import java.math.BigDecimal;

@Service
public class SessionService {
    private final SessionRepository sessions;
    private final VehicleService vehicleService;
    private final ReservationService reservationService;
    private final InvoiceService invoiceService;
    private final StationClient stationClient;

    public SessionService(SessionRepository sessions, VehicleService vehicleService,
                          ReservationService reservationService, InvoiceService invoiceService,
                          StationClient stationClient) {
        this.sessions = sessions;
        this.vehicleService = vehicleService;
        this.reservationService = reservationService;
        this.invoiceService = invoiceService;
        this.stationClient = stationClient;
    }

    /**
     * Pornire: cu rezervare, conectorul trebuie să fie RESERVED pentru acel șofer;
     * fără rezervare, conectorul trebuie să fie AVAILABLE.
     */
    @Transactional
    public SessionDto start(long userId, SessionStartRequest req) {
        Vehicle vehicle = vehicleService.findOwned(userId, req.vehicleId());
        Reservation reservation = null;
        if (req.reservationId() != null) {
            reservation = reservationService.findOwned(userId, req.reservationId());
            if (reservation.getStatus() != ReservationStatus.CONFIRMED
                    || !reservation.getConnectorId().equals(req.connectorId())) {
                throw new ApiException(HttpStatus.CONFLICT, "Rezervarea nu este valabilă pentru acest conector");
            }
        }
        if (sessions.existsByConnectorIdAndStatus(req.connectorId(), SessionStatus.ACTIVE)) {
            throw new ApiException(HttpStatus.CONFLICT, "Pe acest conector rulează deja o sesiune");
        }
        ConnectorInfo connector = stationClient.getConnector(req.connectorId());
        boolean free = StationClient.AVAILABLE.equals(connector.status())
                || (reservation != null && StationClient.RESERVED.equals(connector.status()));
        if (!free) {
            throw new ApiException(HttpStatus.CONFLICT, "Conectorul nu este disponibil (" + connector.status() + ")");
        }
        ReservationService.requireCompatible(vehicle, connector);

        if (reservation != null) {
            reservation.setStatus(ReservationStatus.COMPLETED);
        }
        ChargingSession session = sessions.save(new ChargingSession(reservation, userId, req.connectorId(), vehicle));
        stationClient.setStatus(req.connectorId(), StationClient.CHARGING);
        return SessionDto.from(session);
    }

    /** Oprire: salvează energia, eliberează conectorul și emite factura. */
    @Transactional
    public SessionDto stop(long userId, boolean staff, long id, BigDecimal energyKwh) {
        ChargingSession session = sessions.findById(id)
                .filter(s -> staff || s.getUserId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("Sesiunea " + id));
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Sesiunea este deja oprită");
        }
        ConnectorInfo connector = stationClient.getConnector(session.getConnectorId());
        session.stop(energyKwh);
        session.setInvoice(invoiceService.generate(session, connector.pricePerKwh(), connector.currency()));
        stationClient.setStatus(session.getConnectorId(), StationClient.AVAILABLE);
        return SessionDto.from(session);
    }

    /** ownerId null = toate sesiunile (operator, administrator). */
    @Transactional(readOnly = true)
    public PageResponse<SessionDto> list(Long ownerId, SessionStatus status, Pageable pageable) {
        return PageResponse.of(sessions.search(ownerId, status, pageable).map(SessionDto::from));
    }
}
