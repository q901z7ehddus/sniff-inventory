package com.sniff.inventory.domain;

public enum TransactionType {
    IN("입고"), OUT("출고");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
