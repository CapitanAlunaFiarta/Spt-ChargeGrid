package ro.unitbv.chargegrid.station.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ro.unitbv.chargegrid.station.entity.ChargingStation;
import ro.unitbv.chargegrid.station.entity.Connector;
import ro.unitbv.chargegrid.station.entity.ConnectorType;
import ro.unitbv.chargegrid.station.entity.Tariff;
import ro.unitbv.chargegrid.station.repository.StationRepository;
import ro.unitbv.chargegrid.station.repository.TariffRepository;

import java.math.BigDecimal;

/** Date demo pentru prezentare: 2 tarife și 3 stații, create doar dacă baza e goală. */
@Component
public class DataSeeder implements CommandLineRunner {
    // Contul operator creat de identity-service la prima pornire (admin = 1, operator = 2)
    private static final long DEMO_OPERATOR_ID = 2L;

    private final TariffRepository tariffs;
    private final StationRepository stations;
    private final boolean enabled;

    public DataSeeder(TariffRepository tariffs, StationRepository stations,
                      @Value("${chargegrid.seed.demo-data}") boolean enabled) {
        this.tariffs = tariffs;
        this.stations = stations;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || tariffs.count() > 0) {
            return;
        }
        Tariff ac = tariffs.save(new Tariff("Standard AC", new BigDecimal("1.50"), new BigDecimal("0.20"), "RON"));
        Tariff dc = tariffs.save(new Tariff("Rapid DC", new BigDecimal("2.40"), new BigDecimal("0.50"), "RON"));

        station("ChargeGrid Coresi", "Str. Zaharia Stancu 1", "Brasov", "45.672900", "25.615700",
                new Connector(ConnectorType.TYPE2, new BigDecimal("22"), ac),
                new Connector(ConnectorType.CCS2, new BigDecimal("150"), dc));
        station("ChargeGrid Campus UniTBv", "Str. Politehnicii 1", "Brasov", "45.646900", "25.600700",
                new Connector(ConnectorType.TYPE2, new BigDecimal("11"), ac));
        station("ChargeGrid Ploiesti Vest", "Bd. Republicii 300", "Ploiesti", "44.947000", "26.000000",
                new Connector(ConnectorType.CCS2, new BigDecimal("50"), dc),
                new Connector(ConnectorType.CHADEMO, new BigDecimal("50"), dc));
    }

    private void station(String name, String address, String city, String lat, String lon, Connector... connectors) {
        ChargingStation station = new ChargingStation(name, address, city, new BigDecimal(lat), new BigDecimal(lon),
                DEMO_OPERATOR_ID);
        for (Connector c : connectors) {
            station.addConnector(c);
        }
        stations.save(station);
    }
}
