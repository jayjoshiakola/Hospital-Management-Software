package com.sample.demo.service;

import com.sample.demo.dto.BillDto;
import com.sample.demo.dto.BillLineDto;
import com.sample.demo.dto.BillSaveRequest;
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.entity.Bill;
import com.sample.demo.entity.BillItem;
import com.sample.demo.entity.BillingCatalogItem;
import com.sample.demo.entity.Patient;
import com.sample.demo.repository.BillRepository;
import com.sample.demo.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillService {

    /**
     * Returns the total revenue for today (sum of totalAmount for bills with today's date and not deleted).
     */
    public BigDecimal getTodayRevenue() {
        LocalDate today = LocalDate.now();
        return billRepository.findAll().stream()
            .filter(bill -> today.equals(bill.getDate()) && !bill.isDeleted())
            .map(Bill::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private BillingCatalogItemService catalogItemService;

    public PagedResponse<BillDto> list(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Bill> result;
        if (search != null && !search.isBlank()) {
            result = billRepository.findByPatient_NameContainingIgnoreCase(search.trim(), pageable);
        } else {
            result = billRepository.findAll(pageable);
        }
        return PagedResponse.fromPage(result.map(this::toDto));
    }

    public BillDto getById(Long id) {
        Bill bill = billRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Bill not found: " + id));
        return toDto(bill);
    }

    @Transactional
    public BillDto create(BillSaveRequest request) {
        return saveInternal(new Bill(), request);
    }

    @Transactional
    public BillDto update(Long id, BillSaveRequest request) {
        Bill bill = billRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Bill not found: " + id));
        return saveInternal(bill, request);
    }

    @Transactional
    public void delete(Long id) {
        billRepository.deleteById(id);
    }

    private BillDto saveInternal(Bill bill, BillSaveRequest request) {
        if (request.getPatientId() == null) {
            throw new IllegalArgumentException("Patient id is required");
        }

        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + request.getPatientId()));

        bill.setPatient(patient);
        bill.setDate(Optional.ofNullable(request.getDate()).orElse(java.time.LocalDate.now()));
        bill.setDiscount(defaultZero(request.getDiscount()));
        bill.setPaidAmount(defaultZero(request.getPaidAmount()));
        bill.setStatus(Optional.ofNullable(request.getStatus()).map(String::trim).filter(s -> !s.isEmpty()).orElse(null));

        Map<Long, BillItem> existingItems = new LinkedHashMap<>();
        if (bill.getItems() != null) {
            for (BillItem item : bill.getItems()) {
                existingItems.put(item.getId(), item);
            }
        } else {
            bill.setItems(new LinkedHashSet<>());
        }

        Set<BillItem> updatedItems = new LinkedHashSet<>();
        BigDecimal grossTotal = BigDecimal.ZERO;

        List<BillSaveRequest.Line> lines = request.getItems() == null ? List.of() : request.getItems();

        for (BillSaveRequest.Line line : lines) {
            if (line.getQuantity() <= 0) {
                continue;
            }
            BillItem item = null;
            if (line.getId() != null) {
                item = existingItems.remove(line.getId());
            }
            if (item == null) {
                item = new BillItem();
                item.setBill(bill);
            }

            BillingCatalogItem catalogItem = null;
            if (line.getCatalogItemId() != null) {
                catalogItem = catalogItemService.findById(line.getCatalogItemId())
                    .orElseThrow(() -> new EntityNotFoundException("Billing item not found: " + line.getCatalogItemId()));
            }
            item.setCatalogItem(catalogItem);
            String description = line.getDescription();
            if (description == null || description.isBlank()) {
                description = catalogItem != null ? catalogItem.getName() : "";
            }
            item.setDescription(description);
            item.setQuantity(line.getQuantity());
            BigDecimal rate = defaultZero(line.getRate());
            if (rate.compareTo(BigDecimal.ZERO) <= 0 && catalogItem != null) {
                rate = catalogItem.getDefaultRate();
            }
            item.setRate(rate);
            BigDecimal amount = rate.multiply(BigDecimal.valueOf(line.getQuantity()));
            item.setAmount(amount);
            updatedItems.add(item);
            grossTotal = grossTotal.add(amount);
        }

        bill.getItems().clear();
        bill.getItems().addAll(updatedItems);

        BigDecimal discount = defaultZero(bill.getDiscount());
        BigDecimal netTotal = grossTotal.subtract(discount);
        if (netTotal.compareTo(BigDecimal.ZERO) < 0) {
            netTotal = BigDecimal.ZERO;
        }
        bill.setTotalAmount(netTotal);

        if (bill.getStatus() == null || bill.getStatus().isBlank()) {
            bill.setStatus(resolveStatus(netTotal, defaultZero(bill.getPaidAmount())));
        }

        Bill saved = billRepository.save(bill);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public Bill getEntity(Long id) {
        Bill bill = billRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Bill not found: " + id));
        if (bill.getItems() != null) {
            bill.getItems().size();
        }
        return bill;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String resolveStatus(BigDecimal total, BigDecimal paid) {
        if (paid.compareTo(total) >= 0 && total.compareTo(BigDecimal.ZERO) > 0) {
            return "PAID";
        }
        if (paid.compareTo(BigDecimal.ZERO) > 0 && paid.compareTo(total) < 0) {
            return "PARTIALLY_PAID";
        }
        return "UNPAID";
    }

    private BillDto toDto(Bill bill) {
        Patient patient = bill.getPatient();
        return BillDto.builder()
            .id(bill.getId())
            .patientId(patient != null ? patient.getId() : null)
            .patientName(patient != null ? patient.getName() : null)
            .patientPhone(patient != null ? patient.getPhoneNumber() : null)
            .date(bill.getDate())
            .totalAmount(bill.getTotalAmount())
            .paidAmount(bill.getPaidAmount())
            .discount(bill.getDiscount())
            .status(bill.getStatus())
            .items(toLineDtos(bill.getItems()))
            .build();
    }

    private List<BillLineDto> toLineDtos(Set<BillItem> items) {
        if (items == null) {
            return List.of();
        }
        return items.stream()
            .sorted((a, b) -> {
                if (Objects.equals(a.getId(), b.getId())) {
                    return 0;
                }
                if (a.getId() == null) {
                    return 1;
                }
                if (b.getId() == null) {
                    return -1;
                }
                return a.getId().compareTo(b.getId());
            })
            .map(item -> BillLineDto.builder()
                .id(item.getId())
                .catalogItemId(item.getCatalogItem() != null ? item.getCatalogItem().getId() : null)
                .catalogItemName(item.getCatalogItem() != null ? item.getCatalogItem().getName() : null)
                .description(item.getDescription())
                .quantity(item.getQuantity())
                .rate(item.getRate())
                .amount(item.getAmount())
                .build())
            .collect(Collectors.toList());
    }
}