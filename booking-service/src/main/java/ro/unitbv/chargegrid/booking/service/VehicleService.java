package ro.unitbv.chargegrid.booking.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.VehicleDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.VehicleRequest;
import ro.unitbv.chargegrid.booking.entity.Vehicle;
import ro.unitbv.chargegrid.booking.repository.ReservationRepository;
import ro.unitbv.chargegrid.booking.repository.SessionRepository;
import ro.unitbv.chargegrid.booking.repository.VehicleRepository;
import ro.unitbv.chargegrid.common.ApiException;

import java.util.List;

@Service
public class VehicleService {
    private final VehicleRepository vehicles;
    private final ReservationRepository reservations;
    private final SessionRepository sessions;

    public VehicleService(VehicleRepository vehicles, ReservationRepository reservations, SessionRepository sessions) {
        this.vehicles = vehicles;
        this.reservations = reservations;
        this.sessions = sessions;
    }

    @Transactional(readOnly = true)
    public List<VehicleDto> findByUser(long userId) {
        return vehicles.findByUserId(userId).stream().map(VehicleDto::from).toList();
    }

    @Transactional
    public VehicleDto add(long userId, VehicleRequest req) {
        String plate = normalizePlate(req.plateNumber());
        if (vehicles.existsByPlateNumber(plate)) {
            throw new ApiException(HttpStatus.CONFLICT, "Vehiculul " + plate + " este deja înregistrat");
        }
        return VehicleDto.from(vehicles.save(new Vehicle(userId, plate, req.brand(), req.model(),
                req.batteryKwh(), req.connectorType())));
    }

    @Transactional
    public VehicleDto update(long userId, long id, VehicleRequest req) {
        Vehicle vehicle = findOwned(userId, id);
        String plate = normalizePlate(req.plateNumber());
        if (!plate.equals(vehicle.getPlateNumber()) && vehicles.existsByPlateNumber(plate)) {
            throw new ApiException(HttpStatus.CONFLICT, "Vehiculul " + plate + " este deja înregistrat");
        }
        vehicle.update(plate, req.brand(), req.model(), req.batteryKwh(), req.connectorType());
        return VehicleDto.from(vehicle);
    }

    /** Vehiculele cu istoric rămân, ca rezervările și facturile vechi să fie complete. */
    @Transactional
    public void delete(long userId, long id) {
        Vehicle vehicle = findOwned(userId, id);
        if (reservations.existsByVehicleId(id) || sessions.existsByVehicleId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Vehiculul are rezervări sau sesiuni și nu poate fi șters");
        }
        vehicles.delete(vehicle);
    }

    /** Un șofer vede doar vehiculele proprii; pentru restul răspunsul este 404. */
    public Vehicle findOwned(long userId, long id) {
        return vehicles.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Vehiculul " + id));
    }

    static String normalizePlate(String plate) {
        return plate.replaceAll("[\\s-]", "").toUpperCase();
    }
}
