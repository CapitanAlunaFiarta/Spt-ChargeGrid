package ro.unitbv.chargegrid.station.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unitbv.chargegrid.station.entity.ChargingStation;
import ro.unitbv.chargegrid.station.entity.ConnectorStatus;
import ro.unitbv.chargegrid.station.entity.ConnectorType;

public interface StationRepository extends JpaRepository<ChargingStation, Long> {

    String SEARCH_WHERE = " from ChargingStation s left join s.connectors c where s.active = true"
            + " and (:city is null or lower(s.city) = lower(:city))"
            + " and (:type is null or c.connectorType = :type)"
            + " and (:status is null or c.status = :status)";

    /** Filtrele null sunt ignorate; o stație apare dacă are cel puțin un conector potrivit. */
    @Query(value = "select distinct s" + SEARCH_WHERE, countQuery = "select count(distinct s)" + SEARCH_WHERE)
    Page<ChargingStation> search(@Param("city") String city, @Param("type") ConnectorType type,
                                 @Param("status") ConnectorStatus status, Pageable pageable);
}
