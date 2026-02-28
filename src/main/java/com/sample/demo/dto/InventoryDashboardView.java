package com.sample.demo.dto;

import java.util.List;

public class InventoryDashboardView {
    private final int totalSkus;
    private final int totalUnits;
    private final int lowStockSkus;
    private final int outOfStockSkus;
    private final int itemsNeedingAction;
    private final List<StatusBreakdown> statusBreakdown;
    private final List<CategorySummary> categorySummaries;
    private final List<DailyTallyRow> dailyTally;
    private final List<ItemSnapshot> tallyReport;

    public InventoryDashboardView(
        int totalSkus,
        int totalUnits,
        int lowStockSkus,
        int outOfStockSkus,
        int itemsNeedingAction,
        List<StatusBreakdown> statusBreakdown,
        List<CategorySummary> categorySummaries,
        List<DailyTallyRow> dailyTally,
        List<ItemSnapshot> tallyReport
    ) {
        this.totalSkus = totalSkus;
        this.totalUnits = totalUnits;
        this.lowStockSkus = lowStockSkus;
        this.outOfStockSkus = outOfStockSkus;
        this.itemsNeedingAction = itemsNeedingAction;
        this.statusBreakdown = statusBreakdown;
        this.categorySummaries = categorySummaries;
        this.dailyTally = dailyTally;
        this.tallyReport = tallyReport;
    }

    public int getTotalSkus() {
        return totalSkus;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public int getLowStockSkus() {
        return lowStockSkus;
    }

    public int getOutOfStockSkus() {
        return outOfStockSkus;
    }

    public int getItemsNeedingAction() {
        return itemsNeedingAction;
    }

    public List<StatusBreakdown> getStatusBreakdown() {
        return statusBreakdown;
    }

    public List<CategorySummary> getCategorySummaries() {
        return categorySummaries;
    }

    public List<DailyTallyRow> getDailyTally() {
        return dailyTally;
    }

    public List<ItemSnapshot> getTallyReport() {
        return tallyReport;
    }

    public static class StatusBreakdown {
        private final String label;
        private final long count;
        private final double percentage;

        public StatusBreakdown(String label, long count, double percentage) {
            this.label = label;
            this.count = count;
            this.percentage = percentage;
        }

        public String getLabel() {
            return label;
        }

        public long getCount() {
            return count;
        }

        public double getPercentage() {
            return percentage;
        }
    }

    public static class CategorySummary {
        private final String category;
        private final int skuCount;
        private final int totalUnits;
        private final int actionableSkus;
        private final int criticalSkus;

        public CategorySummary(String category, int skuCount, int totalUnits, int actionableSkus, int criticalSkus) {
            this.category = category;
            this.skuCount = skuCount;
            this.totalUnits = totalUnits;
            this.actionableSkus = actionableSkus;
            this.criticalSkus = criticalSkus;
        }

        public String getCategory() {
            return category;
        }

        public int getSkuCount() {
            return skuCount;
        }

        public int getTotalUnits() {
            return totalUnits;
        }

        public int getActionableSkus() {
            return actionableSkus;
        }

        public int getCriticalSkus() {
            return criticalSkus;
        }
    }

    public static class DailyTallyRow {
        private final String itemName;
        private final String statusLabel;
        private final String location;
        private final int stock;
        private final int reorderLevel;
        private final int variance;

        public DailyTallyRow(String itemName, String statusLabel, String location, int stock, int reorderLevel, int variance) {
            this.itemName = itemName;
            this.statusLabel = statusLabel;
            this.location = location;
            this.stock = stock;
            this.reorderLevel = reorderLevel;
            this.variance = variance;
        }

        public String getItemName() {
            return itemName;
        }

        public String getStatusLabel() {
            return statusLabel;
        }

        public String getLocation() {
            return location;
        }

        public int getStock() {
            return stock;
        }

        public int getReorderLevel() {
            return reorderLevel;
        }

        public int getVariance() {
            return variance;
        }
    }

    public static class ItemSnapshot {
        private final String itemName;
        private final String category;
        private final String statusLabel;
        private final String location;
        private final String lastTallyDate;
        private final int stock;
        private final int reorderLevel;
        private final int variance;

        public ItemSnapshot(String itemName, String category, String statusLabel, String location, String lastTallyDate, int stock, int reorderLevel, int variance) {
            this.itemName = itemName;
            this.category = category;
            this.statusLabel = statusLabel;
            this.location = location;
            this.lastTallyDate = lastTallyDate;
            this.stock = stock;
            this.reorderLevel = reorderLevel;
            this.variance = variance;
        }

        public String getItemName() {
            return itemName;
        }

        public String getCategory() {
            return category;
        }

        public String getStatusLabel() {
            return statusLabel;
        }

        public String getLocation() {
            return location;
        }

        public String getLastTallyDate() {
            return lastTallyDate;
        }

        public int getStock() {
            return stock;
        }

        public int getReorderLevel() {
            return reorderLevel;
        }

        public int getVariance() {
            return variance;
        }
    }
}
