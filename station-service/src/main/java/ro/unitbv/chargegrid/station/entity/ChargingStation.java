package ro.unitbv.chargegrid.station.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "charging_stations", indexes = @Index(name = "idx_station_city", columnList = "city"))
public class ChargingStation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(nullable = false, length = 60)
    private String city;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    /** Referință logică la identity_db.users.id (fără cheie externă: altă bază de date). */
    @Column(name = "operator_user_id")
    private Long operatorUserId;

    @Column(nullable = false)
    private boolean active = true;

    // Compoziție: conectorii se șterg odată cu stația
    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Connector> connectors = new ArrayList<>();

    protected ChargingStation() {
    }

    public ChargingStation(String name, String address, String city, BigDecimal latitude, BigDecimal longitude,
                           Long operatorUserId) {
        update(name, address, city, latitude, longitude, true);
        this.operatorUserId = operatorUserId;
    }

    public void update(String name, String address, String city, BigDecimal latitude, BigDecimal longitude,
                       boolean active) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
    }

    public void addConnector(Connector connector) {
        connector.setStation(this);
        connectors.add(connector);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public Long getOperatorUserId() { return operatorUserId; }
    public void setOperatorUserId(Long operatorUserId) { this.operatorUserId = operatorUserId; }
    public boolean isActive() { return active; }
    public List<Connector> getConnectors() { return connectors; }
}
