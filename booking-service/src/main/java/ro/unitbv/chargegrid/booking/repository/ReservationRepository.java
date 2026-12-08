package ro.unitbv.chargegrid.booking.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unitbv.chargegrid.booking.entity.Reservation;
import ro.unitbv.chargegrid.booking.entity.ReservationStatus;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Două intervale [a, b) și [c, d) se suprapun dacă a < d și b > c. */
    @Query("select case when count(r) > 0 then true else false end from Reservation r"
            + " where r.connectorId = :connectorId and r.status in :statuses"
            + " and r.startTime < :end and r.endTime > :start")
    boolean existsOverlap(@Param("connectorId") Long connectorId, @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end, @Param("statuses") Collection<ReservationStatus> statuses);

    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    boolean existsByVehicleId(Long vehicleId);

    /** userId null = toate rezervările (administrator). */
    @Query("select r from Reservation r where (:userId is null or r.userId = :userId)"
            + " and (:status is null or r.status = :status)")
    Page<Reservation> search(@Param("userId") Long userId, @Param("status") ReservationStatus status,
                             Pageable pageable);
}
