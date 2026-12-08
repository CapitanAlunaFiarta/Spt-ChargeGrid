package ro.unitbv.chargegrid.station.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.station.dto.StationDtos.TariffRequest;
import ro.unitbv.chargegrid.station.entity.Tariff;
import ro.unitbv.chargegrid.station.service.TariffService;

import java.util.List;

@RestController
@RequestMapping("/api/tariffs")
public class TariffController {
    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping
    public List<Tariff> getTariffs() {
        return tariffService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public Tariff createTariff(@Valid @RequestBody TariffRequest req) {
        return tariffService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public Tariff updateTariff(@PathVariable("id") int id, @Valid @RequestBody TariffRequest req) {
        return tariffService.update(id, req);
    }
}
