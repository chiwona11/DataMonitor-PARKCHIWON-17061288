package org.example.service;

import org.example.model.DataRecord;
import org.example.repository.JsonDataRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataMonitorService {

    private final JsonDataRepository repository;

    public DataMonitorService(JsonDataRepository repository) {
        this.repository = repository;
    }

    public List<DataRecord> getAll() {
        return repository.loadAll();
    }

    public List<DataRecord> filterByStatus(String status) {
        return repository.loadAll().stream()
                .filter(r -> r.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public Map<String, Long> getStatusSummary() {
        return repository.loadAll().stream()
                .collect(Collectors.groupingBy(DataRecord::getStatus, Collectors.counting()));
    }

    public Optional<DataRecord> findById(String id) {
        return repository.loadAll().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }
}
