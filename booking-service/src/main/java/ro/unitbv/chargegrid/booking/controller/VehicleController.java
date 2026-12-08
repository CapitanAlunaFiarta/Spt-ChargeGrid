package ro.unitbv.chargegrid.booking.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.VehicleDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.VehicleRequest;
import ro.unitbv.chargegrid.booking.service.VehicleService;
import ro.unitbv.chargegrid.common.CurrentUser;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@PreAuthorize("hasRole('DRIVER')")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleDto> getMyVehicles(@AuthenticationPrincipal Jwt jwt) {
        return vehicleService.findByUser(CurrentUser.id(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleDto addVehicle(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody VehicleRequest req) {
        return vehicleService.add(CurrentUser.id(jwt), req);
    }

    @PutMapping("/{id}")
    public VehicleDto updateVehicle(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id,
                                    @Valid @RequestBody VehicleRequest req) {
        return vehicleService.update(CurrentUser.id(jwt), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id) {
        vehicleService.delete(CurrentUser.id(jwt), id);
    }
}
