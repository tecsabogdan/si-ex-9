package ro.scoalainformala.tema;


import java.util.List;

public class Main {
    public static void main(String[] args) {
        LogisticsService service = new LogisticsService();

        List<PackageDelivery> deliveries = service.loadFromClasspath("deliveries.txt");

        service.deliverAll(deliveries, new ThreadSleeper(), System.out);
    }
}