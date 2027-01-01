package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import java.util.List;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.client.tickables.RaycastTickable;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudModule;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;

/** The sign the player looks at, even from far away. */
public final class SignReader extends HudModule implements TickableModule {

	private final SignElement element = new SignElement();
	private @Nullable Sign sign;

	public SignReader() {
		super("sign_reader", HudPlacement.at(2, 60, START, CENTER));
		box().content().add(element);
	}

	@Override
	public void tick() {
		sign = lookedAt();
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || sign != null && MINECRAFT.level != null);
	}

	@Override
	protected void update(HudContext context) {
		element.show(context.preview() ? example() : sign);
	}

	private static Sign example() {
		return new Sign(SignShape.STANDING, getSignTexture(WoodType.OAK), false, List.of(
			Component.empty(),
			Component.translatable("flex_hud.sign_reader.placeholder_content")
		), DyeColor.BLACK.getTextColor(), null);
	}

	private static @Nullable Sign lookedAt() {
		if (MINECRAFT.player == null || MINECRAFT.level == null || MINECRAFT.getCameraEntity() == null) return null;
		if (!(RaycastTickable.getHitResult() instanceof BlockHitResult hit)) return null;
		Block block = MINECRAFT.level.getBlockState(hit.getBlockPos()).getBlock();
		if (!(block instanceof SignBlock signBlock)) return null;
		if (!(MINECRAFT.level.getBlockEntity(hit.getBlockPos()) instanceof SignBlockEntity entity)) return null;

		boolean hanging = block instanceof CeilingHangingSignBlock || block instanceof WallHangingSignBlock;
		boolean front = entity.isFacingFrontText(MINECRAFT.player);
		SignText text = entity.getText(front);
		// as on the sign block, black glowing text gets a light outline to stay readable
		Integer outlineColor = text.hasGlowingText() ? AbstractSignRenderer.getDarkColor(text) : null;

		return new Sign(
			hanging ? SignShape.HANGING : SignShape.STANDING,
			hanging ? getHangingSignTexture(signBlock.type()) : getSignTexture(signBlock.type()),
			front,
			List.of(text.getMessages(false)),
			text.getColor().getTextColor(),
			outlineColor
		);
	}

	static ResourceLocation getSignTexture(WoodType woodType) {
		return textureOf(Sheets.getSignMaterial(woodType).texture());
	}

	static ResourceLocation getHangingSignTexture(WoodType woodType) {
		return textureOf(Sheets.getHangingSignMaterial(woodType).texture());
	}

	private static ResourceLocation textureOf(ResourceLocation sprite) {
		return sprite.withPrefix("textures/").withSuffix(".png");
	}

	/** @param outlineColor null when the text does not glow */
	private record Sign(
		SignShape shape,
		ResourceLocation texture,
		boolean front,
		List<Component> lines,
		int textColor,
		@Nullable Integer outlineColor
	) {
	}

	/** Where each side is in the texture of the sign, in pixels of this texture, and how it is drawn. */
	private enum SignShape {
		STANDING(24, 12, 4, 2, 2, 28, 2, 4, 10),
		HANGING(14, 10, 4.5f, 2, 14, 18, 14, 5, 9);

		private static final int TEXTURE_WIDTH = 64;
		private static final int TEXTURE_HEIGHT = 32;

		private final int width;
		private final int height;
		private final int textureWidth;
		private final int textureHeight;
		private final float frontU;
		private final float frontV;
		private final float backU;
		private final float backV;
		private final int firstLineY;
		private final int lineHeight;

		SignShape(int width, int height, float scale, int frontU, int frontV, int backU, int backV, int firstLineY, int lineHeight) {
			this.width = Math.round(width * scale);
			this.height = Math.round(height * scale);
			this.textureWidth = Math.round(TEXTURE_WIDTH * scale);
			this.textureHeight = Math.round(TEXTURE_HEIGHT * scale);
			this.frontU = frontU * scale;
			this.frontV = frontV * scale;
			this.backU = backU * scale;
			this.backV = backV * scale;
			this.firstLineY = firstLineY;
			this.lineHeight = lineHeight;
		}
	}

	/** The side of the sign and its lines, that may glow: no text of Flex Lib has the outline of the signs. */
	private static final class SignElement extends FlexElement {
		private @Nullable Sign shown;

		private void show(@Nullable Sign sign) {
			shown = sign;
			if (sign == null) return;
			declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(sign.shape().width))
				.set(StyleProperties.HEIGHT, Length.px(sign.shape().height));
		}

		@Override
		public void render(GuiGraphics graphics, float opacity) {
			super.render(graphics, opacity);
			if (shown == null) return;
			SignShape shape = shown.shape();

			PoseStack pose = graphics.pose();
			pose.pushPose();
			pose.translate(contentBox().roundedX(), contentBox().roundedY(), 0);
			graphics.blit(RenderType::guiTextured, shown.texture(), 0, 0,
				shown.front() ? shape.frontU : shape.backU, shown.front() ? shape.frontV : shape.backV,
				shape.width, shape.height, shape.textureWidth, shape.textureHeight,
				FlexColors.WHITE);
			renderLines(graphics, shown);
			pose.popPose();
		}

		private static void renderLines(GuiGraphics graphics, Sign sign) {
			Font font = MINECRAFT.font;
			// those of the signs have no alpha in this version of the game
			int textColor = ARGB.opaque(sign.textColor());
			int y = sign.shape().firstLineY;
			for (Component line : sign.lines()) {
				int x = (sign.shape().width - font.width(line)) / 2;
				// the outline takes a single color, even where the line has its own colors
				if (sign.outlineColor() != null) {
					font.drawInBatch8xOutline(line.getVisualOrderText(), x, y, textColor, sign.outlineColor(),
						graphics.pose().last().pose(), graphics.bufferSource, LightTexture.FULL_BRIGHT);
				} else {
					FlexGraphics.text(graphics, font, line.getVisualOrderText(), x, y, textColor, false);
				}
				y += sign.shape().lineHeight;
			}
		}
	}
}
