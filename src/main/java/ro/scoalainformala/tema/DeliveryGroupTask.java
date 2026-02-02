package ro.scoalainformala.tema;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

public class DeliveryGroupTask implements Runnable {

    private final String location;
    private final LocalDate date;
    private final int distanceKm;
    private final int packagesCount;
    private final long groupPackagesValue;
    private final long groupRevenue;
    private final Sleeper sleeper;
    private final PrintStream out;

    public DeliveryGroupTask(String location,
                             LocalDate date,
                             int distanceKm,
                             int packagesCount,
                             long groupPackagesValue,
                             long groupRevenue,
                             Sleeper sleeper,
                             PrintStream out) {
        this.location = location;
        this.date = date;
        this.distanceKm = distanceKm;
        this.packagesCount = packagesCount;
        this.groupPackagesValue = groupPackagesValue;
        this.groupRevenue = groupRevenue;
        this.sleeper = sleeper;
        this.out = out;
    }

    public static DeliveryGroupTask fromGroup(DeliveryKey key,
                                              List<PackageDelivery> deliveries,
                                              Sleeper sleeper,
                                              PrintStream out) {
        int distance = deliveries.get(0).getDistanceKm();
        int count = deliveries.size();

        long valueSum = deliveries.stream().mapToLong(PackageDelivery::getValue).sum();

        long revenue = (long) distance * count;

        return new DeliveryGroupTask(
                key.getLocation(),
                key.getDate(),
                distance,
                count,
                valueSum,
                revenue,
                sleeper,
                out
        );
    }

    @Override
    public void run() {
        out.println("[Delivering for <" + location + "> and date <" + date + "> in <" + distanceKm + " seconds>]");
        out.println("-------------------------------------------------------------");

        sleeper.sleepSeconds(distanceKm);

        out.println("DONE: " + location + " " + date +
                " | packages=" + packagesCount +
                " | groupValue=" + groupPackagesValue +
                " | groupRevenue=" + groupRevenue);
        out.println("-------------------------------------------------------------------------------");
    }
}