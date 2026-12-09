package io.github.lucianowayand.eyesoficeandfire;

import net.minecraftforge.common.ForgeConfigSpec;

public final class EyesOfIceAndFireConfig {
    public static final int MINIMUM_DRAGON_STAGE = 1;
    public static final int MAXIMUM_DRAGON_STAGE = 5;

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

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private EyesOfIceAndFireConfig() {
    }
}
