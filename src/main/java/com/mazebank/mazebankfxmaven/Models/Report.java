package com.mazebank.mazebankfxmaven.Models;

import java.time.LocalDate;

public class Report {
    private final int id;
    private final String client;
    private final String type;
    private final String subject;
    private final String description;
    private final LocalDate date;
    private final boolean resolved;

    public Report(int id, String client, String type, String subject, String description, LocalDate date, boolean resolved) {
        this.id = id;
        this.client = client;
        this.type = type;
        this.subject = subject;
        this.description = description;
        this.date = date;
        this.resolved = resolved;
    }

    public int getId() { return id; }
    public String getClient() { return client; }
    public String getType() { return type; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public boolean isResolved() { return resolved; }
}
