package org.example;

import org.example.repository.JsonDataRepository;
import org.example.service.DataMonitorService;
import org.example.ui.ConsoleMonitorUI;

public class MonitorApp {

    public static void main(String[] args) {
        String dataFilePath = args.length > 0 ? args[0] : "src/main/resources/data.json";

        JsonDataRepository repository = new JsonDataRepository(dataFilePath);
        DataMonitorService service = new DataMonitorService(repository);
        ConsoleMonitorUI ui = new ConsoleMonitorUI(service, repository);

        ui.run();
    }
}
