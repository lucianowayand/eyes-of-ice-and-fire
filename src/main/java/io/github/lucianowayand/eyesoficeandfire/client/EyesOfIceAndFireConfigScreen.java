package io.github.lucianowayand.eyesoficeandfire.client;

import io.github.lucianowayand.eyesoficeandfire.EyesOfIceAndFireConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.vertex.PoseStack;

public final class EyesOfIceAndFireConfigScreen extends Screen {
    private final Screen parent;
    private int selectedStage;
    private int nestRumorRadius;
    private int nestScanMaxRadius;
    private boolean femalesOnly;
    private OptionsList optionsList;

    public EyesOfIceAndFireConfigScreen(Screen parent) {
        super(Component.translatable("eyesoficeandfire.configuration.title"));
        this.parent = parent;
        this.selectedStage = EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.get();
        this.nestRumorRadius = EyesOfIceAndFireConfig.NEST_RUMOR_RADIUS.get();
        this.nestScanMaxRadius = EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.get();
        this.femalesOnly = EyesOfIceAndFireConfig.FEMALES_ONLY.get();
    }

    @Override
    protected void init() {
        this.optionsList = new OptionsList(this.minecraft, this.width, this.height, 32, this.height - 32, 25);
        OptionInstance<Integer> minimumStageOption = new OptionInstance<>(
            "eyesoficeandfire.configuration.minimum_dragon_stage",
            OptionInstance.cachedConstantTooltip(
                Component.translatable("eyesoficeandfire.configuration.minimum_dragon_stage.description")
            ),
            (name, value) -> Component.translatable(
                "options.generic_value",
                name,
                Component.translatable("eyesoficeandfire.configuration.minimum_dragon_stage.value", value)
            ),
            new OptionInstance.IntRange(
                EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE,
                EyesOfIceAndFireConfig.MAXIMUM_DRAGON_STAGE
            ),
            this.selectedStage,
            value -> this.selectedStage = value
        );
        this.optionsList.addBig(minimumStageOption);
        OptionInstance<Integer> nestRumorRadiusOption = new OptionInstance<>(
            "eyesoficeandfire.configuration.nest_rumor_radius",
            OptionInstance.cachedConstantTooltip(
                Component.translatable("eyesoficeandfire.configuration.nest_rumor_radius.description")
            ),
            (name, value) -> Component.translatable(
                "options.generic_value",
                name,
                Component.translatable("eyesoficeandfire.configuration.nest_rumor_radius.value", value)
            ),
            new OptionInstance.IntRange(0, EyesOfIceAndFireConfig.MAXIMUM_NEST_RUMOR_RADIUS_BLOCKS),
            this.nestRumorRadius,
            value -> this.nestRumorRadius = value
        );
        this.optionsList.addBig(nestRumorRadiusOption);
        OptionInstance<Integer> nestScanMaxRadiusOption = new OptionInstance<>(
            "eyesoficeandfire.configuration.nest_scan_max_radius",
            OptionInstance.cachedConstantTooltip(
                Component.translatable("eyesoficeandfire.configuration.nest_scan_max_radius.description")
            ),
            (name, value) -> Component.translatable(
                "options.generic_value",
                name,
                Component.translatable("eyesoficeandfire.configuration.nest_scan_max_radius.value", value)
            ),
            new OptionInstance.IntRange(1, EyesOfIceAndFireConfig.MAXIMUM_NEST_SCAN_RADIUS_BLOCKS),
            this.nestScanMaxRadius,
            value -> this.nestScanMaxRadius = value
        );
        this.optionsList.addBig(nestScanMaxRadiusOption);
        OptionInstance<Boolean> femalesOnlyOption = OptionInstance.createBoolean(
            "eyesoficeandfire.configuration.females_only",
            OptionInstance.cachedConstantTooltip(
                Component.translatable("eyesoficeandfire.configuration.females_only.description")
            ),
            this.femalesOnly,
            value -> this.femalesOnly = value
        );
        this.optionsList.addBig(femalesOnlyOption);
        this.addWidget(this.optionsList);

        this.addRenderableWidget(new Button(
            this.width / 2 - 100,
            this.height - 27,
            200,
            20,
            Component.translatable("gui.done"),
            button -> this.saveAndClose()
        ));
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.optionsList.render(poseStack, mouseX, mouseY, partialTick);
        this.font.draw(poseStack, this.title, this.width / 2.0F - this.font.width(this.title) / 2.0F, 20, 0xFFFFFF);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    private void saveAndClose() {
        EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.set(this.selectedStage);
        EyesOfIceAndFireConfig.NEST_RUMOR_RADIUS.set(this.nestRumorRadius);
        EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.set(this.nestScanMaxRadius);
        EyesOfIceAndFireConfig.FEMALES_ONLY.set(this.femalesOnly);
        EyesOfIceAndFireConfig.SPEC.save();
        this.minecraft.setScreen(this.parent);
    }
}
