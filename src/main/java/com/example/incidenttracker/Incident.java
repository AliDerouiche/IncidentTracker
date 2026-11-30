package com.example.incidenttracker;

public record Incident(
        long id,
        String title,
        String description,
        Severity severity,
        Status status,
        String createdAt) {

    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }

    public enum Status { OPEN, IN_PROGRESS, RESOLVED }

    public Incident withStatus(Status newStatus) {
        return new Incident(id, title, description, severity, newStatus, createdAt);
    }
}
