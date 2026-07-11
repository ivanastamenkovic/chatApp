package rs.ac.uns.ftn.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.backend.dto.AnalyticsSummaryDTO;
import rs.ac.uns.ftn.backend.model.AnalyticsGranularity;
import rs.ac.uns.ftn.backend.service.AnalyticsService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnalyticsSummaryDTO> getAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "DAY") AnalyticsGranularity granularity) {

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = LocalDateTime.of(endDate, LocalTime.of(23, 59, 59));

        return ResponseEntity.ok(analyticsService.getAnalytics(start, end, granularity));
    }
}