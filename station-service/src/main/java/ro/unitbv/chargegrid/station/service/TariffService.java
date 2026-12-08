package ro.unitbv.chargegrid.station.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.station.dto.StationDtos.TariffRequest;
import ro.unitbv.chargegrid.station.entity.Tariff;
import ro.unitbv.chargegrid.station.repository.TariffRepository;

import java.util.List;

@Service
public class TariffService {
    private final TariffRepository tariffs;

    public TariffService(TariffRepository tariffs) {
        this.tariffs = tariffs;
    }

    @Transactional(readOnly = true)
    public List<Tariff> findAll() {
        return tariffs.findAll();
    }

    @Transactional
    public Tariff create(TariffRequest req) {
        if (tariffs.existsByName(req.name())) {
            throw new ApiException(HttpStatus.CONFLICT, "Există deja un tarif cu numele " + req.name());
        }
        return tariffs.save(new Tariff(req.name(), req.pricePerKwh(), req.idleFeePerMin(), req.currency()));
    }

    /** Facturile existente nu se schimbă: booking-service păstrează prețul aplicat la facturare. */
    @Transactional
    public Tariff update(int id, TariffRequest req) {
        Tariff tariff = find(id);
        if (!tariff.getName().equals(req.name()) && tariffs.existsByName(req.name())) {
            throw new ApiException(HttpStatus.CONFLICT, "Există deja un tarif cu numele " + req.name());
        }
        tariff.update(req.name(), req.pricePerKwh(), req.idleFeePerMin(), req.currency());
        return tariff;
    }

    public Tariff find(int id) {
        return tariffs.findById(id).orElseThrow(() -> ApiException.notFound("Tariful " + id));
    }
}
