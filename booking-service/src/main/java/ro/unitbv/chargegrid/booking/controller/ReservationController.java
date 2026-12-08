package ro.unitbv.chargegrid.booking.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationRequest;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.ReservationStatusRequest;
import ro.unitbv.chargegrid.booking.entity.ReservationStatus;
import ro.unitbv.chargegrid.booking.service.ReservationService;
import ro.unitbv.chargegrid.common.CurrentUser;
import ro.unitbv.chargegrid.common.PageResponse;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** Șoferul își vede rezervările; administratorul le vede pe toate. */
    @GetMapping
    public PageResponse<ReservationDto> getReservations(@AuthenticationPrincipal Jwt jwt,
                                                        @RequestParam(name = "status", required = false) ReservationStatus status,
                                                        Pageable pageable) {
        Long owner = CurrentUser.hasRole(jwt, "ROLE_ADMIN") ? null : CurrentUser.id(jwt);
        return reservationService.list(owner, status, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DRIVER')")
    public ReservationDto createReservation(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ReservationRequest req) {
        return reservationService.create(CurrentUser.id(jwt), req);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('DRIVER')")
    public ReservationDto updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id,
                                       @Valid @RequestBody ReservationStatusRequest req) {
        return reservationService.updateStatus(CurrentUser.id(jwt), id, req.status());
    }
}
