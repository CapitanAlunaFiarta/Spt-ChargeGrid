package ro.unitbv.chargegrid.booking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unitbv.chargegrid.booking.entity.ChargingSession;
import ro.unitbv.chargegrid.booking.entity.SessionStatus;

import java.math.BigDecimal;

public interface SessionRepository extends JpaRepository<ChargingSession, Long> {
    boolean existsByConnectorIdAndStatus(Long connectorId, SessionStatus status);

    boolean existsByVehicleId(Long vehicleId);

    long countByStatus(SessionStatus status);

    @Query("select s from ChargingSession s where (:userId is null or s.userId = :userId)"
            + " and (:status is null or s.status = :status)")
    Page<ChargingSession> search(@Param("userId") Long userId, @Param("status") SessionStatus status,
                                 Pageable pageable);

    /** Null dacă nu există încă nicio sesiune. */
    @Query("select sum(s.energyKwh) from ChargingSession s")
    BigDecimal totalEnergyKwh();
}
