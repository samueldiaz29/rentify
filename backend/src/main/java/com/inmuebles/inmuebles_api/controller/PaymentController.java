package com.inmuebles.inmuebles_api.controller;
import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import com.inmuebles.inmuebles_api.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/payments") @RequiredArgsConstructor @Validated
public class PaymentController {
    private final PaymentService service;
    @GetMapping public PaymentPageResponse list(@RequestParam(defaultValue="0") @Min(0) int page,
        @RequestParam(defaultValue="10") @Min(1) @Max(100) int size,@RequestParam(required=false) String search,
        @RequestParam(required=false) LocalDate period,@RequestParam(required=false) PaymentStatus status) {
        return service.list(page,size,search,period,status);
    }
    @GetMapping("/options") public PaymentOptionsResponse options(){return service.options();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public PaymentDetailResponse create(@Valid @RequestBody CreatePaymentRequest request){return service.create(request);}
    @GetMapping("/{id}") public PaymentDetailResponse get(@PathVariable UUID id){return service.get(id);}
    @PostMapping("/{id}/charge") public PaymentDetailResponse charge(@PathVariable UUID id,@Valid @RequestBody RegisterPaymentChargeRequest request){return service.registerCharge(id,request);}
    @PostMapping("/{id}/reverse") public PaymentDetailResponse reverse(@PathVariable UUID id,@Valid @RequestBody ReversePaymentRequest request){return service.reverse(id,request);}
}
