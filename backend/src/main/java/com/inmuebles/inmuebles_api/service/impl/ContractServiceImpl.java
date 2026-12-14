package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.exception.*;
import com.inmuebles.inmuebles_api.model.Contract;
import com.inmuebles.inmuebles_api.model.Property;
import com.inmuebles.inmuebles_api.model.Tenant;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.PropertyRepository;
import com.inmuebles.inmuebles_api.repository.TenantRepository;
import com.inmuebles.inmuebles_api.security.CurrentUserProvider;
import com.inmuebles.inmuebles_api.service.ContractService;
import com.inmuebles.inmuebles_api.service.ContractPaymentScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractServiceImpl implements ContractService {
    private final ContractRepository contractRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    private final CurrentUserProvider currentUser;
    private final ContractPaymentScheduleService paymentScheduleService;

    @Override
    @Transactional
    public ContractDetailResponse create(ContractCreateRequest request) {
        UUID ownerId = currentUser.getOwnerId();
        validateDates(request.startDate(), request.endDate());
        String reference = request.reference().trim().toUpperCase(Locale.ROOT);
        validateReference(reference, ownerId);
        Property property = lockProperty(request.propertyId(), ownerId);
        Tenant tenant = findOwnedTenant(request.tenantId(), ownerId);
        ensureNoOverlap(ownerId, property.getId(), request.startDate(), request.endDate(), request.status(), null);
        Contract contract = Contract.builder()
                .owner(currentUser.getOwner())
                .reference(reference)
                .property(property)
                .propertyId(property.getId())
                .tenant(tenant)
                .tenantId(tenant.getId())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .monthlyRent(request.monthlyRent())
                .depositAmount(request.depositAmount())
                .paymentDay(request.paymentDay())
                .status(request.status())
                .enabled(isEnabled(request.status()))
                .terminatedAt(terminatedAt(request.status()))
                .build();
        try { contractRepository.saveAndFlush(contract); }
        catch (DataIntegrityViolationException exception) { throw new ContractReferenceConflictException(); }
        if (contract.getStatus() == ContractStatus.ACTIVE) {
            property.setAvailable(false);
            propertyRepository.save(property);
            paymentScheduleService.generateMissingPayments(contract);
        }
        return toDetail(contract);
    }

    @Override
    @Transactional
    public ContractDetailResponse update(UUID id, ContractUpdateRequest request) {
        UUID ownerId = currentUser.getOwnerId();
        Contract contract = contractRepository.findByIdAndOwner_IdForUpdate(id, ownerId)
                .orElseThrow(ContractNotFoundException::new);
        Property previousProperty = contract.getProperty();
        validateDates(request.startDate(), request.endDate());
        lockProperties(contract.getProperty().getId(), request.propertyId(), ownerId);
        Property property = propertyRepository.findByIdAndOwner_IdAndEnabledTrue(request.propertyId(), ownerId)
                .orElseThrow(PropertyNotFoundException::new);
        Tenant tenant = findOwnedTenant(request.tenantId(), ownerId);
        ensureNoOverlap(ownerId, property.getId(), request.startDate(), request.endDate(), request.status(), id);
        contract.setProperty(property);
        contract.setPropertyId(property.getId());
        contract.setTenant(tenant);
        contract.setTenantId(tenant.getId());
        contract.setStartDate(request.startDate());
        contract.setEndDate(request.endDate());
        contract.setMonthlyRent(request.monthlyRent());
        contract.setDepositAmount(request.depositAmount());
        contract.setPaymentDay(request.paymentDay());
        contract.setStatus(request.status());
        contract.setEnabled(isEnabled(request.status()));
        contract.setTerminatedAt(terminatedAt(request.status()));
        try { contractRepository.saveAndFlush(contract); }
        catch (DataIntegrityViolationException exception) { throw new ContractReferenceConflictException(); }

        if (contract.getStatus() == ContractStatus.ACTIVE) {
            property.setAvailable(false);
            propertyRepository.save(property);
            paymentScheduleService.generateMissingPayments(contract);
        }
        if (!previousProperty.getId().equals(property.getId()) || contract.getStatus() != ContractStatus.ACTIVE) {
            boolean hasOtherActiveContracts = contractRepository.countOtherActiveContractsForProperty(
                    ownerId, previousProperty.getId(), contract.getId()) > 0;
            previousProperty.setAvailable(hasOtherActiveContracts);
            propertyRepository.save(previousProperty);
        }
        return toDetail(contract);
    }

    @Override
    public ContractDetailResponse get(UUID id) {
        Contract contract = contractRepository.findByIdAndOwner_Id(id, currentUser.getOwnerId())
                .orElseThrow(ContractNotFoundException::new);
        return toDetail(contract);
    }

    @Override
    public ContractPageResponse list(int page, int size, String search, ContractEffectiveStatus status) {
        UUID ownerId = currentUser.getOwnerId();
        LocalDate today = LocalDate.now();
        LocalDate until = today.plusDays(60);
        String query = clean(search);
        if (query == null) query = "";
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("startDate"), Sort.Order.asc("reference")));
        Page<Contract> contracts = status == null
                ? contractRepository.searchByOwner(ownerId, query, pageable)
                : contractRepository.searchByEffectiveStatus(ownerId, query, status, today, until, pageable);
        List<ContractSummaryResponse> content = contracts.getContent().stream().map(this::toSummary).toList();
        return new ContractPageResponse(content, contracts.getNumber(), contracts.getSize(), contracts.getTotalElements(),
                contracts.getTotalPages(),
                contractRepository.countActiveByOwner(ownerId, ContractStatus.ACTIVE, today),
                contractRepository.countExpiringByOwner(ownerId, ContractStatus.ACTIVE, today, until),
                Optional.ofNullable(contractRepository.sumActiveRentByOwner(ownerId, ContractStatus.ACTIVE, today))
                        .orElse(BigDecimal.ZERO));
    }

    @Override
    public ContractOptionsResponse options() {
        List<SelectOptionResponse> statuses = Arrays.stream(ContractStatus.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        List<SelectOptionResponse> filters = Arrays.stream(ContractEffectiveStatus.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        return new ContractOptionsResponse(statuses, filters);
    }

    @Override
    public String generateReference() {
        UUID ownerId = currentUser.getOwnerId();
        String datePart = LocalDate.now().toString().replace("-", "");
        for (int attempt = 0; attempt < 10; attempt++) {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
            String reference = "CTR-" + datePart + "-" + suffix;
            if (!contractRepository.existsByOwner_IdAndReferenceIgnoreCase(ownerId, reference)) return reference;
        }
        throw new ContractReferenceConflictException();
    }

    private Property lockProperty(UUID id, UUID ownerId) {
        return propertyRepository.findOwnedEnabledForUpdate(id, ownerId).orElseThrow(PropertyNotFoundException::new);
    }

    private void lockProperties(UUID firstId, UUID secondId, UUID ownerId) {
        List<UUID> ids = new ArrayList<>(new HashSet<>(List.of(firstId, secondId)));
        ids.sort(Comparator.comparing(UUID::toString));
        for (UUID propertyId : ids) lockProperty(propertyId, ownerId);
    }

    private Tenant findOwnedTenant(UUID id, UUID ownerId) {
        return tenantRepository.findByIdAndOwner_IdAndEnabledTrue(id, ownerId)
                .orElseThrow(TenantNotFoundException::new);
    }

    private void ensureNoOverlap(UUID ownerId, UUID propertyId, LocalDate start, LocalDate end,
                                 ContractStatus status, UUID contractId) {
        if (status != ContractStatus.ACTIVE) return;
        long overlaps = contractId == null
                ? contractRepository.countOverlappingActive(ownerId, propertyId, start, end, ContractStatus.ACTIVE)
                : contractRepository.countOverlappingActiveExcluding(ownerId, propertyId, start, end,
                        ContractStatus.ACTIVE, contractId);
        if (overlaps > 0) throw new ContractOverlapException();
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) throw new InvalidContractException("La fecha de vencimiento debe ser igual o posterior al inicio");
    }

    private void validateReference(String reference, UUID ownerId) {
        if (contractRepository.existsByOwner_IdAndReferenceIgnoreCase(ownerId, reference.trim())) {
            throw new ContractReferenceConflictException();
        }
    }

    private boolean isEnabled(ContractStatus status) {
        return status != ContractStatus.TERMINATED && status != ContractStatus.CANCELLED;
    }

    private LocalDate terminatedAt(ContractStatus status) {
        return status == ContractStatus.TERMINATED ? LocalDate.now() : null;
    }

    private ContractSummaryResponse toSummary(Contract contract) {
        return new ContractSummaryResponse(contract.getId(), contract.getReference(), contract.getProperty().getId(),
                contract.getProperty().getName(), contract.getTenant().getId(), contract.getTenant().getFullName(),
                contract.getStartDate(), contract.getEndDate(), contract.getStatus(), effectiveStatus(contract),
                contract.getMonthlyRent());
    }

    private ContractDetailResponse toDetail(Contract contract) {
        return new ContractDetailResponse(contract.getId(), contract.getReference(), contract.getProperty().getId(),
                contract.getProperty().getName(), contract.getProperty().getAddressLine(), contract.getTenant().getId(),
                contract.getTenant().getFullName(), contract.getTenant().getEmail(), contract.getTenant().getPhone(),
                contract.getStartDate(), contract.getEndDate(), contract.getStatus(), effectiveStatus(contract),
                contract.getMonthlyRent(), contract.getDepositAmount(), contract.getPaymentDay());
    }

    private ContractEffectiveStatus effectiveStatus(Contract contract) {
        ContractStatus status = contract.getStatus();
        if (status == null) status = Boolean.FALSE.equals(contract.getEnabled())
                ? contract.getTerminatedAt() == null ? ContractStatus.CANCELLED : ContractStatus.TERMINATED
                : ContractStatus.ACTIVE;
        if (status == ContractStatus.DRAFT) return ContractEffectiveStatus.DRAFT;
        if (status == ContractStatus.TERMINATED) return ContractEffectiveStatus.TERMINATED;
        if (status == ContractStatus.CANCELLED) return ContractEffectiveStatus.CANCELLED;
        if (Boolean.FALSE.equals(contract.getEnabled())) {
            return contract.getTerminatedAt() == null ? ContractEffectiveStatus.CANCELLED : ContractEffectiveStatus.TERMINATED;
        }
        LocalDate today = LocalDate.now();
        if (contract.getStartDate().isAfter(today)) return ContractEffectiveStatus.SCHEDULED;
        if (contract.getEndDate().isBefore(today)) return ContractEffectiveStatus.EXPIRED;
        if (!contract.getEndDate().isAfter(today.plusDays(60))) return ContractEffectiveStatus.EXPIRING;
        return ContractEffectiveStatus.ACTIVE;
    }

    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
