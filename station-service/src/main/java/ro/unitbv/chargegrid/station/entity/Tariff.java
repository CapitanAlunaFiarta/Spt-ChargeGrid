package ro.unitbv.chargegrid.station.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tariffs")
public class Tariff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "price_per_kwh", nullable = false, precision = 8, scale = 4)
    private BigDecimal pricePerKwh;

    @Column(name = "idle_fee_per_min", nullable = false, precision = 8, scale = 4)
    private BigDecimal idleFeePerMin = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String currency = "RON";

    protected Tariff() {
    }

    public Tariff(String name, BigDecimal pricePerKwh, BigDecimal idleFeePerMin, String currency) {
        update(name, pricePerKwh, idleFeePerMin, currency);
    }

    public void update(String name, BigDecimal pricePerKwh, BigDecimal idleFeePerMin, String currency) {
        this.name = name;
        this.pricePerKwh = pricePerKwh;
        this.idleFeePerMin = idleFeePerMin != null ? idleFeePerMin : BigDecimal.ZERO;
        this.currency = currency != null ? currency.toUpperCase() : "RON";
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPricePerKwh() { return pricePerKwh; }
    public BigDecimal getIdleFeePerMin() { return idleFeePerMin; }
    public String getCurrency() { return currency; }
}
