package me.Azz_9.flex_hud.client.modules.hud.custom;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.NotNull;

import java.util.stream.IntStream;

import me.Azz_9.flex_hud.CommonClass;
import me.Azz_9.flex_hud.client.config.ConfigRegistry;
import me.Azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ColorButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.CyclingButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.IntFieldEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ToggleButtonEntry;
import me.Azz_9.flex_hud.client.gui.render.CachedLabel;
import me.Azz_9.flex_hud.client.gui.render.CachedNumberLabel;
import me.Azz_9.flex_hud.client.gui.render.QuadBatch;
import me.Azz_9.flex_hud.client.gui.screens.AbstractConfigurationScreen;
import me.Azz_9.flex_hud.client.modules.hud.AbstractTextModule;

public class PitchDisplay extends AbstractTextModule {
	// width taken by the marker and the space after it
	private static final float MARKER_WIDTH = 8.5f;
	// from -135 to 135, every 45 degrees
	private static final CachedLabel[] ANGLES = IntStream.rangeClosed(-3, 3)
			.mapToObj(step -> new CachedLabel(Component.literal(String.valueOf(step * 45))))
			.toArray(CachedLabel[]::new);

	// reused every frame
	private final QuadBatch shapes = new QuadBatch();
	private final CachedNumberLabel degrees = new CachedNumberLabel();

	private final ConfigBoolean displayWhenElytraIsEquipped = new ConfigBoolean(false, "flex_hud.pitch_display.config.display_when_elytra_equipped");
	private final ConfigBoolean showMarker = new ConfigBoolean(true, "flex_hud.pitch_display.config.show_marker");
	private final ConfigBoolean showDegrees = new ConfigBoolean(false, "flex_hud.pitch_display.config.show_degrees");
	private final ConfigInteger degreesDecimals = new ConfigInteger(0, "flex_hud.pitch_display.config.degrees_decimals", 0, 14);

	public PitchDisplay(double defaultOffsetX, double defaultOffsetY, @NotNull AnchorPosition defaultAnchorX, @NotNull AnchorPosition defaultAnchorY) {
		super("pitch_display", defaultOffsetX, defaultOffsetY, defaultAnchorX, defaultAnchorY);
		this.enabled.setConfigTextTranslationKey("flex_hud.pitch_display.config.enable");

		ConfigRegistry.register(getID(), "displayWhenElytraIsEquipped", displayWhenElytraIsEquipped);
		ConfigRegistry.register(getID(), "showMarker", showMarker);
		ConfigRegistry.register(getID(), "showDegrees", showDegrees);
		ConfigRegistry.register(getID(), "degreesDecimals", degreesDecimals);

		setHeight(150);
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud.pitch_display");
	}

	@Override
	public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		LocalPlayer player = MINECRAFT.player;

		if (shouldNotRender() || !CommonClass.isEditingLayout && player == null) {
			return;
		}

		float pitch;
		float displayedPitch;
		if (CommonClass.isEditingLayout) {
			pitch = 0;
			displayedPitch = 0;
		} else {
			// Calcul de la direction (pitch)
			pitch = (player.getXRot() % 360 + 360) % 360;
			displayedPitch = -player.getXRot();
		}

		float degreesScale = 0.75f;

		CachedLabel degreesLabel = showDegrees.getValue() ? degrees.get(displayedPitch, degreesDecimals.getValue()) : null;
		float degreesWidth = degreesLabel != null ? degreesLabel.width() * degreesScale + 2 : 0;
		float markerWidth = showMarker.getValue() ? MARKER_WIDTH : 0;

		setWidth((int) (degreesWidth + markerWidth + 34));

		PoseStack matrices = graphics.pose();
		matrices.pushPose();
		matrices.translate(getRoundedX(), getRoundedY(), 0);
		matrices.scale(getScale(), getScale(), 1);

		drawBackground(graphics);

		graphics.enableScissor(0, 0, getWidth(), getHeight());

		if (degreesLabel != null) {
			matrices.pushPose();
			matrices.translate(0, (getHeight() - MINECRAFT.font.lineHeight) / 2.0f, 0);
			matrices.scale(degreesScale, degreesScale, 1);
			degreesLabel.draw(graphics, getColor(), shadow.getValue());
			matrices.popPose();
		}

		if (this.showMarker.getValue()) {
			addMarker(degreesWidth);
		}

		drawStrip(graphics, matrices, pitch, degreesWidth + markerWidth);

		graphics.disableScissor();

		matrices.popPose();
	}

	@Override
	public boolean shouldNotRender() {
		LocalPlayer player = MINECRAFT.player;
		return super.shouldNotRender() || player != null && displayWhenElytraIsEquipped.getValue() && !player.getInventory().getItem(38).is(Items.ELYTRA);
	}

	// same shape as the "▶" glyph scaled by (0.5, 1)
	private void addMarker(float x) {
		float y = (getHeight() - MINECRAFT.font.lineHeight) / 2.0f;
		int color = getColor();

		// all the shadows first, so they never cover a row of the marker
		if (shadow.getValue()) {
			addMarkerRows(x + 0.5f, y + 1, ARGB.scaleRGB(color, 0.25f));
		}
		addMarkerRows(x, y, color);
	}

	private void addMarkerRows(float x, float y, int color) {
		for (int row = 1; row <= 5; row++) {
			int width = 3 - Math.abs(row - 3);
			shapes.rect(x, y + row, x + width, y + row + 1, color, false, 0, 0);
		}
	}

	private void drawStrip(GuiGraphics graphics, PoseStack matrices, float pitch, float x) {
		int textColor = getColor();
		boolean shadow = this.shadow.getValue();
		float angleScale = 0.75f;
		float angleHeight = MINECRAFT.font.lineHeight * angleScale;

		// one step every 15 degrees: a labelled point every 45 degrees, intermediate points in between
		for (int angle = -165; angle <= 165; angle += 15) {
			float angleDifference = (-angle - pitch + 540) % 360 - 180;
			if (Math.abs(angleDifference) > 120) continue;

			// Calculer la position Y de chaque point en fonction de l'angle
			float positionY = ((getHeight() / 2.0f) + (angleDifference * (getHeight() / 180.0f)));
			int color = ARGB.color(getAlpha(positionY), textColor);

			if (angle % 45 == 0 && Math.abs(angle) <= 135) {
				// same shape as the "|" glyph rotated by 90° and scaled by 1.25
				shapes.rect(x + 0.25f, positionY - 1.25f, x + 9, positionY, color, shadow, -1.25f, 1.25f);

				matrices.pushPose();
				matrices.translate(x + 14, positionY - angleHeight / 2.0f, 0);
				matrices.scale(angleScale, angleScale, 1);
				ANGLES[(angle + 135) / 45].draw(graphics, color, shadow);
				matrices.popPose();
			} else {
				// same shape as the "|" glyph rotated by 90° and scaled by 0.75
				shapes.rect(x + 0.35f, positionY - 0.75f, x + 5.6f, positionY, color, shadow, -0.75f, 0.75f);
			}
		}

		shapes.submitShapes(graphics);
	}

	private int getAlpha(float centerYOfDrawing) {
		double distanceFromCenter = Math.abs(centerYOfDrawing - getHeight() / 2.0);

		int alpha = 0xff;
		if (distanceFromCenter > getHeight() / 4.0) {
			alpha = Math.max(0xff - (int) ((distanceFromCenter - getHeight() / 4.0) / (getHeight() / 4.0) * 0xff), 4);
		}

		return alpha;
	}

	@Override
	public AbstractConfigurationScreen getConfigScreen(Screen parent) {
		return new AbstractConfigurationScreen(getName(), parent) {

			@Override
			protected void initContent() {
				if (MINECRAFT.getLanguageManager().getSelected().equals("fr_fr")) {
					buttonWidth = 250;
				} else {
					buttonWidth = 190;
				}

				super.initContent();

				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(enabled)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(shadow)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(chromaColor)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ColorButtonEntry.Builder()
								.setColorButtonWidth(buttonWidth)
								.setVariable(color)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), true)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(drawBackground)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ColorButtonEntry.Builder()
								.setColorButtonWidth(buttonWidth)
								.setVariable(backgroundColor)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(hideInF3)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeX)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeX(anchorModeX.getValue()))
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeY)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeY(anchorModeY.getValue()))
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(displayWhenElytraIsEquipped)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showMarker)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showDegrees)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new IntFieldEntry.Builder()
								.setIntFieldWidth(20)
								.setVariable(degreesDecimals)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.build()
				);
			}
		};
	}
}
