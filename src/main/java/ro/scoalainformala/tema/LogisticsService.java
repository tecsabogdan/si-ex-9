package ro.scoalainformala.tema;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class LogisticsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public List<PackageDelivery> loadFromClasspath(String resourceName) {
        InputStream is = LogisticsService.class.getClassLoader().getResourceAsStream(resourceName);
        if (is == null) {
            throw new IllegalArgumentException("Resource not found in classpath: " + resourceName);
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            List<PackageDelivery> result = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                String[] parts = trimmed.split(",");
                if (parts.length != 4) {
                    throw new IllegalArgumentException("Invalid line (expected 4 columns): " + trimmed);
                }

                String location = parts[0].trim();
                int distanceKm = Integer.parseInt(parts[1].trim());
                int value = Integer.parseInt(parts[2].trim());
                LocalDate date = LocalDate.parse(parts[3].trim(), DATE_FMT);

                result.add(new PackageDelivery(location, distanceKm, value, date));
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resource: " + resourceName, e);
        }
    }

    public DeliveryResult deliverAll(List<PackageDelivery> deliveries, Sleeper sleeper, PrintStream out) {
        Map<DeliveryKey, List<PackageDelivery>> groups = deliveries.stream()
                .collect(Collectors.groupingBy(d -> new DeliveryKey(d.getLocation(), d.getDeliveryDate())));

        long totalPackagesValue = deliveries.stream().mapToLong(PackageDelivery::getValue).sum();

        long totalRevenue = groups.values().stream()
                .mapToLong(list -> (long) list.get(0).getDistanceKm() * list.size())
                .sum();

        List<Thread> threads = new ArrayList<>();
        for (Map.Entry<DeliveryKey, List<PackageDelivery>> entry : groups.entrySet()) {
            DeliveryGroupTask task = DeliveryGroupTask.fromGroup(entry.getKey(), entry.getValue(), sleeper, out);
            Thread t = new Thread(task);
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        out.println("RESULT:");
        out.println("Total value of delivered packages: " + totalPackagesValue);
        out.println("Total value of total revenue: " + totalRevenue);

        return new DeliveryResult(totalPackagesValue, totalRevenue);
    }
}