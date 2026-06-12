package org.example.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DataRecord {

    private final String id;
    private final String name;
    private final double value;
    private final String status;
    private final String timestamp;

    @JsonCreator
    public DataRecord(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("value") double value,
            @JsonProperty("status") String status,
            @JsonProperty("timestamp") String timestamp) {
        this.id = id;
        this.name = name;
        this.value = value;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getValue() { return value; }
    public String getStatus() { return status; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "DataRecord{id='" + id + "', name='" + name + "', value=" + value
                + ", status='" + status + "', timestamp='" + timestamp + "'}";
    }
}
