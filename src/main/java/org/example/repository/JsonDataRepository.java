package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.DataRecord;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class JsonDataRepository {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final File dataFile;

    public JsonDataRepository(String dataFilePath) {
        this.dataFile = new File(dataFilePath);
    }

    public List<DataRecord> loadAll() {
        if (!dataFile.exists()) {
            return Collections.emptyList();
        }
        try {
            return MAPPER.readValue(dataFile, new TypeReference<List<DataRecord>>() {});
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public void save(List<DataRecord> records) throws IOException {
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(dataFile, records);
    }
}
