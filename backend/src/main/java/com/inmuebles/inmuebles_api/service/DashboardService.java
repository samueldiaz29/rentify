package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.DashboardResponse;
import java.time.YearMonth;

public interface DashboardService {
    DashboardResponse getDashboard(YearMonth period);
}
