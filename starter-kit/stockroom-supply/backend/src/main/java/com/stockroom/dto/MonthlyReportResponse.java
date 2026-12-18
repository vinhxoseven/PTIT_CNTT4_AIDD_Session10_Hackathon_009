package com.stockroom.dto;

import java.util.List;

public class MonthlyReportResponse {
  private String month;
  private List<MonthlyCategoryReport> categories;
  private long totalRequests;
  private long totalAmount;

  public MonthlyReportResponse(
      String month, List<MonthlyCategoryReport> categories, long totalRequests, long totalAmount) {
    this.month = month;
    this.categories = categories;
    this.totalRequests = totalRequests;
    this.totalAmount = totalAmount;
  }

  public String getMonth() { return month; }
  public List<MonthlyCategoryReport> getCategories() { return categories; }
  public long getTotalRequests() { return totalRequests; }
  public long getTotalAmount() { return totalAmount; }
}
