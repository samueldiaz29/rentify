package com.inmuebles.inmuebles_api.service;
import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import java.time.LocalDate;
import java.util.UUID;
public interface PaymentService {
    PaymentPageResponse list(int page,int size,String search,LocalDate period,PaymentStatus status);
    PaymentDetailResponse get(UUID id);
    PaymentDetailResponse create(CreatePaymentRequest request);
    PaymentDetailResponse registerCharge(UUID id,RegisterPaymentChargeRequest request);
    PaymentDetailResponse reverse(UUID id,ReversePaymentRequest request);
    PaymentOptionsResponse options();
}
