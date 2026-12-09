package io.github.lucianowayand.eyesoficeandfire.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lucianowayand.eyesoficeandfire.EyesOfIceAndFireConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public final class EyesOfIceAndFireConfigScreen extends Screen {
    private final Screen parent;
    private EditBox minimumStageField;
    private EditBox nestRumorRadiusField;
    private EditBox nestScanMaxRadiusField;
    private Component errorMessage;
    private boolean femalesOnly;

    public EyesOfIceAndFireConfigScreen(Screen parent) {
        super(new TranslatableComponent("eyesoficeandfire.configuration.title"));
        this.parent = parent;
        this.femalesOnly = EyesOfIceAndFireConfig.FEMALES_ONLY.get();
    }

    @Override
    protected void init() {
        int fieldX = this.width / 2 + 60;
        this.minimumStageField = createNumberField(
            fieldX,
            52,
            80,
            1,
            EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.get(),
            "eyesoficeandfire.configuration.minimum_dragon_stage"
        );
        this.nestRumorRadiusField = createNumberField(
            fieldX,
            82,
            80,
            4,
            EyesOfIceAndFireConfig.NEST_RUMOR_RADIUS.get(),
            "eyesoficeandfire.configuration.nest_rumor_radius"
        );
        this.nestScanMaxRadiusField = createNumberField(
            fieldX,
            112,
            80,
            4,
            EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.get(),
            "eyesoficeandfire.configuration.nest_scan_max_radius"
        );
        this.addRenderableWidget(this.minimumStageField);
        this.addRenderableWidget(this.nestRumorRadiusField);
        this.addRenderableWidget(this.nestScanMaxRadiusField);
        this.addRenderableWidget(new Button(
            this.width / 2 - 100,
            148,
            200,
            20,
            femalesOnlyMessage(),
            button -> {
                this.femalesOnly = !this.femalesOnly;
                button.setMessage(femalesOnlyMessage());
            }
        ));
        this.addRenderableWidget(new Button(
            this.width / 2 - 100,
            this.height - 27,
            200,
            20,
            new TranslatableComponent("gui.done"),
            button -> this.saveAndClose()
        ));
    }

    private EditBox createNumberField(int x, int y, int width, int maxLength, int value, String labelKey) {
        EditBox field = new EditBox(
            this.font,
            x,
            y,
            width,
            20,
            new TranslatableComponent(labelKey)
        );
        field.setMaxLength(maxLength);
        field.setFilter(input -> input.chars().allMatch(Character::isDigit));
        field.setValue(Integer.toString(value));
        return field;
    }

    private Component femalesOnlyMessage() {
        return new TranslatableComponent(
            "options.generic_value",
            new TranslatableComponent("eyesoficeandfire.configuration.females_only"),
            new TranslatableComponent(this.femalesOnly ? "options.on" : "options.off")
        );
    }

    @Override
    public void tick() {
        super.tick();
        this.minimumStageField.tick();
        this.nestRumorRadiusField.tick();
        this.nestScanMaxRadiusField.tick();
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.font.draw(
            poseStack,
            new TranslatableComponent("eyesoficeandfire.configuration.minimum_dragon_stage"),
            this.width / 2.0F - 190,
            58,
            0xFFFFFF
        );
        this.font.draw(
            poseStack,
            new TranslatableComponent("eyesoficeandfire.configuration.nest_rumor_radius"),
            this.width / 2.0F - 190,
            88,
            0xFFFFFF
        );
        this.font.draw(
            poseStack,
            new TranslatableComponent("eyesoficeandfire.configuration.nest_scan_max_radius"),
            this.width / 2.0F - 190,
            118,
            0xFFFFFF
        );
        if (this.errorMessage != null) {
            this.font.draw(
                poseStack,
                this.errorMessage,
                this.width / 2.0F - this.font.width(this.errorMessage) / 2.0F,
                this.height - 48,
                0xFF5555
            );
        }
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    private void saveAndClose() {
        Integer minimumStage = parseNumber(this.minimumStageField);
        Integer nestRumorRadius = parseNumber(this.nestRumorRadiusField);
        Integer nestScanMaxRadius = parseNumber(this.nestScanMaxRadiusField);
        if (minimumStage == null
            || minimumStage < EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE
            || minimumStage > EyesOfIceAndFireConfig.MAXIMUM_DRAGON_STAGE
            || nestRumorRadius == null
            || nestRumorRadius > EyesOfIceAndFireConfig.MAXIMUM_NEST_RUMOR_RADIUS_BLOCKS
            || nestScanMaxRadius == null
            || nestScanMaxRadius < 1
            || nestScanMaxRadius > EyesOfIceAndFireConfig.MAXIMUM_NEST_SCAN_RADIUS_BLOCKS) {
            this.errorMessage = new TranslatableComponent("eyesoficeandfire.configuration.invalid_value");
            return;
        }

        EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.set(minimumStage);
        EyesOfIceAndFireConfig.NEST_RUMOR_RADIUS.set(nestRumorRadius);
        EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.set(nestScanMaxRadius);
        EyesOfIceAndFireConfig.FEMALES_ONLY.set(this.femalesOnly);
        EyesOfIceAndFireConfig.SPEC.save();
        this.minecraft.setScreen(this.parent);
    }

    private static Integer parseNumber(EditBox field) {
        String value = field.getValue();
        return value.isEmpty() ? null : Integer.parseInt(value);
    }
}
