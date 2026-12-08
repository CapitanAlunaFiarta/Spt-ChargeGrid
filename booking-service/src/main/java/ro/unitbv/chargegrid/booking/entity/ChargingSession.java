package ro.unitbv.chargegrid.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "charging_sessions")
public class ChargingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null pentru o sesiune pornită fără rezervare. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", unique = true)
    private Reservation reservation;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "connector_id", nullable = false)
    private Long connectorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "energy_kwh", nullable = false, precision = 8, scale = 3)
    private BigDecimal energyKwh = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private SessionStatus status = SessionStatus.ACTIVE;

    @OneToOne(mappedBy = "session")
    private Invoice invoice;

    protected ChargingSession() {
    }

    public ChargingSession(Reservation reservation, Long userId, Long connectorId, Vehicle vehicle) {
        this.reservation = reservation;
        this.userId = userId;
        this.connectorId = connectorId;
        this.vehicle = vehicle;
    }

    public void stop(BigDecimal energyKwh) {
        this.energyKwh = energyKwh;
        this.endedAt = LocalDateTime.now();
        this.status = SessionStatus.COMPLETED;
    }

    public Long getId() { return id; }
    public Reservation getReservation() { return reservation; }
    public Long getUserId() { return userId; }
    public Long getConnectorId() { return connectorId; }
    public Vehicle getVehicle() { return vehicle; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public BigDecimal getEnergyKwh() { return energyKwh; }
    public SessionStatus getStatus() { return status; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }
}
