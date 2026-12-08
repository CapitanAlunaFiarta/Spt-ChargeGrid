package ro.unitbv.chargegrid.booking.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.unitbv.chargegrid.booking.dto.BookingDtos.StatsDto;
import ro.unitbv.chargegrid.booking.service.StatsService;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StatsDto getStats() {
        return statsService.globalStats();
    }
}
