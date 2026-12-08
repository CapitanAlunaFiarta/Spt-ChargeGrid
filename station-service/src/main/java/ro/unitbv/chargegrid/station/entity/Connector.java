package ro.unitbv.chargegrid.station.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "connectors")
public class Connector {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id")
    private ChargingStation station;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tariff_id")
    private Tariff tariff;

    @Enumerated(EnumType.STRING)
    @Column(name = "connector_type", nullable = false, columnDefinition = "varchar(20)")
    private ConnectorType connectorType;

    @Column(name = "max_power_kw", nullable = false, precision = 6, scale = 2)
    private BigDecimal maxPowerKw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private ConnectorStatus status = ConnectorStatus.AVAILABLE;

    @Column(name = "status_updated_at")
    private LocalDateTime statusUpdatedAt = LocalDateTime.now();

    protected Connector() {
    }

    public Connector(ConnectorType connectorType, BigDecimal maxPowerKw, Tariff tariff) {
        this.connectorType = connectorType;
        this.maxPowerKw = maxPowerKw;
        this.tariff = tariff;
    }

    public void changeStatus(ConnectorStatus status) {
        this.status = status;
        this.statusUpdatedAt = LocalDateTime.now();
    }

    void setStation(ChargingStation station) { this.station = station; }

    public Long getId() { return id; }
    public ChargingStation getStation() { return station; }
    public Tariff getTariff() { return tariff; }
    public ConnectorType getConnectorType() { return connectorType; }
    public BigDecimal getMaxPowerKw() { return maxPowerKw; }
    public ConnectorStatus getStatus() { return status; }
    public LocalDateTime getStatusUpdatedAt() { return statusUpdatedAt; }
}
