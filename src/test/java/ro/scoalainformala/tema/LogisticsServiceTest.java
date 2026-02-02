package ro.scoalainformala.tema;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class LogisticsServiceTest {

    @Test
    void loadFromClassPath_shouldLoadAllLines() {
        LogisticsService service = new LogisticsService();

        List<PackageDelivery> deliveries = service.loadFromClasspath("deliveries.txt");

        assertFalse(deliveries.isEmpty());
        assertTrue(deliveries.size() >= 20);

        PackageDelivery first = deliveries.get(0);
        assertNotNull(first.getLocation());
        assertTrue(first.getDistanceKm() > 0);
        assertTrue(first.getValue() > 0);
        assertNotNull(first.getDeliveryDate());
    }

    @Test
    void deliverAll_shouldComputeTotalsCorrectly() {
        LogisticsService service = new LogisticsService();
        List<PackageDelivery> deliveries = service.loadFromClasspath("deliveries.txt");

        long expectedTotalValue = deliveries.stream().mapToLong(PackageDelivery::getValue).sum();

        Map<DeliveryKey, List<PackageDelivery>> groups = deliveries.stream()
                .collect(Collectors.groupingBy(d -> new DeliveryKey(d.getLocation(), d.getDeliveryDate())));

        long expectedRevenue = groups.values().stream()
                .mapToLong(list -> (long) list.get(0).getDistanceKm() * list.size())
                .sum();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos);

        DeliveryResult result = service.deliverAll(deliveries, new NoOpSleeper(), out);

        assertEquals(expectedTotalValue, result.getTotalPackagesValue());
        assertEquals(expectedRevenue, result.getTotalRevenue());

        String console = baos.toString();

        assertTrue(console.contains("RESULT:"));
        assertTrue(console.contains("Total value of delivered packages: " + expectedTotalValue));
        assertTrue(console.contains("Total value of total revenue: " + expectedRevenue));

        long deliveringLines = console.lines()
                .filter(l -> l.startsWith("[Delivering for <"))
                .count();

        assertEquals(groups.size(), deliveringLines);
    }
}