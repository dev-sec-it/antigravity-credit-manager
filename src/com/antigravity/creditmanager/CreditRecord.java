package com.antigravity.creditmanager;

import java.time.LocalDateTime;

public class CreditRecord {
    private int id;
    private String email;
    private LocalDateTime dateTime;
    private LocalDateTime renewDateTime;

    public CreditRecord(int id, String email, LocalDateTime dateTime, LocalDateTime renewDateTime) {
        this.id = id;
        this.email = email;
        this.dateTime = dateTime;
        this.renewDateTime = renewDateTime;
    }

    public CreditRecord(String email, LocalDateTime dateTime, LocalDateTime renewDateTime) {
        this.email = email;
        this.dateTime = dateTime;
        this.renewDateTime = renewDateTime;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public LocalDateTime getDateTime() { return dateTime; }
    public LocalDateTime getRenewDateTime() { return renewDateTime; }
    public void setRenewDateTime(LocalDateTime renewDateTime) { this.renewDateTime = renewDateTime; }
}
