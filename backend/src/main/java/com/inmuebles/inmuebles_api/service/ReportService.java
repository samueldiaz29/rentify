package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.ReportResponse;
import java.time.LocalDate;
import java.time.YearMonth;

public interface ReportService {
    ReportResponse getReport(YearMonth period, LocalDate asOfDate);
}
