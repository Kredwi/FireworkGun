package ru.kredwi.fireworkgun.config;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class Config {
    private final int version;
    private final double minLaunchSpeed;
    private final double speedPerLightLevel;
    private final int cooldown;
    private final String itemName;
}
