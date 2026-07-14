package com.victorio.createkineticwaypoints.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ModClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue idleParticles;
    public static final ModConfigSpec.BooleanValue warmupParticles;
    public static final ModConfigSpec.BooleanValue arrivalParticles;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("visual");
        idleParticles = builder.define("idleParticles", true);
        warmupParticles = builder.define("warmupParticles", true);
        arrivalParticles = builder.define("arrivalParticles", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ModClientConfig() {
    }
}
