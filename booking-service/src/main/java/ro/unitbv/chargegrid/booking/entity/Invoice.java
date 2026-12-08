package ro.unitbv.chargegrid.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", unique = true)
    private ChargingSession session;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Copia prețului din momentul facturării: o schimbare de tarif nu modifică facturile vechi. */
    @Column(name = "price_per_kwh_applied", nullable = false, precision = 8, scale = 4)
    private BigDecimal pricePerKwhApplied;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, columnDefinition = "varchar(10)")
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    protected Invoice() {
    }

    public Invoice(ChargingSession session, BigDecimal pricePerKwhApplied, BigDecimal totalAmount, String currency) {
        this.session = session;
        this.userId = session.getUserId();
        this.pricePerKwhApplied = pricePerKwhApplied;
        this.totalAmount = totalAmount;
        this.currency = currency;
    }

    public void markPaid() {
        this.paymentStatus = PaymentStatus.PAID;
    }

    public Long getId() { return id; }
    public ChargingSession getSession() { return session; }
    public Long getUserId() { return userId; }
    public BigDecimal getPricePerKwhApplied() { return pricePerKwhApplied; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
}
