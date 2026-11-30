package com.example.incidenttracker;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class IncidentService {

    private final Map<Long, Incident> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final MeterRegistry registry;

    public IncidentService(MeterRegistry registry) {
        this.registry = registry;

        Gauge.builder("incidents_open", store,
                        s -> s.values().stream()
                                .filter(i -> i.status() != Incident.Status.RESOLVED)
                                .count())
                .description("Nombre d'incidents non resolus")
                .register(registry);

        create("Tentative de brute force SSH",
                "Plusieurs echecs d'authentification detectes sur le serveur Ubuntu.",
                Incident.Severity.HIGH);
        create("Certificat TLS bientot expire",
                "Le certificat du portail interne expire dans 10 jours.",
                Incident.Severity.MEDIUM);
        create("Scan de ports depuis une IP externe",
                "Le pare-feu a journalise un scan de ports sur le reseau DMZ.",
                Incident.Severity.LOW);
    }

    public List<Incident> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparingLong(Incident::id))
                .toList();
    }

    public Optional<Incident> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Incident create(String title, String description, Incident.Severity severity) {
        long id = sequence.incrementAndGet();
        Incident incident = new Incident(id, title, description, severity,
                Incident.Status.OPEN, Instant.now().toString());
        store.put(id, incident);
        registry.counter("incidents_created_total", "severity", severity.name()).increment();
        return incident;
    }

    public Optional<Incident> updateStatus(long id, Incident.Status status) {
        return Optional.ofNullable(store.computeIfPresent(id, (key, value) -> value.withStatus(status)));
    }

    public boolean delete(long id) {
        return store.remove(id) != null;
    }

    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", store.size());
        result.put("open", store.values().stream()
                .filter(i -> i.status() != Incident.Status.RESOLVED)
                .count());

        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (Incident.Severity severity : Incident.Severity.values()) {
            bySeverity.put(severity.name(), store.values().stream()
                    .filter(i -> i.severity() == severity)
                    .count());
        }
        result.put("bySeverity", bySeverity);
        return result;
    }
}
