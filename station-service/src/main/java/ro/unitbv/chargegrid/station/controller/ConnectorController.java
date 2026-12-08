package ro.unitbv.chargegrid.station.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.station.dto.StationDtos.ConnectorDto;
import ro.unitbv.chargegrid.station.dto.StationDtos.ConnectorRequest;
import ro.unitbv.chargegrid.station.dto.StationDtos.ConnectorStatusRequest;
import ro.unitbv.chargegrid.station.service.ConnectorService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ConnectorController {
    private final ConnectorService connectorService;

    public ConnectorController(ConnectorService connectorService) {
        this.connectorService = connectorService;
    }

    @GetMapping("/stations/{stationId}/connectors")
    public List<ConnectorDto> getConnectors(@PathVariable("stationId") long stationId) {
        return connectorService.findByStation(stationId);
    }

    @PostMapping("/stations/{stationId}/connectors")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public ConnectorDto addConnector(@PathVariable("stationId") long stationId,
                                     @Valid @RequestBody ConnectorRequest req) {
        return connectorService.add(stationId, req);
    }

    @GetMapping("/connectors/{id}")
    public ConnectorDto getConnector(@PathVariable("id") long id) {
        return connectorService.get(id);
    }

    @PatchMapping("/connectors/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN','SERVICE')")
    public ConnectorDto updateStatus(@PathVariable("id") long id, @Valid @RequestBody ConnectorStatusRequest req) {
        return connectorService.changeStatus(id, req.status());
    }
}
