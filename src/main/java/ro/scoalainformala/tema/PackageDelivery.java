package ro.scoalainformala.tema;

import lombok.Getter;

import java.time.LocalDate;
import java.util.Objects;

@Getter
public class PackageDelivery {
    private final String location;
    private final int distanceKm;
    private final int value;
    private final LocalDate deliveryDate;

    public PackageDelivery(String location, int distanceKm, int value, LocalDate deliveryDate) {
        this.location = Objects.requireNonNull(location, "location must not be null");
        this.distanceKm = distanceKm;
        this.value = value;
        this.deliveryDate = Objects.requireNonNull(deliveryDate, "deliveryDate must not be null");
    }

    @Override
    public String toString() {
        return "PackageDelivery{" +
                "location='" + location + '\'' +
                ", distanceKm=" + distanceKm +
                ", value=" + value +
                ", deliveryDate=" + deliveryDate +
                '}';
    }
}