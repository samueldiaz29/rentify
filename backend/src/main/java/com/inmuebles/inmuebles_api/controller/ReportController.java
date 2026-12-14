package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.ReportResponse;
import com.inmuebles.inmuebles_api.exception.InvalidReportRequestException;
import com.inmuebles.inmuebles_api.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping
    public ReportResponse getReport(@RequestParam(required = false) String period,
                                    @RequestParam(required = false) String asOfDate) {
        YearMonth selectedPeriod;
        try {
            selectedPeriod = period == null || period.isBlank() ? YearMonth.now() : YearMonth.parse(period);
        } catch (DateTimeException exception) {
            throw new InvalidReportRequestException("El período debe tener el formato AAAA-MM (por ejemplo, 2026-06).");
        }

        LocalDate cutoff;
        try {
            cutoff = asOfDate == null || asOfDate.isBlank()
                    ? (selectedPeriod.equals(YearMonth.now()) ? LocalDate.now() : selectedPeriod.atEndOfMonth())
                    : LocalDate.parse(asOfDate);
        } catch (DateTimeException exception) {
            throw new InvalidReportRequestException("La fecha de corte debe tener el formato AAAA-MM-DD.");
        }
        if (!YearMonth.from(cutoff).equals(selectedPeriod)) {
            throw new InvalidReportRequestException("La fecha de corte debe pertenecer al período seleccionado.");
        }
        return reportService.getReport(selectedPeriod, cutoff);
    }
}
