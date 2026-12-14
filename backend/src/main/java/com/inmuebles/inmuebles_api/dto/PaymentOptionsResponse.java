package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record PaymentOptionsResponse(List<SelectOptionResponse> statuses, List<SelectOptionResponse> paymentMethods,
        List<String> periods) { }
