package me.azz_9.flex_hud.module.hud.strip;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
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

import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import me.azz_9.flex_hud.client.gui.render.CachedLabel;
import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.ITranslatable;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.platform.FlexMods;

/** Where the player looks, on a horizontal strip, with what is in each direction: waypoints, players and mobs. */
public final class Compass extends TextHudModule {

	private static final int WIDTH = 210;
	/** Without the degrees and with small icons. */
	private static final int HEIGHT = 30;
	private static final int DEGREES_HEIGHT = 8;
	private static final int POINTS_Y = 10;
	private static final float CARDINAL_SCALE = 1.25f;
	private static final float ANGLE_SCALE = 0.5f;
	private static final int ICON_SIZE = 9;

	private static final ResourceLocation JOURNEYMAP_DEFAULT_ICON =
		ResourceLocation.fromNamespaceAndPath(MOD_ID, "textures/gui/sprites/hud/journeymap_default_icon.png");
	private static final int JOURNEYMAP_DEFAULT_ICON_SIZE = 13;

	/** Indexed by angle / 45. */
	private static final CachedLabel[] CARDINALS = Stream
		.of("south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east")
		.map(direction -> new CachedLabel(Component.translatable("flex_hud.compass.hud.direction_abbr." + direction)))
		.toArray(CachedLabel[]::new);
	/** Indexed by angle / 15. The multiples of 45 are cardinal points and are not used. */
	private static final CachedLabel[] INTERMEDIATE_ANGLES = IntStream.range(0, 24)
		.mapToObj(step -> new CachedLabel(Component.literal(String.valueOf(step * 15))))
		.toArray(CachedLabel[]::new);
	private static final Map<ResourceLocation, Boolean> existingResources = new HashMap<>();

	private final ConfigEntry<Boolean> showMarker = config().boolEntry("showMarker", true);
	private final Degrees degrees = new Degrees(config());
	private final ConfigEntry<Boolean> showIntermediatePoint = config().boolEntry("showIntermediatePoint", true);
	private final ConfigEntry<Boolean> showXaerosMapWaypoints = config().boolEntry("showXaerosMapWaypoints", true);
	private final ConfigEntry<Boolean> showJourneyMapWaypoints = config().boolEntry("showJourneyMapWaypoints", true);
	private final ConfigEntry<Boolean> overrideLocatorBar = config().boolEntry("overrideLocatorBar", false);
	private final ConfigEntry<Boolean> showMobs = config().boolEntry("showMobs", false);
	private final ConfigEntry<Boolean> showTamedEntitiesPoint = config().boolEntry("showTamedEntitiesPoint", false);
	private final ConfigEntry<Boolean> showOnlyPets = config().boolEntry("showOnlyPets", false);
	private final ConfigEntry<IconsSize> iconsSize = config().enumEntry("iconsSize", IconsSize.SMALL);

	private final Strip strip = new Strip();
	private List<XaeroWaypoint> xaeroWaypoints = List.of();
	private List<JourneyMapWaypoint> journeyMapWaypoints = List.of();

	public Compass() {
		super("compass", HudPlacement.at(0, 0, CENTER, START));
		strip.declaredStyle().set(StyleProperties.WIDTH, Length.px(WIDTH));
		box().content().add(strip);
	}

	/** Gives the list that the waypoints of Xaero's Minimap are put in, at each tick. */
	public void setXaeroWaypoints(List<XaeroWaypoint> waypoints) {
		xaeroWaypoints = waypoints;
	}

	/** Gives the list that the waypoints of JourneyMap are put in, at each tick. */
	public void setJourneyMapWaypoints(List<JourneyMapWaypoint> waypoints) {
		journeyMapWaypoints = waypoints;
	}

	public boolean needsXaeroWaypoints() {
		return isEnabled() && showXaerosMapWaypoints.value();
	}

	public boolean needsJourneyMapWaypoints() {
		return isEnabled() && showJourneyMapWaypoints.value();
	}

	public boolean needsMobs() {
		return isEnabled() && (showMobs.value() || showTamedEntitiesPoint.value());
	}

	/** Whether the game must not draw its own locator bar. */
	public boolean replacesLocatorBar() {
		return isActive() && overrideLocatorBar.value();
	}

	/** Forgets what was read from the resource packs. */
	public static void clearResourceCache() {
		existingResources.clear();
	}

	private static boolean resourceExists(ResourceLocation resource) {
		return existingResources.computeIfAbsent(resource, id -> MINECRAFT.getResourceManager().getResource(id).isPresent());
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected void update(HudContext context) {
		strip.update(context.preview() ? null : MINECRAFT.player, textColor(context));
	}

	@Override
	public List<String> getKeywords() {
		List<String> keywords = super.getKeywords();
		keywords.add("yaw");
		return keywords;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showMarker).label(label("show_marker")));
		degrees.addOptions(options, label("show_degrees"), label("degrees_decimals"));
		options.add(BooleanOption.builder(showIntermediatePoint).label(label("show_intermediate_point")));
		options.add(BooleanOption.builder(showXaerosMapWaypoints).label(label("show_xaeros_map_waypoints"))
			.dependsOn(FlexMods::isXaeroMinimapLoaded)
			.tooltip(shown -> FlexMods.isXaeroMinimapLoaded() ? null : label("show_xaeros_map_waypoints.not_installed_tooltip")));
		options.add(BooleanOption.builder(showJourneyMapWaypoints).label(label("show_journey_map_waypoints"))
			.dependsOn(FlexMods::isJourneyMapLoaded)
			.tooltip(shown -> FlexMods.isJourneyMapLoaded() ? null : label("show_journey_map_waypoints.not_installed_tooltip")));
		options.add(BooleanOption.builder(overrideLocatorBar).label(label("override_locator_bar")));
		BooleanOption mobs = options.add(BooleanOption.builder(showMobs).label(label("show_mobs")));
		BooleanOption tamed = options.add(BooleanOption.builder(showTamedEntitiesPoint).label(label("show_tamed_entities_point"))
			.dependsOn(mobs, false));
		options.add(BooleanOption.builder(showOnlyPets).label(label("show_only_pets")).dependsOn(mobs, false).dependsOn(tamed));
		options.add(EnumOption.builder(iconsSize).label(label("icons_size")));
	}

	/** A waypoint of Xaero's Minimap that is turned on, with the middle of its block. */
	public record XaeroWaypoint(double x, double z, int color, String initials) {
	}

	/** A waypoint of JourneyMap that is turned on, in the dimension of the player, with the middle of its block. */
	public record JourneyMapWaypoint(double x, double z, int color, @Nullable ResourceLocation icon, int iconWidth,
	                                 int iconHeight) {
	}

	/** The top of some icons, without the degrees, and their scale. */
	private record IconsPlace(float y, float scale) {
	}

	private enum IconsSize implements ITranslatable {
		SMALL("flex_hud.enum.compass.icons_size.small", 0, new IconsPlace(2, 0.75f), new IconsPlace(2.5f, 0.7f), new IconsPlace(2, 0.75f), new IconsPlace(2, 0.45f)),
		MEDIUM("flex_hud.enum.compass.icons_size.medium", 8, new IconsPlace(5, 1), new IconsPlace(5, 1), new IconsPlace(6.75f, 1), new IconsPlace(5, 0.6f)),
		LARGE("flex_hud.enum.compass.icons_size.large", 12, new IconsPlace(7, 1.25f), new IconsPlace(7, 1.25f), new IconsPlace(8, 1.25f), new IconsPlace(7, 0.75f));

		private final String translationKey;
		private final int addedHeight;
		private final IconsPlace mobs;
		private final IconsPlace locatorBar;
		private final IconsPlace xaero;
		private final IconsPlace journeyMap;

		IconsSize(@Translatable String translationKey, int addedHeight, IconsPlace mobs, IconsPlace locatorBar, IconsPlace xaero, IconsPlace journeyMap) {
			this.translationKey = translationKey;
			this.addedHeight = addedHeight;
			this.mobs = mobs;
			this.locatorBar = locatorBar;
			this.xaero = xaero;
			this.journeyMap = journeyMap;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}
	}

	/** It changes each time the player looks elsewhere: it draws itself, in a few batches, rather than having elements. */
	private final class Strip extends FlexElement {
		private final QuadBatch shapes = new QuadBatch();
		private final QuadBatch icons = new QuadBatch();
		private final Matrix4f projection = new Matrix4f();
		private final Quaternionf cameraRotation = new Quaternionf();
		private final Vector3f projected = new Vector3f();

		/** Null in the layout editor: the strip shows the north, and nothing around the player. */
		private @Nullable LocalPlayer player;
		private float yaw;
		private int color;
		private int degreesHeight;
		private int height;

		private void update(@Nullable LocalPlayer newPlayer, int newColor) {
			player = newPlayer;
			yaw = newPlayer == null ? 180 : (newPlayer.getYRot() % 360 + 360) % 360;
			color = newColor;
			degreesHeight = degrees.isShown() ? DEGREES_HEIGHT : 0;
			height = HEIGHT + degreesHeight + iconsSize.value().addedHeight;
			declaredStyle().set(StyleProperties.HEIGHT, Length.px(height));
		}

		@Override
		public void render(GuiGraphics graphics, float opacity) {
			super.render(graphics, opacity);
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(contentBox().roundedX(), contentBox().roundedY());

			graphics.enableScissor(0, 0, WIDTH, height);
			drawPoints(graphics);
			if (player != null) drawSurroundings(graphics, player);
			graphics.disableScissor();

			if (degrees.isShown()) {
				CachedLabel label = degrees.label(yaw);
				label.draw(graphics, (WIDTH - label.width() * Degrees.SCALE) / 2, 1, Degrees.SCALE, color, hasShadow());
			}
			if (showMarker.value()) drawMarker(graphics);

			pose.popMatrix();
		}

		/** A cardinal point every 45 degrees, and intermediate points between them every 15 degrees. */
		private void drawPoints(GuiGraphics graphics) {
			int y = POINTS_Y + degreesHeight + iconsSize.value().addedHeight;
			boolean shadow = hasShadow();
			boolean showIntermediate = showIntermediatePoint.value();

			for (int step = 0; step < INTERMEDIATE_ANGLES.length; step++) {
				boolean cardinal = step % 3 == 0;
				if (!cardinal && !showIntermediate) continue;

				float difference = AngleStrip.difference(step * 15, yaw);
				if (!AngleStrip.isVisible(difference)) continue;

				float x = AngleStrip.position(difference, WIDTH);
				int pointColor = ARGB.color(AngleStrip.alpha(x, WIDTH), color);

				if (cardinal) {
					CachedLabel label = CARDINALS[step / 3];
					label.draw(graphics, x - label.width() * CARDINAL_SCALE / 2, y, CARDINAL_SCALE, pointColor, shadow);
				} else {
					CachedLabel label = INTERMEDIATE_ANGLES[step];
					int lineY = y + 2;
					// same shape as the "|" glyph scaled by (1, 0.75)
					shapes.rect(x - 1, lineY, x, lineY + 5.25f, pointColor, shadow, 1, 0.75f);
					label.draw(graphics, x - label.width() * ANGLE_SCALE / 2, lineY + 8, ANGLE_SCALE, pointColor, shadow);
				}
			}

			shapes.submitShapes(graphics);
		}

		/** Same shape as the "▼" glyph scaled by (1, 0.5). */
		private void drawMarker(GuiGraphics graphics) {
			float x = WIDTH / 2f - 3;
			float y = degreesHeight;

			// all the shadows first, so they never cover a row of the marker
			if (hasShadow()) addMarkerRows(x + 1, y + 0.5f, ARGB.scaleRGB(color, 0.25f));
			addMarkerRows(x, y, color);

			shapes.submitShapes(graphics);
		}

		private void addMarkerRows(float x, float y, int rowColor) {
			for (int row = 0; row < 3; row++) {
				shapes.rect(x + row, y + row, x + 5 - row, y + row + 1, rowColor, false, 0, 0);
			}
		}

		private void drawSurroundings(GuiGraphics graphics, LocalPlayer player) {
			DeltaTracker deltaTracker = MINECRAFT.getDeltaTracker();
			Vec3 position = player.getPosition(deltaTracker.getGameTimeDeltaPartialTick(true));

			if (showMobs.value()) {
				addMobs(LivingEntitiesTickable.getMobEntities(), deltaTracker, position);
			} else if (showTamedEntitiesPoint.value()) {
				addMobs(showOnlyPets.value() ? LivingEntitiesTickable.getPetsEntities() : LivingEntitiesTickable.getTamedEntities(), deltaTracker, position);
			}
			if (overrideLocatorBar.value()) addLocatorBarWaypoints(player, deltaTracker);
			// the icons of both are in the same atlas: they are drawn at once
			icons.submitSprites(graphics);

			if (showXaerosMapWaypoints.value() && FlexMods.isXaeroMinimapLoaded())
				drawXaeroWaypoints(graphics, position);
			if (showJourneyMapWaypoints.value() && FlexMods.isJourneyMapLoaded())
				drawJourneyMapWaypoints(graphics, position);
		}

		/** The angle between where the player looks and a point. */
		private float differenceTo(Vec3 playerPosition, double x, double z) {
			float angle = (float) -Math.toDegrees(Math.atan2(x - playerPosition.x(), z - playerPosition.z()));
			return AngleStrip.difference(angle, yaw);
		}

		private void drawXaeroWaypoints(GuiGraphics graphics, Vec3 playerPosition) {
			IconsPlace place = iconsSize.value().xaero;
			Font font = MINECRAFT.font;
			Matrix3x2fStack pose = graphics.pose();

			for (XaeroWaypoint waypoint : xaeroWaypoints) {
				float difference = differenceTo(playerPosition, waypoint.x(), waypoint.z());
				if (!AngleStrip.isVisible(difference)) continue;

				float x = AngleStrip.position(difference, WIDTH);
				int alpha = AngleStrip.alpha(x, WIDTH);
				int textWidth = font.width(waypoint.initials());

				pose.pushMatrix();
				pose.translate(x - textWidth / 2f, place.y() + degreesHeight);
				pose.scale(place.scale());
				graphics.fill(-2, -1, textWidth + 1, font.lineHeight - 1, ARGB.color(alpha / 2, waypoint.color()));
				graphics.drawString(font, waypoint.initials(), 0, 0, ARGB.color(alpha, FlexColors.WHITE), hasShadow());
				pose.popMatrix();
			}
		}

		private void drawJourneyMapWaypoints(GuiGraphics graphics, Vec3 playerPosition) {
			IconsPlace place = iconsSize.value().journeyMap;
			Matrix3x2fStack pose = graphics.pose();

			for (JourneyMapWaypoint waypoint : journeyMapWaypoints) {
				float difference = differenceTo(playerPosition, waypoint.x(), waypoint.z());
				if (!AngleStrip.isVisible(difference)) continue;

				float x = AngleStrip.position(difference, WIDTH);
				ResourceLocation icon = waypoint.icon();
				int iconWidth = waypoint.iconWidth();
				int iconHeight = waypoint.iconHeight();
				if (icon == null || !resourceExists(icon)) {
					icon = JOURNEYMAP_DEFAULT_ICON;
					iconWidth = JOURNEYMAP_DEFAULT_ICON_SIZE;
					iconHeight = JOURNEYMAP_DEFAULT_ICON_SIZE;
				}

				pose.pushMatrix();
				pose.translate(x - iconWidth * place.scale() / 2, place.y() + degreesHeight);
				pose.scale(place.scale());
				graphics.blit(RenderPipelines.GUI_TEXTURED, icon, 0, 0, 0, 0, iconWidth, iconHeight, iconWidth, iconHeight,
					ARGB.color(AngleStrip.alpha(x, WIDTH), waypoint.color()));
				pose.popMatrix();
			}
		}

		private void addLocatorBarWaypoints(LocalPlayer player, DeltaTracker deltaTracker) {
			Entity cameraEntity = MINECRAFT.getCameraEntity();
			if (cameraEntity == null) return;

			IconsPlace place = iconsSize.value().locatorBar;
			float y = place.y() + degreesHeight;
			float size = ICON_SIZE * place.scale();
			Level level = cameraEntity.level();
			TextureAtlas atlas = QuadBatch.guiAtlas();

			// MC_COPY net.minecraft.client.gui.contextualbar.LocatorBarRenderer.render
			PartialTickSupplier partialTickSupplier = entity -> deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(entity));

			player.connection.getWaypointManager().forEachWaypoint(cameraEntity, waypoint -> {
				if (waypoint.id().left().map(uuid -> uuid.equals(cameraEntity.getUUID())).orElse(false)) return;
				float difference = (float) waypoint.yawAngleToCamera(level, MINECRAFT.gameRenderer.getMainCamera(), partialTickSupplier);
				if (!AngleStrip.isVisible(difference)) return;

				float position = AngleStrip.position(difference, WIDTH);
				float x = position - size / 2;
				int alpha = AngleStrip.alpha(position, WIDTH);

				Waypoint.Icon icon = waypoint.icon();
				WaypointStyle style = MINECRAFT.getWaypointStyles().get(icon.style);
				ResourceLocation sprite = style.sprite((float) Math.sqrt(waypoint.distanceSquared(cameraEntity)));
				int iconColor = icon.color.orElseGet(() -> waypoint.id().map(Compass::colorOf, Compass::colorOf));

				icons.sprite(atlas.getSprite(sprite), x, y, size, size, ARGB.color(alpha, iconColor));
				addPitchArrow(atlas, waypoint.pitchDirectionToCamera(level, MINECRAFT.gameRenderer, partialTickSupplier),
					x, y, place.scale(), ARGB.color(alpha, FlexColors.WHITE));
			});
		}

		private void addMobs(List<LivingEntitiesTickable.EntityTexture> mobs, DeltaTracker deltaTracker, Vec3 playerPosition) {
			if (mobs.isEmpty()) return;

			IconsPlace place = iconsSize.value().mobs;
			float y = place.y() + degreesHeight;
			float size = ICON_SIZE * place.scale();
			float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
			TextureAtlas atlas = QuadBatch.guiAtlas();
			GameRenderer renderer = MINECRAFT.gameRenderer;
			Camera camera = renderer.getMainCamera();
			// MC_COPY Partially copied from net.minecraft.client.renderer.GameRenderer.projectPointToScreen()
			projection.set(renderer.getProjectionMatrix(renderer.getFov(camera, 0, true)))
				.rotate(camera.rotation().conjugate(cameraRotation));
			Vec3 cameraPosition = camera.getPosition();

			for (LivingEntitiesTickable.EntityTexture mob : mobs) {
				Vec3 mobPosition = mob.entity().getPosition(partialTick);
				float difference = differenceTo(playerPosition, mobPosition.x(), mobPosition.z());
				if (!AngleStrip.isVisible(difference)) continue;

				float position = AngleStrip.position(difference, WIDTH);
				float x = position - size / 2;
				int iconColor = ARGB.color(AngleStrip.alpha(position, WIDTH), FlexColors.WHITE);

				icons.sprite(atlas.getSprite(mob.texture()), x, y, size, size, iconColor);
				addPitchArrow(atlas, pitchDirectionTo(mobPosition, cameraPosition), x, y, place.scale(), iconColor);
			}
		}

		/** Above or below an icon, when what it shows is higher or lower than what the player sees. */
		private void addPitchArrow(TextureAtlas atlas, TrackedWaypoint.PitchDirection pitch, float x, float y, float scale, int arrowColor) {
			if (pitch == TrackedWaypoint.PitchDirection.NONE) return;

			boolean down = pitch == TrackedWaypoint.PitchDirection.DOWN;
			ResourceLocation arrow = down ? LocatorBarRenderer.LOCATOR_BAR_ARROW_DOWN : LocatorBarRenderer.LOCATOR_BAR_ARROW_UP;
			int offset = down ? 8 : -4;

			icons.sprite(atlas.getSprite(arrow), x + scale, y + offset * scale, 7 * scale, 5 * scale, arrowColor);
		}

		/** What the game does for its locator bar, with a projection that is only computed once for all the mobs. */
		private TrackedWaypoint.PitchDirection pitchDirectionTo(Vec3 position, Vec3 cameraPosition) {
			projection.transformProject(
				(float) (position.x() - cameraPosition.x()),
				(float) (position.y() - cameraPosition.y()),
				(float) (position.z() - cameraPosition.z()),
				projected
			);

			boolean behind = projected.z > 1;
			float y = behind ? -projected.y : projected.y;

			if (y < -1) return TrackedWaypoint.PitchDirection.DOWN;
			if (y > 1) return TrackedWaypoint.PitchDirection.UP;
			if (behind && projected.y > 0) return TrackedWaypoint.PitchDirection.UP;
			if (behind && projected.y < 0) return TrackedWaypoint.PitchDirection.DOWN;
			return TrackedWaypoint.PitchDirection.NONE;
		}
	}

	/** The one the game gives to a waypoint that has none, from its id. */
	private static int colorOf(Object id) {
		return ARGB.setBrightness(ARGB.color(255, id.hashCode()), 0.9f);
	}
}
