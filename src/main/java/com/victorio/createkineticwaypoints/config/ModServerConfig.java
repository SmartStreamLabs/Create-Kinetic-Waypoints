package com.victorio.createkineticwaypoints.config;

import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ModServerConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue minimumRPM;
    public static final ModConfigSpec.DoubleValue stressImpact;
    public static final ModConfigSpec.DoubleValue chargePerTickAt64RPM;
    public static final ModConfigSpec.IntValue maximumChargeRPM;
    public static final ModConfigSpec.IntValue maximumTransitCharge;

    public static final ModConfigSpec.IntValue baseSameDimensionCost;
    public static final ModConfigSpec.DoubleValue costPerBlock;
    public static final ModConfigSpec.IntValue baseCrossDimensionCost;
    public static final ModConfigSpec.BooleanValue enableCrossDimensionTravel;
    public static final ModConfigSpec.IntValue maximumTravelDistance;
    public static final ModConfigSpec.IntValue minimumTravelCost;
    public static final ModConfigSpec.IntValue maximumTravelCost;

    public static final ModConfigSpec.IntValue warmupTicks;
    public static final ModConfigSpec.IntValue cooldownTicks;
    public static final ModConfigSpec.BooleanValue movementCancelsWarmup;
    public static final ModConfigSpec.DoubleValue movementTolerance;
    public static final ModConfigSpec.BooleanValue damageCancelsWarmup;
    public static final ModConfigSpec.BooleanValue recentCombatPreventsTravel;
    public static final ModConfigSpec.IntValue combatTimeoutTicks;
    public static final ModConfigSpec.IntValue safeLandingSearchRadius;
    public static final ModConfigSpec.IntValue temporaryChunkTicketTicks;

    public static final ModConfigSpec.EnumValue<WaypointVisibility> defaultVisibility;
    public static final ModConfigSpec.BooleanValue allowSurvivalGlobalWaypoints;
    public static final ModConfigSpec.BooleanValue requireDestinationPower;
    public static final ModConfigSpec.BooleanValue preserveDiscoveriesAfterDeath;
    public static final ModConfigSpec.IntValue maximumWaypointNameLength;
    public static final ModConfigSpec.IntValue maximumPersonalWaypoints;
    public static final ModConfigSpec.IntValue maximumGlobalWaypoints;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("kinetics");
        minimumRPM = builder.comment("Minimum absolute Create RPM required before Transit Charge can build.")
                .defineInRange("minimumRPM", 32, 0, 1024);
        stressImpact = builder.comment("Real Create stress impact of the Kinetic Waypoint, in SU per RPM.")
                .defineInRange("stressImpact", 16.0, 0.0, 1024.0);
        chargePerTickAt64RPM = builder.comment("Transit Charge generated per tick at 64 RPM.")
                .defineInRange("chargePerTickAt64RPM", 5.0, 0.0, 1000.0);
        maximumChargeRPM = builder.comment("Maximum absolute RPM used for Transit Charge generation.")
                .defineInRange("maximumChargeRPM", 256, 1, 4096);
        maximumTransitCharge = builder.comment("Maximum stored Transit Charge in TC.")
                .defineInRange("maximumTransitCharge", 5000, 1, 1_000_000);
        builder.pop();

        builder.push("travelCost");
        baseSameDimensionCost = builder.comment("Base same-dimension travel cost in TC.")
                .defineInRange("baseSameDimensionCost", 100, 0, 1_000_000);
        costPerBlock = builder.comment("Additional same-dimension travel cost in TC per block.")
                .defineInRange("costPerBlock", 0.75, 0.0, 10_000.0);
        baseCrossDimensionCost = builder.comment("Base cross-dimension travel cost in TC.")
                .defineInRange("baseCrossDimensionCost", 750, 0, 1_000_000);
        enableCrossDimensionTravel = builder.comment("Allow travel between dimensions.")
                .define("enableCrossDimensionTravel", true);
        maximumTravelDistance = builder.comment("Maximum same-dimension travel distance in blocks. 0 means unlimited.")
                .defineInRange("maximumTravelDistance", 0, 0, 30_000_000);
        minimumTravelCost = builder.comment("Minimum final travel cost in TC.")
                .defineInRange("minimumTravelCost", 0, 0, 1_000_000);
        maximumTravelCost = builder.comment("Maximum final travel cost in TC. 0 means unlimited.")
                .defineInRange("maximumTravelCost", 0, 0, 1_000_000);
        builder.pop();

        builder.push("teleport");
        warmupTicks = builder.comment("Warmup ticks before travel. The first implementation validates immediately when this is 0.")
                .defineInRange("warmupTicks", 0, 0, 20 * 60);
        cooldownTicks = builder.comment("Cooldown after successful travel.")
                .defineInRange("cooldownTicks", 100, 0, 20 * 60);
        movementCancelsWarmup = builder.define("movementCancelsWarmup", true);
        movementTolerance = builder.defineInRange("movementTolerance", 0.35, 0.0, 16.0);
        damageCancelsWarmup = builder.define("damageCancelsWarmup", true);
        recentCombatPreventsTravel = builder.define("recentCombatPreventsTravel", false);
        combatTimeoutTicks = builder.defineInRange("combatTimeoutTicks", 20 * 10, 0, 20 * 300);
        safeLandingSearchRadius = builder.comment("Bounded radius used to find a safe arrival position near the destination waypoint.")
                .defineInRange("safeLandingSearchRadius", 4, 1, 16);
        temporaryChunkTicketTicks = builder.comment("Reserved for temporary destination loading; this build synchronously loads only the destination chunk for validation.")
                .defineInRange("temporaryChunkTicketTicks", 100, 1, 20 * 60);
        builder.pop();

        builder.push("network");
        defaultVisibility = builder.comment("Default visibility for newly placed waypoints.")
                .defineEnum("defaultVisibility", WaypointVisibility.PERSONAL);
        allowSurvivalGlobalWaypoints = builder.define("allowSurvivalGlobalWaypoints", false);
        requireDestinationPower = builder.define("requireDestinationPower", false);
        preserveDiscoveriesAfterDeath = builder.define("preserveDiscoveriesAfterDeath", true);
        maximumWaypointNameLength = builder.defineInRange("maximumWaypointNameLength", 32, 1, 80);
        maximumPersonalWaypoints = builder.defineInRange("maximumPersonalWaypoints", 256, 1, 10_000);
        maximumGlobalWaypoints = builder.defineInRange("maximumGlobalWaypoints", 128, 0, 10_000);
        builder.pop();

        SPEC = builder.build();
    }

    private ModServerConfig() {
    }
}
