package me.Azz_9.flex_hud.client.modules.hud.custom;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.PartialTickSupplier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import me.Azz_9.flex_hud.CommonClass;
import me.Azz_9.flex_hud.client.Translatable;
import me.Azz_9.flex_hud.client.config.ConfigRegistry;
import me.Azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.Azz_9.flex_hud.client.config.option.ConfigEnum;
import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.Colors;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ColorButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.CyclingButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.IntFieldEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ToggleButtonEntry;
import me.Azz_9.flex_hud.client.gui.render.CachedLabel;
import me.Azz_9.flex_hud.client.gui.render.CachedNumberLabel;
import me.Azz_9.flex_hud.client.gui.render.QuadBatch;
import me.Azz_9.flex_hud.client.gui.screens.AbstractConfigurationScreen;
import me.Azz_9.flex_hud.client.modules.hud.AbstractTextModule;
import me.Azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.Azz_9.flex_hud.compat.CompatManager;

public class Compass extends AbstractTextModule {
	private static final ResourceLocation JOURNEYMAP_DEFAULT_ICON =
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/gui/sprites/hud/journeymap_default_icon.png");

	// indexed by angle / 45
	private static final CachedLabel[] CARDINALS = Stream
			.of("south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east")
			.map(direction -> new CachedLabel(Component.translatable("flex_hud.compass.hud.direction_abbr." + direction)))
			.toArray(CachedLabel[]::new);
	// indexed by angle / 15, the multiples of 45 are cardinal points and are not used
	private static final CachedLabel[] INTERMEDIATE_ANGLES = IntStream.range(0, 24)
			.mapToObj(step -> new CachedLabel(Component.literal(String.valueOf(step * 15))))
			.toArray(CachedLabel[]::new);
	private static final Map<ResourceLocation, Boolean> existingResources = new HashMap<>();

	private final ConfigBoolean showMarker = new ConfigBoolean(true, "flex_hud.compass.config.show_marker");
	private final ConfigBoolean showDegrees = new ConfigBoolean(false, "flex_hud.compass.config.show_degrees");
	private final ConfigInteger degreesDecimals = new ConfigInteger(0, "flex_hud.compass.config.degrees_decimals", 0, 14);
	private final ConfigBoolean showIntermediatePoint = new ConfigBoolean(true, "flex_hud.compass.config.show_intermediate_point");
	public final ConfigBoolean showXaerosMapWaypoints = new ConfigBoolean(true, "flex_hud.compass.config.show_xaeros_map_waypoints");
	public final ConfigBoolean showJourneyMapWaypoints = new ConfigBoolean(true, "flex_hud.compass.config.show_journey_map_waypoints");
	public final ConfigBoolean overrideLocatorBar = new ConfigBoolean(false, "flex_hud.compass.config.override_locator_bar");
	public final ConfigBoolean showMobs = new ConfigBoolean(false, "flex_hud.compass.config.show_mobs");
	public final ConfigBoolean showTamedEntitiesPoint = new ConfigBoolean(false, "flex_hud.compass.config.show_tamed_entities_point");
	public final ConfigBoolean showOnlyPets = new ConfigBoolean(false, "flex_hud.compass.config.show_only_pets");
	private final ConfigEnum<IconsSize> iconsSize = new ConfigEnum<>(IconsSize.class, IconsSize.SMALL, "flex_hud.compass.config.icons_size");

	private List<XaeroWaypoint> xaeroWaypoints = new ArrayList<>();
	private List<JourneyMapWaypoint> journeyMapWaypoints = new ArrayList<>();

	// reused every frame
	private final QuadBatch shapes = new QuadBatch();
	private final QuadBatch icons = new QuadBatch();
	private final CachedNumberLabel degrees = new CachedNumberLabel();
	private final Matrix4f projection = new Matrix4f();
	private final Quaternionf cameraRotation = new Quaternionf();
	private final Vector3f projected = new Vector3f();

	public Compass(double defaultOffsetX, double defaultOffsetY, @NotNull AnchorPosition defaultAnchorX, @NotNull AnchorPosition defaultAnchorY) {
		super("compass", defaultOffsetX, defaultOffsetY, defaultAnchorX, defaultAnchorY);
		this.enabled.setConfigTextTranslationKey("flex_hud.compass.config.enable");

		ConfigRegistry.register(getID(), "showMarker", showMarker);
		ConfigRegistry.register(getID(), "showDegrees", showDegrees);
		ConfigRegistry.register(getID(), "degreesDecimals", degreesDecimals);
		ConfigRegistry.register(getID(), "showIntermediatePoint", showIntermediatePoint);
		ConfigRegistry.register(getID(), "showXaerosMapWaypoints", showXaerosMapWaypoints);
		ConfigRegistry.register(getID(), "showJourneyMapWaypoints", showJourneyMapWaypoints);
		ConfigRegistry.register(getID(), "overrideLocatorBar", overrideLocatorBar);
		ConfigRegistry.register(getID(), "showMobs", showMobs);
		ConfigRegistry.register(getID(), "showTamedEntitiesPoint", showTamedEntitiesPoint);
		ConfigRegistry.register(getID(), "showOnlyPets", showOnlyPets);
		ConfigRegistry.register(getID(), "iconsSize", iconsSize);

		setHeight(30);
		setWidth(210);
		if (showDegrees.getValue()) setHeight(getHeight() + 8);
		switch (iconsSize.getValue()) {
			case MEDIUM -> setHeight(getHeight() + 8);
			case LARGE -> setHeight(getHeight() + 12);
		}

		showDegrees.setOnChange((value) -> {
			if (value) setHeight(getHeight() + 8);
			else setHeight(getHeight() - 8);
		});

		iconsSize.setOnChange((value) -> {
			switch (value) {
				case SMALL -> setHeight(getHeight() - 12);
				case MEDIUM -> setHeight(getHeight() + 8);
				case LARGE -> setHeight(getHeight() + 4);
			}
		});
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud.compass");
	}

	public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		LocalPlayer player = MINECRAFT.player;

		if (shouldNotRender() || !CommonClass.isEditingLayout && player == null) {
			return;
		}

		float yaw;
		if (CommonClass.isEditingLayout) {
			yaw = 180;
		} else {
			// Calcul de la direction (yaw)
			yaw = (player.getYRot() % 360 + 360) % 360;
		}

		Matrix3x2fStack matrices = graphics.pose();
		matrices.pushMatrix();
		matrices.translate(getRoundedX(), getRoundedY());
		matrices.scale(getScale());

		drawBackground(graphics);

		graphics.enableScissor(0, 0, getWidth(), getHeight());

		drawStrip(graphics, matrices, yaw);

		if (!CommonClass.isEditingLayout) {
			Vec3 playerPos = player.getPosition(deltaTracker.getGameTimeDeltaPartialTick(true));

			if (showMobs.getValue()) {
				addMobs(LivingEntitiesTickable.getMobEntities(), deltaTracker, playerPos, yaw);
			} else if (showTamedEntitiesPoint.getValue()) {
				addMobs(showOnlyPets.getValue() ? LivingEntitiesTickable.getPetsEntities() : LivingEntitiesTickable.getTamedEntities(),
						deltaTracker, playerPos, yaw);
			}

			// Override locator bar
			if (overrideLocatorBar.getValue()) {
				addLocatorBarWaypoints(deltaTracker);
			}

			// all the mob and locator bar icons are in the GUI atlas, they are drawn at once
			icons.submitSprites(graphics);

			// Affichage des waypoints Xaero's minimap
			if (this.showXaerosMapWaypoints.getValue() && CompatManager.isXaeroMinimapLoaded()) {
				drawXaerosMapWaypoints(graphics, matrices, yaw, playerPos);
			}

			if (this.showJourneyMapWaypoints.getValue() && CompatManager.isJourneyMapLoaded()) {
				drawJourneyMapWaypoints(graphics, matrices, yaw, playerPos);
			}
		}

		graphics.disableScissor();

		if (this.showDegrees.getValue()) {
			CachedLabel label = degrees.get(yaw, this.degreesDecimals.getValue());

			matrices.pushMatrix();
			matrices.translate((getWidth() / 2.0f) - (label.width() / 2.0f) * 0.75f, 1);
			matrices.scale(0.75f);
			label.draw(graphics, getColor(), this.shadow.getValue());
			matrices.popMatrix();
		}

		// Affichage du marqueur de direction
		if (this.showMarker.getValue()) {
			drawMarker(graphics);
		}

		matrices.popMatrix();
	}

	private void drawStrip(GuiGraphics graphics, Matrix3x2fStack matrices, float yaw) {
		int y = 10;
		if (showDegrees.getValue()) {
			y += 8;
		}
		switch (iconsSize.getValue()) {
			case MEDIUM -> y += 8;
			case LARGE -> y += 12;
		}

		int textColor = getColor();
		boolean shadow = this.shadow.getValue();
		boolean showIntermediate = this.showIntermediatePoint.getValue();

		// one step every 15 degrees: a cardinal point every 45 degrees, intermediate points in between
		for (int step = 0; step < 24; step++) {
			boolean cardinal = step % 3 == 0;
			if (!cardinal && !showIntermediate) continue;

			float angleDifference = (step * 15 - yaw + 540) % 360 - 180;
			if (Math.abs(angleDifference) > 120) continue;

			// Calculer la position X de chaque point en fonction de l'angle
			float positionX = calculatePositionX(angleDifference);
			int color = ARGB.color(getAlpha(positionX), textColor);

			if (cardinal) {
				CachedLabel label = CARDINALS[step / 3];
				float scaleFactor = 1.25f;

				matrices.pushMatrix();
				matrices.translate(positionX - (label.width() * scaleFactor) / 2.0f, y);
				matrices.scale(scaleFactor);
				label.draw(graphics, color, shadow);
				matrices.popMatrix();
			} else {
				CachedLabel label = INTERMEDIATE_ANGLES[step];
				int tickY = y + 2;

				// same shape as the "|" glyph scaled by (1, 0.75)
				shapes.rect(positionX - 1, tickY, positionX, tickY + 5.25f, color, shadow, 1, 0.75f);

				matrices.pushMatrix();
				matrices.translate(positionX - (label.width() / 4.0f), tickY + 8);
				matrices.scale(0.5f); // 2 times smaller
				label.draw(graphics, color, shadow);
				matrices.popMatrix();
			}
		}

		shapes.submitShapes(graphics);
	}

	// same shape as the "▼" glyph scaled by (1, 0.5)
	private void drawMarker(GuiGraphics graphics) {
		float x = getWidth() / 2.0f - 3;
		float y = this.showDegrees.getValue() ? 8f : 0f;
		int color = getColor();
		boolean shadow = this.shadow.getValue();

		// all the shadows first, so they never cover a row of the marker
		if (shadow) {
			int shadowColor = ARGB.scaleRGB(color, 0.25f);
			shapes.rect(x + 1, y + 0.5f, x + 6, y + 1.5f, shadowColor, false, 0, 0);
			shapes.rect(x + 2, y + 1.5f, x + 5, y + 2.5f, shadowColor, false, 0, 0);
			shapes.rect(x + 3, y + 2.5f, x + 4, y + 3.5f, shadowColor, false, 0, 0);
		}
		shapes.rect(x, y, x + 5, y + 1, color, false, 0, 0);
		shapes.rect(x + 1, y + 1, x + 4, y + 2, color, false, 0, 0);
		shapes.rect(x + 2, y + 2, x + 3, y + 3, color, false, 0, 0);

		shapes.submitShapes(graphics);
	}

	private float calculateAngle(double playerX, double playerZ, double pointX, double pointZ) {
		// Différences de coordonnées
		double deltaX = pointX - playerX;
		double deltaZ = pointZ - playerZ;

		// Calcul de l'angle en radians (atan2 gère les quadrants correctement)
		double angleRadians = Math.atan2(deltaX, deltaZ);

		// Conversion en degrés
		double angleDegrees = Math.toDegrees(angleRadians);

		return (float) -angleDegrees;
	}

	private float calculatePositionX(float angleDifference) {
		return ((getWidth() / 2.0f) + (angleDifference * (getWidth() / 180.0f)));
	}

	private void drawXaerosMapWaypoints(GuiGraphics graphics, Matrix3x2fStack matrices, float yaw, Vec3 playerPos) {
		float y = this.showDegrees.getValue() ? 10f : 2f;
		float scale = 0.75f;
		switch (iconsSize.getValue()) {
			case MEDIUM -> {
				scale = 1f;
				y += 4.75f;
			}
			case LARGE -> {
				scale = 1.25f;
				y += 6f;
			}
		}

		for (XaeroWaypoint waypoint : this.xaeroWaypoints) {
			if (waypoint.isDisabled()) continue;

			double x = waypoint.getX() + 0.5;
			double z = waypoint.getZ() + 0.5;

			float angle = calculateAngle(playerPos.x(), playerPos.z(), x, z);

			float angleDifference = (angle - yaw + 540) % 360 - 180;
			if (Math.abs(angleDifference) <= 120) {
				float positionX = calculatePositionX(angleDifference);

				int color = waypoint.getColor();
				int backgroundColor = ARGB.color(getAlpha(positionX) / 2, color);

				matrices.pushMatrix();
				matrices.translate(positionX - (MINECRAFT.font.width(waypoint.getInitials()) / 2.0f), y);
				matrices.scale(scale);
				renderTextWithBackground(graphics, waypoint.getInitials(), 0, 0, backgroundColor, ARGB.color(getAlpha(positionX), Colors.WHITE));
				matrices.popMatrix();
			}
		}
	}

	private void renderTextWithBackground(GuiGraphics graphics, String text, int x, int y, int backgroundColor, int textColor) {
		// Calculer la largeur et la hauteur du texte
		int textWidth = MINECRAFT.font.width(text);
		int textHeight = MINECRAFT.font.lineHeight;

		// Dessiner le rectangle de fond
		graphics.fill(x - 2, y - 1, x + textWidth + 1, y + textHeight - 1, backgroundColor);

		// Dessiner le texte par-dessus le rectangle
		graphics.drawString(MINECRAFT.font, text, x, y, textColor, this.shadow.getValue());
	}

	private void drawJourneyMapWaypoints(GuiGraphics graphics, Matrix3x2fStack matrices, float yaw, Vec3 playerPos) {
		float y = this.showDegrees.getValue() ? 10f : 2f;
		float scale = 0.45f;
		switch (iconsSize.getValue()) {
			case MEDIUM -> {
				scale = 0.6f;
				y += 3f;
			}
			case LARGE -> {
				scale = 0.75f;
				y += 5f;
			}
		}

		for (JourneyMapWaypoint waypoint : this.journeyMapWaypoints) {
			if (waypoint.isDisabled() || !waypoint.isInPlayerDimension()) continue;

			double x = waypoint.getX() + 0.5;
			double z = waypoint.getZ() + 0.5;

			float angle = calculateAngle(playerPos.x(), playerPos.z(), x, z);

			float angleDifference = (angle - yaw + 540) % 360 - 180;
			if (Math.abs(angleDifference) <= 120) {
				float positionX = calculatePositionX(angleDifference);

				ResourceLocation icon = waypoint.getIcon();
				int iconWidth = waypoint.getIconWidth();
				int iconHeight = waypoint.getIconHeight();
				if (icon == null || !resourceExists(icon)) {
					icon = JOURNEYMAP_DEFAULT_ICON;
					iconWidth = 13;
					iconHeight = 13;
				}

				matrices.pushMatrix();
				matrices.translate(positionX - ((iconWidth * scale) / 2.0f), y);
				matrices.scale(scale);
				graphics.blit(RenderPipelines.GUI_TEXTURED, icon, 0, 0, 0, 0, iconWidth, iconHeight, iconWidth, iconHeight, ARGB.color(getAlpha(positionX), waypoint.getColor()));
				matrices.popMatrix();
			}
		}
	}

	private static boolean resourceExists(ResourceLocation resource) {
		return existingResources.computeIfAbsent(resource, id -> MINECRAFT.getResourceManager().getResource(id).isPresent());
	}

	/**
	 * Forgets what was read from the resource packs.
	 */
	public static void clearResourceCache() {
		existingResources.clear();
	}

	private int getAlpha(float centerXOfDrawing) {
		double distanceFromCenter = Math.abs(centerXOfDrawing - getWidth() / 2.0);

		int alpha = 0xff;
		if (distanceFromCenter > getWidth() / 4.0) {
			alpha = Math.max(0xff - (int) ((distanceFromCenter - getWidth() / 4.0) / (getWidth() / 4.0) * 0xff), 0);
		}

		return alpha;
	}

	private void addLocatorBarWaypoints(DeltaTracker deltaTracker) {
		if (MINECRAFT.getCameraEntity() == null || MINECRAFT.player == null || MINECRAFT.level == null) {
			return;
		}

		float y;
		float scale;
		switch (iconsSize.getValue()) {
			case SMALL -> {
				y = showDegrees.getValue() ? 10.5f : 2.5f;
				scale = 0.70f;
			}
			case MEDIUM -> {
				y = showDegrees.getValue() ? 13f : 5f;
				scale = 1f;
			}
			case LARGE -> {
				y = showDegrees.getValue() ? 15f : 7f;
				scale = 1.25f;
			}
			default -> {
				y = 13f;
				scale = 1f;
			}
		}

		Entity cameraEntity = MINECRAFT.getCameraEntity();
		Level level = cameraEntity.level();
		TextureAtlas atlas = QuadBatch.guiAtlas();

		// MC_COPY net.minecraft.client.gui.contextualbar.LocatorBarRenderer.render
		PartialTickSupplier partialTickSupplier = entity -> deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(entity));

		MINECRAFT.player.connection.getWaypointManager().forEachWaypoint(cameraEntity, (waypoint) -> {
			if (!waypoint.id().left().map((uuid) -> uuid.equals(cameraEntity.getUUID())).orElse(false)) {

				double angleDifference = waypoint.yawAngleToCamera(level, MINECRAFT.gameRenderer.getMainCamera(), partialTickSupplier);

				if (Math.abs(angleDifference) <= 120) {
					// Calculer la position X de chaque point cardinal en fonction de l'angle
					float positionX = calculatePositionX((float) angleDifference);

					Waypoint.Icon icon = waypoint.icon();
					WaypointStyle style = MINECRAFT.getWaypointStyles().get(icon.style);
					float distance = (float) Math.sqrt(waypoint.distanceSquared(cameraEntity));
					ResourceLocation waypointIdentifier = style.sprite(distance);
					int color = icon.color.orElseGet(() -> waypoint.id().map((uuid) -> ARGB.setBrightness(ARGB.color(255, uuid.hashCode()), 0.9F), (name) -> ARGB.setBrightness(ARGB.color(255, name.hashCode()), 0.9F)));

					int textureSize = 9;
					float x = positionX - textureSize / 2.0f;
					int alpha = getAlpha(positionX);

					icons.sprite(atlas.getSprite(waypointIdentifier), x, y, textureSize * scale, textureSize * scale, ARGB.color(alpha, color));

					TrackedWaypoint.PitchDirection pitch = waypoint.pitchDirectionToCamera(level, MINECRAFT.gameRenderer, partialTickSupplier);
					addPitchArrow(atlas, pitch, x, y, scale, ARGB.color(alpha, Colors.WHITE));
				}
			}
		});
	}

	private void addMobs(List<LivingEntitiesTickable.EntityTexture> entityTextures, DeltaTracker deltaTracker, Vec3 playerPos, float yaw) {
		if (entityTextures.isEmpty()) return;

		int y = this.showDegrees.getValue() ? 10 : 2;
		switch (iconsSize.getValue()) {
			case MEDIUM -> y += 3;
			case LARGE -> y += 5;
		}

		float scale = switch (iconsSize.getValue()) {
			case SMALL -> 0.75f;
			case MEDIUM -> 1f;
			case LARGE -> 1.25f;
		};
		float size = 9 * scale;

		float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
		TextureAtlas atlas = QuadBatch.guiAtlas();
		GameRenderer renderer = MINECRAFT.gameRenderer;
		Camera camera = renderer.getMainCamera();
		// MC_COPY Partially copied from net.minecraft.client.renderer.GameRenderer.projectPointToScreen()
		projection.set(renderer.getProjectionMatrix(renderer.getFov(camera, 0.0f, true)))
				.rotate(camera.rotation().conjugate(cameraRotation));
		Vec3 cameraPos = camera.getPosition();

		for (LivingEntitiesTickable.EntityTexture entity : entityTextures) {
			Vec3 entityPos = entity.entity().getPosition(partialTick);
			float angle = calculateAngle(playerPos.x(), playerPos.z(), entityPos.x(), entityPos.z());
			float angleDifference = (angle - yaw + 540) % 360 - 180;

			if (Math.abs(angleDifference) <= 120) {
				float positionX = calculatePositionX(angleDifference);
				float x = positionX - size / 2.0f;
				int color = ARGB.color(getAlpha(positionX), Colors.WHITE);

				icons.sprite(atlas.getSprite(entity.texture()), x, y, size, size, color);
				addPitchArrow(atlas, getPitchDirection(entityPos, cameraPos), x, y, scale, color);
			}
		}
	}

	private void addPitchArrow(TextureAtlas atlas, TrackedWaypoint.PitchDirection pitch, float x, float y, float scale, int color) {
		if (pitch == TrackedWaypoint.PitchDirection.NONE) return;

		boolean down = pitch == TrackedWaypoint.PitchDirection.DOWN;
		ResourceLocation arrow = down ? LocatorBarRenderer.LOCATOR_BAR_ARROW_DOWN : LocatorBarRenderer.LOCATOR_BAR_ARROW_UP;
		int offset = down ? 8 : -4;

		icons.sprite(atlas.getSprite(arrow), x + scale, y + offset * scale, 7 * scale, 5 * scale, color);
	}

	// en gros c'est la même que le code de minecraft pour la locator bar (projection déjà calculée)
	private TrackedWaypoint.PitchDirection getPitchDirection(Vec3 entityPos, Vec3 cameraPos) {
		projection.transformProject(
				(float) (entityPos.x() - cameraPos.x()),
				(float) (entityPos.y() - cameraPos.y()),
				(float) (entityPos.z() - cameraPos.z()),
				projected
		);

		boolean behind = projected.z > 1.0f;
		float d = behind ? -projected.y : projected.y;

		if (d < -1.0f) return TrackedWaypoint.PitchDirection.DOWN;
		if (d > 1.0f) return TrackedWaypoint.PitchDirection.UP;

		if (behind) {
			if (projected.y > 0.0f) return TrackedWaypoint.PitchDirection.UP;
			if (projected.y < 0.0f) return TrackedWaypoint.PitchDirection.DOWN;
		}

		return TrackedWaypoint.PitchDirection.NONE;
	}

	@Override
	public List<String> getKeywords() {
		List<String> keywords = super.getKeywords();
		keywords.add("yaw");
		return keywords;
	}

	@Override
	public AbstractConfigurationScreen getConfigScreen(Screen parent) {
		return new AbstractConfigurationScreen(getName(), parent) {
			@Override
			protected void initContent() {
				if (MINECRAFT.getLanguageManager().getSelected().equals("fr_fr")) {
					buttonWidth = 230;
				} else {
					buttonWidth = 175;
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
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showIntermediatePoint)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showXaerosMapWaypoints)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.setToggleable(CompatManager::isXaeroMinimapLoaded)
								.setGetTooltip((t) -> {
									if (!CompatManager.isXaeroMinimapLoaded()) {
										return Tooltip.create(Component.translatable("flex_hud.compass.config.show_xaeros_map_waypoints.not_installed_tooltip"));
									}
									return null;
								})
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showJourneyMapWaypoints)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.setToggleable(CompatManager::isJourneyMapLoaded)
								.setGetTooltip((t) -> {
									if (!CompatManager.isJourneyMapLoaded()) {
										return Tooltip.create(Component.translatable("flex_hud.compass.config.show_journey_map_waypoints.not_installed_tooltip"));
									}
									return null;
								})
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(overrideLocatorBar)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showMobs)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showTamedEntitiesPoint)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), true)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showOnlyPets)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.addDependency(this.getConfigList().getEntry(this.getConfigList().getItemCount() - 2), true)
								.build(),
						new CyclingButtonEntry.Builder<IconsSize>()
								.setCyclingButtonWidth(80)
								.setVariable(iconsSize)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
			}
		};
	}

	public void setXaeroWaypoints(List<XaeroWaypoint> xaeroWaypoints) {
		this.xaeroWaypoints = xaeroWaypoints;
	}

	public void setJourneyMapWaypoints(List<JourneyMapWaypoint> journeyMapWaypoints) {
		this.journeyMapWaypoints = journeyMapWaypoints;
	}

	public abstract static class ModdedWaypoint {
		private final double x;
		private final double z;

		protected ModdedWaypoint(double x, double z) {
			this.x = x;
			this.z = z;
		}

		public double getX() {
			return x;
		}

		public double getZ() {
			return z;
		}
	}

	public static class XaeroWaypoint extends ModdedWaypoint {
		private final int color;
		private final boolean disabled;
		private final String initials;

		public XaeroWaypoint(double x, double z, int color, boolean disabled, String initials) {
			super(x, z);
			this.color = color;
			this.disabled = disabled;
			this.initials = initials;
		}

		public int getColor() {
			return color;
		}

		public boolean isDisabled() {
			return disabled;
		}

		public String getInitials() {
			return initials;
		}
	}

	public static class JourneyMapWaypoint extends ModdedWaypoint {
		private final int color;
		private final boolean disabled;
		private final ResourceLocation icon;
		private final int iconWidth;
		private final int iconHeight;
		private final boolean isInPlayerDimension;

		public JourneyMapWaypoint(double x, double z, int color, boolean disabled, ResourceLocation icon, int iconWidth, int iconHeight, boolean isInPlayerDimension) {
			super(x, z);
			this.color = color;
			this.disabled = disabled;
			this.icon = icon;
			this.iconWidth = iconWidth;
			this.iconHeight = iconHeight;
			this.isInPlayerDimension = isInPlayerDimension;
		}

		public int getColor() {
			return color;
		}

		public boolean isDisabled() {
			return disabled;
		}

		public ResourceLocation getIcon() {
			return icon;
		}

		public int getIconWidth() {
			return iconWidth;
		}

		public int getIconHeight() {
			return iconHeight;
		}

		public boolean isInPlayerDimension() {
			return isInPlayerDimension;
		}
	}

	private enum IconsSize implements Translatable {
		SMALL("flex_hud.enum.compass.icons_size.small"),
		MEDIUM("flex_hud.enum.compass.icons_size.medium"),
		LARGE("flex_hud.enum.compass.icons_size.large");

		private final String translationKey;

		IconsSize(String translationKey) {
			this.translationKey = translationKey;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}
	}
}
