package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import com.inmuebles.inmuebles_api.exception.*;
import com.inmuebles.inmuebles_api.model.Contract;
import com.inmuebles.inmuebles_api.model.Payment;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.PaymentRepository;
import com.inmuebles.inmuebles_api.security.CurrentUserProvider;
import com.inmuebles.inmuebles_api.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository payments;
    private final ContractRepository contracts;
    private final CurrentUserProvider currentUser;
    private static final Map<String,String> METHODS=Map.of("EFECTIVO","Efectivo","TRANSFERENCIA","Transferencia bancaria","DEPOSITO","Depósito","OTRO","Otro");

    @Override public PaymentPageResponse list(int page,int size,String search,LocalDate period,PaymentStatus status){
        UUID owner=currentUser.getOwnerId(); LocalDate today=LocalDate.now();
        String normalizedSearch=search==null?"":search.trim();
        Page<Payment> result; List<Payment> all;
        if(period!=null){
            if(status==null){
                result=payments.searchForPeriod(owner,period,normalizedSearch,PageRequest.of(page,size,Sort.unsorted()));
                all=payments.findFilteredForPeriod(owner,period,normalizedSearch);
            }else{
                result=payments.searchForPeriodAndStatus(owner,period,status,today,normalizedSearch,PageRequest.of(page,size,Sort.unsorted()));
                all=payments.findFilteredForPeriodAndStatus(owner,period,status,today,normalizedSearch);
            }
        }else{
            result=payments.search(owner,period,status,today,normalizedSearch,PageRequest.of(page,size, Sort.unsorted()));
            all=payments.findFiltered(owner,period,status,today,normalizedSearch);
        }
        BigDecimal collected=BigDecimal.ZERO,pending=BigDecimal.ZERO,overdue=BigDecimal.ZERO; long collectedCount=0,pendingCount=0,overdueCount=0;
        for(Payment p:all){PaymentStatus effective=effective(p,today); if(effective==PaymentStatus.PAGADO){collected=collected.add(p.getAmountDue());collectedCount++;} else if(effective==PaymentStatus.PENDIENTE){pending=pending.add(p.getAmountDue());pendingCount++;} else if(effective==PaymentStatus.ATRASADO){overdue=overdue.add(p.getAmountDue());overdueCount++;}}
        return new PaymentPageResponse(result.getContent().stream().map(p->summary(p,today)).toList(),result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages(),collected,collectedCount,pending,pendingCount,overdue,overdueCount);
    }
    @Override public PaymentDetailResponse get(UUID id){return detail(owned(id));}
    @Override @Transactional public PaymentDetailResponse create(CreatePaymentRequest request){
        UUID owner=currentUser.getOwnerId(); Contract contract=contracts.findByIdAndOwner_Id(request.contractId(),owner).orElseThrow(ContractNotFoundException::new);
        if(request.periodStart().getDayOfMonth()!=1) throw new IllegalArgumentException("El período debe corresponder al primer día del mes");
        if(request.dueDate().isBefore(request.periodStart())) throw new IllegalArgumentException("El vencimiento debe ser igual o posterior al período");
        if(payments.existsByContract_IdAndPeriodStart(contract.getId(),request.periodStart())) throw new PaymentConflictException("Ya existe una obligación para este contrato y período");
        Payment p=Payment.builder().owner(currentUser.getOwner()).contract(contract).periodStart(request.periodStart()).concept(request.concept().trim()).amountDue(request.amountDue()).dueDate(request.dueDate()).status(PaymentStatus.PENDIENTE).enabled(true).build();
        try{return detail(payments.saveAndFlush(p));}catch(DataIntegrityViolationException ex){throw new PaymentConflictException("Ya existe una obligación para este contrato y período");}
    }
    @Override @Transactional public PaymentDetailResponse registerCharge(UUID id,RegisterPaymentChargeRequest request){
        Payment p=owned(id); if(p.getStatus()==PaymentStatus.PAGADO)throw new PaymentConflictException("Este pago ya fue registrado como cobrado");
        if(p.getStatus()==PaymentStatus.REVERSADO)throw new PaymentConflictException("No se puede cobrar una obligación reversada");
        String method=request.paymentMethod().trim().toUpperCase(Locale.ROOT); if(!METHODS.containsKey(method))throw new IllegalArgumentException("Método de pago no válido");
        if(request.paidAt().isAfter(LocalDate.now()))throw new IllegalArgumentException("La fecha de cobro no puede ser futura");
        p.setPaidAt(request.paidAt());p.setPaymentMethod(method);p.setStatus(PaymentStatus.PAGADO);return detail(payments.save(p));
    }
    @Override @Transactional public PaymentDetailResponse reverse(UUID id,ReversePaymentRequest request){
        Payment p=owned(id);if(p.getStatus()==PaymentStatus.REVERSADO)throw new PaymentConflictException("El pago ya está reversado");
        p.setStatus(PaymentStatus.REVERSADO);p.setReversedAt(LocalDateTime.now());p.setReversalReason(request.reason().trim());p.setEnabled(false);return detail(payments.save(p));
    }
    @Override public PaymentOptionsResponse options(){UUID owner=currentUser.getOwnerId();return new PaymentOptionsResponse(Arrays.stream(PaymentStatus.values()).map(s->new SelectOptionResponse(s.name(),label(s))).toList(),METHODS.entrySet().stream().map(e->new SelectOptionResponse(e.getKey(),e.getValue())).toList(),payments.findPeriods(owner).stream().map(LocalDate::toString).toList());}
    private Payment owned(UUID id){return payments.findByIdAndOwner_Id(id,currentUser.getOwnerId()).orElseThrow(PaymentNotFoundException::new);}
    private PaymentStatus effective(Payment p,LocalDate today){return p.getStatus()==PaymentStatus.PENDIENTE&&p.getDueDate().isBefore(today)?PaymentStatus.ATRASADO:p.getStatus();}
    private String label(PaymentStatus s){return switch(s){case PENDIENTE->"Pendiente";case PAGADO->"Pagado";case ATRASADO->"Vencido";case REVERSADO->"Reversado";};}
    private PaymentSummaryResponse summary(Payment p,LocalDate today){return new PaymentSummaryResponse(p.getId(),p.getContract().getId(),p.getContract().getReference(),p.getConcept(),p.getContract().getProperty().getId(),p.getContract().getProperty().getName(),p.getContract().getTenant().getId(),p.getContract().getTenant().getFullName(),p.getPeriodStart(),p.getAmountDue(),p.getDueDate(),effective(p,today),p.getPaidAt(),p.getPaymentMethod());}
    private PaymentDetailResponse detail(Payment p){return new PaymentDetailResponse(p.getId(),p.getContract().getId(),p.getContract().getReference(),p.getConcept(),p.getContract().getProperty().getId(),p.getContract().getProperty().getName(),p.getContract().getProperty().getAddressLine(),p.getContract().getTenant().getId(),p.getContract().getTenant().getFullName(),p.getPeriodStart(),p.getAmountDue(),p.getDueDate(),effective(p,LocalDate.now()),p.getPaidAt(),p.getPaymentMethod(),p.getCreatedAt(),p.getUpdatedAt(),p.getReversedAt(),p.getReversalReason());}
}
