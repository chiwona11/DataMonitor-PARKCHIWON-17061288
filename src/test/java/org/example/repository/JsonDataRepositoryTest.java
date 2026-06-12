package org.example.repository;

import org.example.model.DataRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonDataRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("정상 JSON 파일 로드 시 레코드 리스트를 반환한다")
    void loadAll_validFile_returnsRecords() throws IOException {
        String json = """
                [
                  {"id":"001","name":"sensor-A","value":42.5,"status":"ACTIVE","timestamp":"2026-06-12T09:00:00"}
                ]
                """;
        Path file = tempDir.resolve("data.json");
        Files.writeString(file, json);

        JsonDataRepository repo = new JsonDataRepository(file.toString());
        List<DataRecord> records = repo.loadAll();

        assertEquals(1, records.size());
        assertEquals("001", records.get(0).getId());
        assertEquals("sensor-A", records.get(0).getName());
        assertEquals(42.5, records.get(0).getValue());
        assertEquals("ACTIVE", records.get(0).getStatus());
    }

    @Test
    @DisplayName("파일이 없을 때 빈 리스트를 반환한다")
    void loadAll_missingFile_returnsEmptyList() {
        JsonDataRepository repo = new JsonDataRepository(tempDir.resolve("nonexistent.json").toString());
        List<DataRecord> records = repo.loadAll();

        assertTrue(records.isEmpty());
    }

    @Test
    @DisplayName("파싱 불가 파일일 때 빈 리스트를 반환한다")
    void loadAll_malformedJson_returnsEmptyList() throws IOException {
        Path file = tempDir.resolve("bad.json");
        Files.writeString(file, "{ not valid json [[[");

        JsonDataRepository repo = new JsonDataRepository(file.toString());
        List<DataRecord> records = repo.loadAll();

        assertTrue(records.isEmpty());
    }

    @Test
    @DisplayName("레코드 리스트를 저장하면 파일에 기록되고 다시 로드할 수 있다")
    void save_thenLoadAll_roundTrip() throws IOException {
        Path file = tempDir.resolve("data.json");
        JsonDataRepository repo = new JsonDataRepository(file.toString());

        DataRecord record = new DataRecord("099", "test-sensor", 1.0, "ACTIVE", "2026-06-12T10:00:00");
        repo.save(List.of(record));

        List<DataRecord> loaded = repo.loadAll();
        assertEquals(1, loaded.size());
        assertEquals("099", loaded.get(0).getId());
        assertEquals("test-sensor", loaded.get(0).getName());
    }

    @Test
    @DisplayName("빈 배열 JSON 파일 로드 시 빈 리스트를 반환한다")
    void loadAll_emptyArray_returnsEmptyList() throws IOException {
        Path file = tempDir.resolve("empty.json");
        Files.writeString(file, "[]");

        JsonDataRepository repo = new JsonDataRepository(file.toString());
        List<DataRecord> records = repo.loadAll();

        assertTrue(records.isEmpty());
    }
}
