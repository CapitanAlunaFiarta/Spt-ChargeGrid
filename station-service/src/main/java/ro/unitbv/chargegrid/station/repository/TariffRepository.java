package ro.unitbv.chargegrid.station.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unitbv.chargegrid.station.entity.Tariff;

public interface TariffRepository extends JpaRepository<Tariff, Integer> {
    boolean existsByName(String name);
}
