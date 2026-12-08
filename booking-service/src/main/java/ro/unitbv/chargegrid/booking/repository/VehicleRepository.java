package ro.unitbv.chargegrid.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unitbv.chargegrid.booking.entity.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByUserId(Long userId);

    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);

    boolean existsByPlateNumber(String plateNumber);
}
