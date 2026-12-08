package ro.unitbv.chargegrid.station.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.station.dto.StationDtos.ConnectorDto;
import ro.unitbv.chargegrid.station.dto.StationDtos.ConnectorRequest;
import ro.unitbv.chargegrid.station.entity.ChargingStation;
import ro.unitbv.chargegrid.station.entity.Connector;
import ro.unitbv.chargegrid.station.entity.ConnectorStatus;
import ro.unitbv.chargegrid.station.entity.Tariff;
import ro.unitbv.chargegrid.station.repository.ConnectorRepository;

import java.util.List;

@Service
public class ConnectorService {
    private final ConnectorRepository connectors;
    private final StationService stationService;
    private final TariffService tariffService;

    public ConnectorService(ConnectorRepository connectors, StationService stationService,
                            TariffService tariffService) {
        this.connectors = connectors;
        this.stationService = stationService;
        this.tariffService = tariffService;
    }

    @Transactional(readOnly = true)
    public List<ConnectorDto> findByStation(long stationId) {
        stationService.find(stationId);
        return connectors.findByStationId(stationId).stream().map(ConnectorDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ConnectorDto get(long id) {
        return ConnectorDto.from(find(id));
    }

    @Transactional
    public ConnectorDto add(long stationId, ConnectorRequest req) {
        ChargingStation station = stationService.find(stationId);
        Tariff tariff = tariffService.find(req.tariffId());
        Connector connector = new Connector(req.connectorType(), req.maxPowerKw(), tariff);
        station.addConnector(connector);
        return ConnectorDto.from(connectors.save(connector));
    }

    /** Apelat de operator, de simulatorul de încărcător și de booking-service. */
    @Transactional
    public ConnectorDto changeStatus(long id, ConnectorStatus status) {
        Connector connector = find(id);
        connector.changeStatus(status);
        return ConnectorDto.from(connector);
    }

    private Connector find(long id) {
        return connectors.findById(id).orElseThrow(() -> ApiException.notFound("Conectorul " + id));
    }
}
