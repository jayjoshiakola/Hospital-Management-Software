package com.sample.demo.service;

import com.sample.demo.entity.BillingCatalogItem;
import com.sample.demo.repository.BillingCatalogItemRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingCatalogItemService {

    @Autowired
    private BillingCatalogItemRepository repository;

    public List<BillingCatalogItem> recent() {
        return repository.findTop20ByIsDeletedFalseOrderByCreatedAtDesc();
    }

    public List<BillingCatalogItem> search(String query) {
        if (query == null || query.isBlank()) {
            return recent();
        }
        return repository.findByNameContainingIgnoreCaseAndIsDeletedFalseOrderByNameAsc(query.trim());
    }

    public Optional<BillingCatalogItem> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public BillingCatalogItem createOrUpdate(Long id, String name, String code, BigDecimal rate) {
        BillingCatalogItem item = id == null
            ? new BillingCatalogItem()
            : repository.findById(id).orElseGet(BillingCatalogItem::new);

        item.setName(name);
        item.setCode(code);
        item.setDefaultRate(rate == null ? BigDecimal.ZERO : rate);
        if (item.getId() == null) {
            item.setActive(true);
            item.setDeleted(false);
        }
        return repository.save(item);
    }

    @Transactional
    public void softDelete(Long id) {
        repository.findById(id).ifPresent(item -> {
            try {
                java.lang.reflect.Field f = item.getClass().getDeclaredField("isDeleted");
                f.setAccessible(true);
                f.set(item, true);
            } catch (Exception e) {
                try { item.getClass().getMethod("setIsDeleted", boolean.class).invoke(item, true); } catch (Exception ex) {
                    try { item.getClass().getMethod("setDeleted", boolean.class).invoke(item, true); } catch (Exception exc) { /* ignore */ }
                }
            }
            repository.save(item);
        });
    }
}
