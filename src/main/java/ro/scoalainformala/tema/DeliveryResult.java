package ro.scoalainformala.tema;

import lombok.Getter;

@Getter
public class DeliveryResult {
    private final long totalPackagesValue;
    private final long totalRevenue;

    public DeliveryResult(long totalPackagesValue, long totalRevenue) {
        this.totalPackagesValue = totalPackagesValue;
        this.totalRevenue = totalRevenue;
    }

}