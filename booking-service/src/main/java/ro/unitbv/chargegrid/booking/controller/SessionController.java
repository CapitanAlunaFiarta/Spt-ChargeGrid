package ro.unitbv.chargegrid.booking.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.SessionDto;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.SessionStartRequest;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.SessionStopRequest;
import ro.unitbv.chargegrid.booking.entity.SessionStatus;
import ro.unitbv.chargegrid.booking.service.SessionService;
import ro.unitbv.chargegrid.common.CurrentUser;
import ro.unitbv.chargegrid.common.PageResponse;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {
    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('DRIVER')")
    public SessionDto startSession(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SessionStartRequest req) {
        return sessionService.start(CurrentUser.id(jwt), req);
    }

    /** Oprește sesiunea: șoferul titular, operatorul sau simulatorul de încărcător (cont operator). */
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('DRIVER','OPERATOR','ADMIN')")
    public SessionDto stopSession(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") long id,
                                  @Valid @RequestBody SessionStopRequest req) {
        return sessionService.stop(CurrentUser.id(jwt), CurrentUser.isStaff(jwt), id, req.energyKwh());
    }

    @GetMapping
    public PageResponse<SessionDto> getSessions(@AuthenticationPrincipal Jwt jwt,
                                                @RequestParam(name = "status", required = false) SessionStatus status,
                                                Pageable pageable) {
        Long owner = CurrentUser.isStaff(jwt) ? null : CurrentUser.id(jwt);
        return sessionService.list(owner, status, pageable);
    }
}
