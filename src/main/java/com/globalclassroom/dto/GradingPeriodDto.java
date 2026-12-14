package com.globalclassroom.dto;

public class GradingPeriodDto {

    private Integer id;
    private String periodName;
    private String status;
    private boolean open;
    private String startDate;
    private String endDate;
    private String dateRangeDisplay;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPeriodName() {
        return periodName;
    }

    public void setPeriodName(String periodName) {
        this.periodName = periodName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getDateRangeDisplay() {
        return dateRangeDisplay;
    }

    public void setDateRangeDisplay(String dateRangeDisplay) {
        this.dateRangeDisplay = dateRangeDisplay;
    }
}
