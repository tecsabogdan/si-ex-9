package ro.scoalainformala.tema;

import lombok.Getter;

import java.time.LocalDate;
import java.util.Objects;

@Getter
public class DeliveryKey {
    private final String location;
    private final LocalDate date;

    public DeliveryKey(String location, LocalDate date) {
        this.location = Objects.requireNonNull(location, "location must not be null");
        this.date = Objects.requireNonNull(date, "date must not be null");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeliveryKey)) return false;
        DeliveryKey that = (DeliveryKey) o;
        return location.equals(that.location) && date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(location, date);
    }
}