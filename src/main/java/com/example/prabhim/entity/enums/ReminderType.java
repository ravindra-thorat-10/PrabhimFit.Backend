package com.example.prabhim.entity.enums;

public enum ReminderType {
    SEVEN_DAY(7),
    ONE_DAY(1);

    private final int daysBeforeExpiry;

    ReminderType(int daysBeforeExpiry) {
        this.daysBeforeExpiry = daysBeforeExpiry;
    }

    public int getDaysBeforeExpiry() {
        return daysBeforeExpiry;
    }
}
