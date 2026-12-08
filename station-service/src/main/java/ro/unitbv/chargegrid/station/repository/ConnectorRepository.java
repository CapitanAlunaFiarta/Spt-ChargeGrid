package ro.unitbv.chargegrid.station.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unitbv.chargegrid.station.entity.Connector;

import java.util.List;

public interface ConnectorRepository extends JpaRepository<Connector, Long> {
    List<Connector> findByStationId(Long stationId);
}
