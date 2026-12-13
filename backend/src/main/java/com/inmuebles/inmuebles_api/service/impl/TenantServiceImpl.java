package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.exception.TenantNotFoundException;
import com.inmuebles.inmuebles_api.exception.InvalidTenantDocumentException;
import com.inmuebles.inmuebles_api.model.Tenant;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.TenantRepository;
import com.inmuebles.inmuebles_api.security.CurrentUserProvider;
import com.inmuebles.inmuebles_api.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantServiceImpl implements TenantService {
    private final TenantRepository tenantRepository;
    private final ContractRepository contractRepository;
    private final CurrentUserProvider currentUser;

    @Override
    @Transactional
    public TenantResponse create(TenantCreateRequest request) {
        validateDocument(request.documentType(), request.documentNumber());
        Tenant tenant = Tenant.builder()
                .owner(currentUser.getOwner())
                .fullName(request.fullName().trim())
                .email(cleanEmail(request.email()))
                .phone(clean(request.phone()))
                .documentType(request.documentType())
                .documentNumber(cleanDocumentNumber(request.documentNumber()))
                .preferredContactChannel(request.preferredContactChannel() == null ? null : request.preferredContactChannel().name())
                .enabled(true)
                .build();
        return toResponse(tenantRepository.save(tenant), null);
    }

    @Override
    @Transactional
    public TenantResponse update(UUID id, TenantUpdateRequest request) {
        validateDocument(request.documentType(), request.documentNumber());
        Tenant tenant = findOwned(id);
        tenant.setFullName(request.fullName().trim());
        tenant.setEmail(cleanEmail(request.email()));
        tenant.setPhone(clean(request.phone()));
        tenant.setDocumentType(request.documentType());
        tenant.setDocumentNumber(cleanDocumentNumber(request.documentNumber()));
        tenant.setPreferredContactChannel(request.preferredContactChannel() == null ? null : request.preferredContactChannel().name());
        return toResponse(tenantRepository.save(tenant), currentContract(tenant.getId()));
    }

    @Override
    public TenantDetailResponse get(UUID id) {
        Tenant tenant = findOwned(id);
        ContractRepository.TenantCurrentContractView current = currentContract(id);
        List<TenantContractResponse> history = contractRepository.findTenantContractHistory(currentUser.getOwnerId(), id)
                .stream()
                .map(contract -> new TenantContractResponse(
                        contract.getContractId(), contract.getPropertyId(), contract.getPropertyName(),
                        contract.getStartDate(), contract.getEndDate(), isCurrent(contract, LocalDate.now())
                )).toList();
        return new TenantDetailResponse(toResponse(tenant, current), history);
    }

    @Override
    public TenantPageResponse list(int page, int size, String search, TenantStatus status) {
        UUID ownerId = currentUser.getOwnerId();
        LocalDate today = LocalDate.now();
        String normalizedSearch = clean(search);
        if (normalizedSearch == null) normalizedSearch = "";
        String statusFilter = status == null ? "ALL" : status.name();
        Page<Tenant> result = tenantRepository.searchDirectory(ownerId, normalizedSearch, statusFilter, today,
                PageRequest.of(page, size, Sort.by(Sort.Order.asc("fullName"), Sort.Order.asc("id"))));
        Map<UUID, ContractRepository.TenantCurrentContractView> activeContracts = currentContracts(ownerId,
                result.getContent().stream().map(Tenant::getId).toList(), today);
        List<TenantSummaryResponse> content = result.getContent().stream().map(tenant -> {
            TenantResponse response = toResponse(tenant, activeContracts.get(tenant.getId()));
            return new TenantSummaryResponse(response.id(), response.fullName(), response.email(), response.phone(),
                    response.status(), response.currentPropertyName(), response.contractStartDate());
        }).toList();
        return new TenantPageResponse(content, result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), tenantRepository.countEnabledByOwner(ownerId),
                tenantRepository.countActiveByOwner(ownerId, today),
                tenantRepository.countWithoutCurrentContractByOwner(ownerId, today),
                contractRepository.countExpiringByOwner(ownerId, today, today.plusDays(60)));
    }

    @Override
    public TenantOptionsPageResponse options(int page, int size) {
        Page<Tenant> result = tenantRepository.findByOwner_IdAndEnabledTrue(currentUser.getOwnerId(),
                PageRequest.of(page, size, Sort.by(Sort.Order.asc("fullName"), Sort.Order.asc("id"))));
        List<TenantOptionResponse> options = result.getContent().stream()
                .map(tenant -> new TenantOptionResponse(tenant.getId(), tenant.getFullName(), tenant.getEmail())).toList();
        List<SelectOptionResponse> statuses = Arrays.stream(TenantStatus.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        List<SelectOptionResponse> documents = Arrays.stream(TenantDocumentType.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        List<SelectOptionResponse> channels = Arrays.stream(TenantContactChannel.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        return new TenantOptionsPageResponse(options, result.getNumber(), result.getSize(), result.getTotalPages(),
                statuses, documents, channels);
    }

    private Tenant findOwned(UUID id) {
        return tenantRepository.findByIdAndOwner_Id(id, currentUser.getOwnerId())
                .orElseThrow(TenantNotFoundException::new);
    }

    private Map<UUID, ContractRepository.TenantCurrentContractView> currentContracts(UUID ownerId, List<UUID> ids, LocalDate today) {
        if (ids.isEmpty()) return Map.of();
        Map<UUID, ContractRepository.TenantCurrentContractView> result = new HashMap<>();
        contractRepository.findCurrentTenantContracts(ownerId, ids, today)
                .forEach(contract -> result.putIfAbsent(contract.getTenantId(), contract));
        return result;
    }

    private ContractRepository.TenantCurrentContractView currentContract(UUID tenantId) {
        return currentContracts(currentUser.getOwnerId(), List.of(tenantId), LocalDate.now()).get(tenantId);
    }

    private TenantResponse toResponse(Tenant tenant, ContractRepository.TenantCurrentContractView contract) {
        TenantStatus status;
        if (Boolean.FALSE.equals(tenant.getEnabled())) status = TenantStatus.INACTIVE;
        else status = contract == null ? TenantStatus.WITHOUT_CONTRACT : TenantStatus.ACTIVE;
        TenantContactChannel channel = null;
        if (tenant.getPreferredContactChannel() != null) {
            try { channel = TenantContactChannel.valueOf(tenant.getPreferredContactChannel()); }
            catch (IllegalArgumentException ignored) { channel = TenantContactChannel.OTHER; }
        }
        return new TenantResponse(tenant.getId(), tenant.getFullName(), tenant.getEmail(), tenant.getPhone(),
                tenant.getDocumentType(), tenant.getDocumentNumber(), channel,
                status, contract == null ? null : contract.getPropertyId(),
                contract == null ? null : contract.getPropertyName(), contract == null ? null : contract.getContractId(),
                contract == null ? null : contract.getStartDate(), contract == null ? null : contract.getEndDate());
    }

    private boolean isCurrent(ContractRepository.TenantContractHistoryView contract, LocalDate today) {
        return contract.getStatus() == ContractStatus.ACTIVE && Boolean.TRUE.equals(contract.getEnabled()) && contract.getTerminatedAt() == null
                && (contract.getStartDate() == null || !contract.getStartDate().isAfter(today))
                && (contract.getEndDate() == null || !contract.getEndDate().isBefore(today));
    }

    private String cleanEmail(String value) {
        String email = clean(value);
        return email == null ? null : email.toLowerCase(Locale.ROOT);
    }

    private String cleanDocumentNumber(String value) {
        String documentNumber = clean(value);
        return documentNumber == null ? null : documentNumber.toUpperCase(Locale.ROOT);
    }

    private void validateDocument(TenantDocumentType documentType, String documentNumber) {
        boolean hasType = documentType != null;
        boolean hasNumber = documentNumber != null && !documentNumber.isBlank();
        if (hasType != hasNumber) throw new InvalidTenantDocumentException();
    }

    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
