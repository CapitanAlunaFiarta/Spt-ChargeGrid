package ro.unitbv.chargegrid.station.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.common.CurrentUser;
import ro.unitbv.chargegrid.common.PageResponse;
import ro.unitbv.chargegrid.station.dto.StationDtos.StationDto;
import ro.unitbv.chargegrid.station.dto.StationDtos.StationRequest;
import ro.unitbv.chargegrid.station.entity.ConnectorStatus;
import ro.unitbv.chargegrid.station.entity.ConnectorType;
import ro.unitbv.chargegrid.station.service.StationService;

@RestController
@RequestMapping("/api/stations")
public class StationController {
    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    /** Exemplu: GET /api/stations?city=Brasov&connectorType=CCS2&status=AVAILABLE&page=0&size=10 */
    @GetMapping
    public PageResponse<StationDto> search(@RequestParam(name = "city", required = false) String city,
                                           @RequestParam(name = "connectorType", required = false) ConnectorType connectorType,
                                           @RequestParam(name = "status", required = false) ConnectorStatus status,
                                           Pageable pageable) {
        return stationService.search(city, connectorType, status, pageable);
    }

    @GetMapping("/{id}")
    public StationDto get(@PathVariable("id") long id) {
        return stationService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public StationDto create(@Valid @RequestBody StationRequest req, @AuthenticationPrincipal Jwt jwt) {
        return stationService.create(req, CurrentUser.id(jwt));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public StationDto update(@PathVariable("id") long id, @Valid @RequestBody StationRequest req) {
        return stationService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        stationService.delete(id);
    }
}
