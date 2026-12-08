package ro.unitbv.chargegrid.station.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.common.ApiException;
import ro.unitbv.chargegrid.common.PageResponse;
import ro.unitbv.chargegrid.station.dto.StationDtos.StationDto;
import ro.unitbv.chargegrid.station.dto.StationDtos.StationRequest;
import ro.unitbv.chargegrid.station.entity.ChargingStation;
import ro.unitbv.chargegrid.station.entity.ConnectorStatus;
import ro.unitbv.chargegrid.station.entity.ConnectorType;
import ro.unitbv.chargegrid.station.repository.StationRepository;

@Service
public class StationService {
    private final StationRepository stations;

    public StationService(StationRepository stations) {
        this.stations = stations;
    }

    @Transactional(readOnly = true)
    public PageResponse<StationDto> search(String city, ConnectorType type, ConnectorStatus status, Pageable pageable) {
        return PageResponse.of(stations.search(city, type, status, pageable).map(StationDto::from));
    }

    @Transactional(readOnly = true)
    public StationDto get(long id) {
        return StationDto.from(find(id));
    }

    /** Dacă cererea nu precizează operatorul, stația îi aparține celui care o creează. */
    @Transactional
    public StationDto create(StationRequest req, long currentUserId) {
        Long operator = req.operatorUserId() != null ? req.operatorUserId() : currentUserId;
        ChargingStation station = new ChargingStation(req.name(), req.address(), req.city(),
                req.latitude(), req.longitude(), operator);
        return StationDto.from(stations.save(station));
    }

    @Transactional
    public StationDto update(long id, StationRequest req) {
        ChargingStation station = find(id);
        station.update(req.name(), req.address(), req.city(), req.latitude(), req.longitude(),
                req.active() == null || req.active());
        if (req.operatorUserId() != null) {
            station.setOperatorUserId(req.operatorUserId());
        }
        return StationDto.from(station);
    }

    @Transactional
    public void delete(long id) {
        stations.delete(find(id));
    }

    public ChargingStation find(long id) {
        return stations.findById(id).orElseThrow(() -> ApiException.notFound("Stația " + id));
    }
}
