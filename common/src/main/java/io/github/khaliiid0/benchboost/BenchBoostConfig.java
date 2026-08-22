package io.github.khaliiid0.benchboost;

import net.minecraftforge.common.ForgeConfigSpec;

public final class BenchBoostConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue GRID_UPDATE_INTERVAL = BUILDER
        .comment(
            "Server ticks between crafting-grid recipe updates.",
            "Duplicate changes to the same grid are coalesced; 1 gives vanilla-like responsiveness."
        )
        .defineInRange("gridUpdateInterval", 1, 1, 20);

    public static final ForgeConfigSpec.BooleanValue LOG_RECIPE_ERRORS = BUILDER
        .comment("Log full stack traces when a third-party recipe throws while BenchBoost processes it.")
        .define("logRecipeErrors", false);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private BenchBoostConfig() {}

    public static int gridUpdateInterval() {
        return GRID_UPDATE_INTERVAL.get();
    }

    public static boolean logRecipeErrors() {
        return LOG_RECIPE_ERRORS.get();
    }
}
