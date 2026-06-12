package org.example.ui;

import org.example.model.DataRecord;
import org.example.repository.JsonDataRepository;
import org.example.service.DataMonitorService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConsoleMonitorUI {

    private static final String DIVIDER = "+-----+------------+----------+----------+---------------------+";
    private static final String HEADER  = "| ID  | NAME       | VALUE    | STATUS   | TIMESTAMP           |";
    private static final DateTimeFormatter REFRESH_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DataMonitorService service;
    private final JsonDataRepository repository;
    private final Scanner scanner;

    public ConsoleMonitorUI(DataMonitorService service, JsonDataRepository repository) {
        this.service = service;
        this.repository = repository;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> printTable(service.getAll());
                case "2" -> handleFilterByStatus();
                case "3" -> handleFindById();
                case "4" -> printSummary(service.getStatusSummary());
                case "5" -> startAutoRefresh(3);
                case "6" -> {
                    System.out.println("종료합니다.");
                    return;
                }
                default -> System.out.println("[!] 올바른 번호를 입력하세요 (1~6).");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== Data Monitor =====");
        System.out.println("1. 전체 데이터 조회");
        System.out.println("2. 상태(Status)별 필터");
        System.out.println("3. ID로 단건 조회");
        System.out.println("4. 요약 통계 (Status별 개수)");
        System.out.println("5. 자동 새로고침 시작 (3초 간격)");
        System.out.println("6. 종료");
        System.out.print("선택 > ");
    }

    private void handleFilterByStatus() {
        System.out.print("Status 입력 (ACTIVE / INACTIVE / ERROR) > ");
        String status = scanner.nextLine().trim();
        List<DataRecord> result = service.filterByStatus(status);
        if (result.isEmpty()) {
            System.out.println("해당 Status의 레코드가 없습니다: " + status);
        } else {
            printTable(result);
        }
    }

    private void handleFindById() {
        System.out.print("ID 입력 > ");
        String id = scanner.nextLine().trim();
        Optional<DataRecord> result = service.findById(id);
        if (result.isPresent()) {
            printTable(List.of(result.get()));
        } else {
            System.out.println("해당 ID의 레코드를 찾을 수 없습니다: " + id);
        }
    }

    public void startAutoRefresh(int intervalSeconds) {
        AtomicBoolean running = new AtomicBoolean(true);

        Thread inputThread = new Thread(() -> {
            Scanner sc = new Scanner(System.in);
            while (running.get()) {
                if (sc.hasNextLine() && "q".equalsIgnoreCase(sc.nextLine().trim())) {
                    running.set(false);
                }
            }
        });
        inputThread.setDaemon(true);
        inputThread.start();

        System.out.println("자동 새로고침 시작 (" + intervalSeconds + "초 간격). 'q' + Enter로 중단.");

        while (running.get()) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("갱신 시각: " + LocalDateTime.now().format(REFRESH_FMT));
            printTable(repository.loadAll());

            try {
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("자동 새로고침 중단.");
    }

    public void printTable(List<DataRecord> records) {
        System.out.println(DIVIDER);
        System.out.println(HEADER);
        System.out.println(DIVIDER);
        if (records.isEmpty()) {
            System.out.println("| (데이터 없음)                                           |");
        } else {
            for (DataRecord r : records) {
                System.out.printf("| %-3s | %-10s | %8.2f | %-8s | %-19s |%n",
                        r.getId(), r.getName(), r.getValue(), r.getStatus(), r.getTimestamp());
            }
        }
        System.out.println(DIVIDER);
        System.out.println("총 " + records.size() + "건");
    }

    private void printSummary(Map<String, Long> summary) {
        System.out.println("\n--- Status 요약 ---");
        if (summary.isEmpty()) {
            System.out.println("(데이터 없음)");
            return;
        }
        summary.forEach((status, count) ->
                System.out.printf("  %-10s : %d건%n", status, count));
        long total = summary.values().stream().mapToLong(Long::longValue).sum();
        System.out.println("  " + "-".repeat(20));
        System.out.printf("  %-10s : %d건%n", "합계", total);
    }
}
