package com.janseva.dto;

public class IssueOutcome {

    public enum Status {
        SUCCESS,
        ALREADY_COLLECTED,
        NOT_ELIGIBLE,
        INSUFFICIENT_STOCK,
        ERROR
    }

    private final Status status;
    private final String message;
    private final Integer transactionId;

    public IssueOutcome(Status status, String message) {
        this(status, message, null);
    }

    public IssueOutcome(Status status, String message, Integer transactionId) {
        this.status = status;
        this.message = message;
        this.transactionId = transactionId;
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Integer getTransactionId() {
        return transactionId;
    }
}
