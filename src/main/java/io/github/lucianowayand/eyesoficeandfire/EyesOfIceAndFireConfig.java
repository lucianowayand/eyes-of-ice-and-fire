package io.github.lucianowayand.eyesoficeandfire;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EyesOfIceAndFireConfig {
    public static final int MINIMUM_DRAGON_STAGE = 1;
    public static final int MAXIMUM_DRAGON_STAGE = 5;
    public static final int DEFAULT_NEST_RUMOR_RADIUS_BLOCKS = 576;
    public static final int MAXIMUM_NEST_RUMOR_RADIUS_BLOCKS = 4096;
    public static final int DEFAULT_NEST_SCAN_MAX_RADIUS_BLOCKS = 1000;
    public static final int MAXIMUM_NEST_SCAN_RADIUS_BLOCKS = 1000;

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue MINIMUM_DRAGON_STAGE_VALUE = BUILDER
        .comment(
            "The minimum Ice and Fire dragon stage that eyes can locate.",
            "Dragons at this stage or higher are eligible. Set to 1 to allow all stages."
        )
        .translation("eyesoficeandfire.configuration.minimum_dragon_stage")
        .defineInRange("minimumDragonStage", MINIMUM_DRAGON_STAGE, MINIMUM_DRAGON_STAGE, MAXIMUM_DRAGON_STAGE);

    public static final ForgeConfigSpec.BooleanValue FEMALES_ONLY = BUILDER
        .comment("If true, dragon eyes only locate female dragons.")
        .translation("eyesoficeandfire.configuration.females_only")
        .define("femalesOnly", false);

    public static final ForgeConfigSpec.IntValue NEST_RUMOR_RADIUS = BUILDER
        .comment("The maximum horizontal distance at which an eye can hint at a previously discovered dragon nest or roost. Set to 0 to disable rumors.")
        .translation("eyesoficeandfire.configuration.nest_rumor_radius")
        .defineInRange(
            "nestRumorRadius",
            DEFAULT_NEST_RUMOR_RADIUS_BLOCKS,
            0,
            MAXIMUM_NEST_RUMOR_RADIUS_BLOCKS
        );

    public static final ForgeConfigSpec.IntValue NEST_SCAN_MAX_RADIUS = BUILDER
        .comment("The maximum radius allowed for /eiof find-nests. Chunk generation is permanent and can be expensive.")
        .translation("eyesoficeandfire.configuration.nest_scan_max_radius")
        .defineInRange(
            "nestScanMaxRadius",
            DEFAULT_NEST_SCAN_MAX_RADIUS_BLOCKS,
            1,
            MAXIMUM_NEST_SCAN_RADIUS_BLOCKS
        );

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private EyesOfIceAndFireConfig() {
    }
}
