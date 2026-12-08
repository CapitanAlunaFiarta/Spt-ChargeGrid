package ro.unitbv.chargegrid.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Referință logică la identity_db.users.id. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plate_number", nullable = false, unique = true, length = 15)
    private String plateNumber;

    @Column(length = 40)
    private String brand;

    @Column(length = 40)
    private String model;

    @Column(name = "battery_kwh", precision = 6, scale = 2)
    private BigDecimal batteryKwh;

    /** Tipul de conector acceptat: TYPE2, CCS2 sau CHADEMO. */
    @Column(name = "connector_type", nullable = false, length = 20)
    private String connectorType;

    protected Vehicle() {
    }

    public Vehicle(Long userId, String plateNumber, String brand, String model, BigDecimal batteryKwh,
                   String connectorType) {
        this.userId = userId;
        update(plateNumber, brand, model, batteryKwh, connectorType);
    }

    public void update(String plateNumber, String brand, String model, BigDecimal batteryKwh, String connectorType) {
        this.plateNumber = plateNumber;
        this.brand = brand;
        this.model = model;
        this.batteryKwh = batteryKwh;
        this.connectorType = connectorType;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getPlateNumber() { return plateNumber; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public BigDecimal getBatteryKwh() { return batteryKwh; }
    public String getConnectorType() { return connectorType; }
}
