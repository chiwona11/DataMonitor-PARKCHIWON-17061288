package org.example.service;

import org.example.model.DataRecord;
import org.example.repository.JsonDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataMonitorServiceTest {

    @TempDir
    Path tempDir;

    private DataMonitorService service;
    private JsonDataRepository repository;

    @BeforeEach
    void setUp() throws IOException {
        Path file = tempDir.resolve("data.json");
        repository = new JsonDataRepository(file.toString());
        repository.save(List.of(
                new DataRecord("001", "sensor-A", 42.5, "ACTIVE", "2026-06-12T09:00:00"),
                new DataRecord("002", "sensor-B", 87.3, "ACTIVE", "2026-06-12T09:01:00"),
                new DataRecord("003", "sensor-C", 0.0,  "INACTIVE", "2026-06-12T08:55:00"),
                new DataRecord("004", "sensor-D", -1.0, "ERROR",  "2026-06-12T09:02:30")
        ));
        service = new DataMonitorService(repository);
    }

    @Test
    @DisplayName("getAll() 은 전체 레코드를 반환한다")
    void getAll_returnsAllRecords() {
        List<DataRecord> all = service.getAll();
        assertEquals(4, all.size());
    }

    @Test
    @DisplayName("filterByStatus(ACTIVE) 는 ACTIVE 레코드만 반환한다")
    void filterByStatus_active_returnsOnlyActive() {
        List<DataRecord> actives = service.filterByStatus("ACTIVE");
        assertEquals(2, actives.size());
        assertTrue(actives.stream().allMatch(r -> r.getStatus().equals("ACTIVE")));
    }

    @Test
    @DisplayName("filterByStatus 는 대소문자를 구분하지 않는다")
    void filterByStatus_caseInsensitive() {
        List<DataRecord> result = service.filterByStatus("active");
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("filterByStatus 결과가 없으면 빈 리스트를 반환한다")
    void filterByStatus_noMatch_returnsEmpty() {
        List<DataRecord> result = service.filterByStatus("UNKNOWN");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getStatusSummary() 는 status별 개수를 집계한다")
    void getStatusSummary_correctCounts() {
        Map<String, Long> summary = service.getStatusSummary();
        assertEquals(2L, summary.get("ACTIVE"));
        assertEquals(1L, summary.get("INACTIVE"));
        assertEquals(1L, summary.get("ERROR"));
    }

    @Test
    @DisplayName("findById() 는 존재하는 ID의 레코드를 반환한다")
    void findById_existingId_returnsRecord() {
        Optional<DataRecord> result = service.findById("003");
        assertTrue(result.isPresent());
        assertEquals("sensor-C", result.get().getName());
    }

    @Test
    @DisplayName("findById() 는 존재하지 않는 ID에 대해 빈 Optional을 반환한다")
    void findById_nonExistingId_returnsEmpty() {
        Optional<DataRecord> result = service.findById("999");
        assertTrue(result.isEmpty());
    }
}
