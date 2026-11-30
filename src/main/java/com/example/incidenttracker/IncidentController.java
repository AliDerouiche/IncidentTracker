package com.example.incidenttracker;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private static final int TITLE_MIN = 3;
    private static final int TITLE_MAX = 100;
    private static final int DESCRIPTION_MAX = 500;
    private static final String NOT_FOUND = "Incident introuvable";

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incident> list() {
        return service.findAll();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return service.stats();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> get(@PathVariable long id) {
        return service.findById(id)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody IncidentRequest request) {
        String title = request.title() == null ? "" : request.title().trim();
        String description = request.description() == null ? "" : request.description().trim();

        if (title.length() < TITLE_MIN || title.length() > TITLE_MAX) {
            return error(HttpStatus.BAD_REQUEST,
                    "Le titre doit contenir entre " + TITLE_MIN + " et " + TITLE_MAX + " caracteres");
        }
        if (description.length() > DESCRIPTION_MAX) {
            return error(HttpStatus.BAD_REQUEST,
                    "La description ne doit pas depasser " + DESCRIPTION_MAX + " caracteres");
        }
        Optional<Incident.Severity> severity = parse(Incident.Severity.class, request.severity());
        if (severity.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Severite invalide (LOW, MEDIUM, HIGH, CRITICAL)");
        }

        Incident created = service.create(title, description, severity.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Object> updateStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        Optional<Incident.Status> status = parse(Incident.Status.class, request.status());
        if (status.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Statut invalide (OPEN, IN_PROGRESS, RESOLVED)");
        }
        return service.updateStatus(id, status.get())
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable long id) {
        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return error(HttpStatus.NOT_FOUND, NOT_FOUND);
    }

    private static <E extends Enum<E>> Optional<E> parse(Class<E> type, String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private static ResponseEntity<Object> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
