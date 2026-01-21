package com.example.nbd_projekt.model;

public enum TaskPriority {
    LOW(1), MEDIUM(2), HIGH(3), URGENT(4);
    private final int code;

    TaskPriority(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
