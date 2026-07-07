package dev.vorstu.dto;

import java.util.ArrayList;
import java.util.List;

public class RegistrationResponse {

    private int totalRows;
    private int successCount;
    private int failureCount;
    private List<String> errors = new ArrayList<>();

    public RegistrationResponse() {}

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getFailureCount() { return failureCount; }
    public void setFailureCount(int failureCount) { this.failureCount = failureCount; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    public void addError(String error) {
        this.errors.add(error);
        this.failureCount++;
    }

    public void incrementSuccess() {
        this.successCount++;
    }
}