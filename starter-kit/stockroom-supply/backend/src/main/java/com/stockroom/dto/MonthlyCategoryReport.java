package com.stockroom.dto;

import com.stockroom.model.MaterialCategory;

public class MonthlyCategoryReport {
  private MaterialCategory category;
  private long requestCount;
  private long totalQuantity;
  private long totalAmount;

  public MonthlyCategoryReport(
      MaterialCategory category, long requestCount, long totalQuantity, long totalAmount) {
    this.category = category;
    this.requestCount = requestCount;
    this.totalQuantity = totalQuantity;
    this.totalAmount = totalAmount;
  }

  public MaterialCategory getCategory() { return category; }
  public long getRequestCount() { return requestCount; }
  public long getTotalQuantity() { return totalQuantity; }
  public long getTotalAmount() { return totalAmount; }
}
