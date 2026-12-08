package ro.unitbv.chargegrid.booking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.StatsDto;
import ro.unitbv.chargegrid.booking.entity.PaymentStatus;
import ro.unitbv.chargegrid.booking.entity.SessionStatus;
import ro.unitbv.chargegrid.booking.repository.InvoiceRepository;
import ro.unitbv.chargegrid.booking.repository.ReservationRepository;
import ro.unitbv.chargegrid.booking.repository.SessionRepository;

import java.math.BigDecimal;

@Service
public class StatsService {
    private final ReservationRepository reservations;
    private final SessionRepository sessions;
    private final InvoiceRepository invoices;

    public StatsService(ReservationRepository reservations, SessionRepository sessions, InvoiceRepository invoices) {
        this.reservations = reservations;
        this.sessions = sessions;
        this.invoices = invoices;
    }

    @Transactional(readOnly = true)
    public StatsDto globalStats() {
        return new StatsDto(reservations.count(), sessions.count(), sessions.countByStatus(SessionStatus.ACTIVE),
                orZero(sessions.totalEnergyKwh()), invoices.count(),
                orZero(invoices.sumByPaymentStatus(PaymentStatus.PAID)));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
