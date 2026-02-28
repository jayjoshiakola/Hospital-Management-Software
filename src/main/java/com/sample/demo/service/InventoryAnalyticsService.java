package com.sample.demo.service;

import com.sample.demo.dto.InventoryDashboardView;
import com.sample.demo.dto.InventoryDashboardView.CategorySummary;
import com.sample.demo.dto.InventoryDashboardView.DailyTallyRow;
import com.sample.demo.dto.InventoryDashboardView.ItemSnapshot;
import com.sample.demo.dto.InventoryDashboardView.StatusBreakdown;
import com.sample.demo.entity.InventoryItem;
import com.sample.demo.repository.InventoryItemRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InventoryAnalyticsService {

    private enum InventoryStatus {
        OUT_OF_STOCK("Out of Stock"),
        CRITICAL("Critical"),
        LOW("Low"),
        HEALTHY("Healthy");

        private final String label;

        InventoryStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    public InventoryDashboardView buildDashboard() {
        List<InventoryItem> items = inventoryItemRepository.findAll().stream()
            .filter(InventoryItem::isActive)
            .collect(Collectors.toList());

        int totalSkus = items.size();
        int totalUnits = items.stream().mapToInt(InventoryItem::getStock).sum();

        Map<InventoryStatus, Long> statusCounts = items.stream()
            .collect(Collectors.groupingBy(this::deriveStatus, () -> new EnumMap<>(InventoryStatus.class), Collectors.counting()));

        long actionableSkus = statusCounts.getOrDefault(InventoryStatus.CRITICAL, 0L)
            + statusCounts.getOrDefault(InventoryStatus.OUT_OF_STOCK, 0L);
        long lowStockSkus = statusCounts.getOrDefault(InventoryStatus.LOW, 0L)
            + statusCounts.getOrDefault(InventoryStatus.CRITICAL, 0L)
            + statusCounts.getOrDefault(InventoryStatus.OUT_OF_STOCK, 0L);
        long outOfStockSkus = statusCounts.getOrDefault(InventoryStatus.OUT_OF_STOCK, 0L);

        List<StatusBreakdown> statusBreakdown = new ArrayList<>();
        for (InventoryStatus status : InventoryStatus.values()) {
            long count = statusCounts.getOrDefault(status, 0L);
            double percentage = totalSkus == 0 ? 0.0 : (count * 100.0) / totalSkus;
            statusBreakdown.add(new StatusBreakdown(status.getLabel(), count, percentage));
        }

        List<CategorySummary> categorySummaries = items.stream()
            .collect(Collectors.groupingBy(item -> normalizeCategory(item.getCategory())))
            .entrySet()
            .stream()
            .map(entry -> buildCategorySummary(entry.getKey(), entry.getValue()))
            .sorted(Comparator.comparing(CategorySummary::getCategory))
            .collect(Collectors.toList());

        List<ItemSnapshot> sortedBySeverity = items.stream()
            .sorted(Comparator
                .comparing((InventoryItem item) -> severity(deriveStatus(item)))
                .thenComparing(item -> item.getStock() - item.getReorderLevel())
                .thenComparing(InventoryItem::getName, String.CASE_INSENSITIVE_ORDER))
            .map(item -> toSnapshot(item, deriveStatus(item)))
            .collect(Collectors.toList());

        List<DailyTallyRow> dailyTally = sortedBySeverity.stream()
            .limit(5)
            .map(snapshot -> new DailyTallyRow(
                snapshot.getItemName(),
                snapshot.getStatusLabel(),
                snapshot.getLocation(),
                snapshot.getStock(),
                snapshot.getReorderLevel(),
                snapshot.getVariance()))
            .collect(Collectors.toList());

        return new InventoryDashboardView(
            totalSkus,
            totalUnits,
            (int) lowStockSkus,
            (int) outOfStockSkus,
            (int) actionableSkus,
            statusBreakdown,
            categorySummaries,
            dailyTally,
            sortedBySeverity
        );
    }

    private CategorySummary buildCategorySummary(String category, List<InventoryItem> items) {
        int skuCount = items.size();
        int totalUnits = items.stream().mapToInt(InventoryItem::getStock).sum();
        long actionableSkus = items.stream()
            .map(this::deriveStatus)
            .filter(status -> status == InventoryStatus.CRITICAL || status == InventoryStatus.OUT_OF_STOCK)
            .count();
        long criticalSkus = items.stream()
            .map(this::deriveStatus)
            .filter(status -> status == InventoryStatus.OUT_OF_STOCK)
            .count();
        return new CategorySummary(category, skuCount, totalUnits, (int) actionableSkus, (int) criticalSkus);
    }

    private ItemSnapshot toSnapshot(InventoryItem item, InventoryStatus status) {
        int variance = item.getStock() - item.getReorderLevel();
        String lastTallyDate = item.getLastTallyDate() == null ? "Never" : item.getLastTallyDate().toString();
        return new ItemSnapshot(
            item.getName(),
            normalizeCategory(item.getCategory()),
            status.getLabel(),
            item.getLocation(),
            lastTallyDate,
            item.getStock(),
            item.getReorderLevel(),
            variance);
    }

    private InventoryStatus deriveStatus(InventoryItem item) {
        int stock = item.getStock();
        int reorderLevel = Math.max(item.getReorderLevel(), 0);
        if (stock <= 0) {
            return InventoryStatus.OUT_OF_STOCK;
        }
        if (reorderLevel > 0 && stock <= reorderLevel) {
            return InventoryStatus.CRITICAL;
        }
        int lowThreshold = reorderLevel > 0 ? reorderLevel + Math.max(1, (int) Math.ceil(reorderLevel * 0.5)) : 5;
        if (stock <= lowThreshold) {
            return InventoryStatus.LOW;
        }
        return InventoryStatus.HEALTHY;
    }

    private int severity(InventoryStatus status) {
        return switch (status) {
            case OUT_OF_STOCK -> 0;
            case CRITICAL -> 1;
            case LOW -> 2;
            case HEALTHY -> 3;
        };
    }

    private String normalizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return "Uncategorized";
        }
        return category.trim();
    }
}
