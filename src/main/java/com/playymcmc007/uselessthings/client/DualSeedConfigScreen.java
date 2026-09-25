package com.playymcmc007.uselessthings.client;

import com.playymcmc007.uselessthings.world.dualseed.DualSeedChunkGenerator;
import com.playymcmc007.uselessthings.world.dualseed.DualSeedConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class DualSeedConfigScreen extends Screen {

    private static final int BOX_WIDTH = 200;
    private static final int BOX_HEIGHT = 20;
    private static final int GAP = 16;

    private final CreateWorldScreen parent;

    private final BiomeSource biomeSource;

    private final ChunkGenerator currentGenerator;

    private EditBox seedABox;
    private EditBox seedBBox;

    public DualSeedConfigScreen(CreateWorldScreen parent, ChunkGenerator currentGenerator) {
        super(Component.translatable("uselessthings.dualseed.title"));
        this.parent = parent;
        this.currentGenerator = currentGenerator;
        this.biomeSource = currentGenerator.getBiomeSource();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int pairWidth = BOX_WIDTH * 2 + GAP;
        int leftX = centerX - pairWidth / 2;
        int rightX = leftX + BOX_WIDTH + GAP;
        int boxY = centerY - 4;

        this.seedABox = new EditBox(this.font, leftX, boxY, BOX_WIDTH, BOX_HEIGHT,
                Component.translatable("uselessthings.dualseed.seed_a"));
        this.seedABox.setMaxLength(64);
        this.seedABox.setHint(Component.translatable("uselessthings.dualseed.seed_a_hint"));
        this.addRenderableWidget(this.seedABox);

        this.seedBBox = new EditBox(this.font, rightX, boxY, BOX_WIDTH, BOX_HEIGHT,
                Component.translatable("uselessthings.dualseed.seed_b"));
        this.seedBBox.setMaxLength(64);
        this.seedBBox.setHint(Component.translatable("uselessthings.dualseed.seed_b_hint"));
        this.addRenderableWidget(this.seedBBox);

        // 回填已固定的种子：不显示出来的话，再点一次「完成」会重新随机一个 B
        if (this.currentGenerator instanceof DualSeedChunkGenerator dual) {
            dual.seedA().ifPresent(value -> this.seedABox.setValue(Long.toString(value)));
            dual.seedB().ifPresent(value -> this.seedBBox.setValue(Long.toString(value)));
        }

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.applyAndClose())
                .bounds(centerX - 155, centerY + 48, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
                .bounds(centerX + 5, centerY + 48, 150, 20).build());
    }

    private void applyAndClose() {
        Long seedA = parse(this.seedABox.getValue());
        Long seedB = parse(this.seedBBox.getValue());
        if (seedB == null) {
            seedB = DualSeedConfig.randomSeedB(this.parent.getUiState().getSettings().options().seed());
        }

        final long finalSeedB = seedB;
        this.parent.getUiState().updateDimensions((registryAccess, dimensions) -> {
            var settings = registryAccess.lookupOrThrow(Registries.NOISE_SETTINGS)
                    .getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            ChunkGenerator generator = new DualSeedChunkGenerator(
                    this.biomeSource, settings,
                    Optional.ofNullable(seedA), Optional.of(finalSeedB));
            return dimensions.replaceOverworldGenerator(registryAccess, generator);
        });

        this.minecraft.setScreen(this.parent);
    }

    private static Long parse(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException ignored) {
            int hash = trimmed.hashCode();
            return hash == 0 ? null : (long) hash;
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int pairWidth = BOX_WIDTH * 2 + GAP;
        int leftX = centerX - pairWidth / 2;
        int rightX = leftX + BOX_WIDTH + GAP;

        graphics.drawCenteredString(this.font, this.title, centerX, centerY - 60, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("uselessthings.dualseed.subtitle"),
                centerX, centerY - 42, 0xA0A0A0);
        graphics.drawString(this.font, Component.translatable("uselessthings.dualseed.seed_a"),
                leftX, centerY - 18, 0xA0A0A0, false);
        graphics.drawString(this.font, Component.translatable("uselessthings.dualseed.seed_b"),
                rightX, centerY - 18, 0xA0A0A0, false);
    }
}
