package com.sample.demo.controller;

import com.sample.demo.dto.BillingCatalogItemDto;
import com.sample.demo.dto.BillingCatalogItemRequest;
import com.sample.demo.entity.BillingCatalogItem;
import com.sample.demo.service.BillingCatalogItemService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/billing-items")
public class BillingCatalogItemController {

    @Autowired
    private BillingCatalogItemService catalogItemService;

    @GetMapping
    public List<BillingCatalogItemDto> search(@RequestParam(value = "query", required = false) String query) {
        return catalogItemService.search(query).stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }

    @PostMapping
    public BillingCatalogItemDto create(@RequestBody BillingCatalogItemRequest request) {
        BillingCatalogItem item = catalogItemService.createOrUpdate(request.getId(), request.getName(), request.getCode(), request.getDefaultRate());
        return toDto(item);
    }

    @PutMapping("/{id}")
    public BillingCatalogItemDto update(@PathVariable Long id, @RequestBody BillingCatalogItemRequest request) {
        BillingCatalogItem item = catalogItemService.createOrUpdate(id, request.getName(), request.getCode(), request.getDefaultRate());
        return toDto(item);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        catalogItemService.softDelete(id);
    }

    private BillingCatalogItemDto toDto(BillingCatalogItem item) {
        return BillingCatalogItemDto.builder()
            .id(item.getId())
            .name(item.getName())
            .code(item.getCode())
            .defaultRate(item.getDefaultRate())
            .active(item.isActive())
            .build();
    }
}
