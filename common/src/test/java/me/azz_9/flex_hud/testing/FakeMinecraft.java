package me.azz_9.flex_hud.testing;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.util.RandomSource;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;

import me.azz_9.flex_hud.CommonClass;
import sun.misc.Unsafe;

/**
 * The running game of the tests: a font whose characters are all {@value #CHAR_WIDTH} pixels wide, and a window. Everything
 * else is null: add what a test needs. No constructor runs, since the one of {@link Minecraft} starts the game.
 */
public final class FakeMinecraft extends Minecraft {

	public static final int CHAR_WIDTH = 6;

	private static final Unsafe UNSAFE = unsafe();

	private static @Nullable FakeMinecraft installed;

	private Window window;

	private FakeMinecraft() {
		super(null);
		throw new AssertionError("only allocated");
	}

	/** The game the mod sees from now on, the same for all the tests, with a window of this size in GUI pixels. */
	public static FakeMinecraft install(int guiWidth, int guiHeight) {
		if (installed == null) {
			FakeMinecraft game = allocate(FakeMinecraft.class);
			game.window = allocate(Window.class);
			UNSAFE.putObject(game, offset(Minecraft.class, "font"), new Font(new FixedWidthFont()));
			installed = game;
		}
		UNSAFE.putInt(installed.window, offset(Window.class, "guiScaledWidth"), guiWidth);
		UNSAFE.putInt(installed.window, offset(Window.class, "guiScaledHeight"), guiHeight);
		CommonClass.MINECRAFT = installed;
		return installed;
	}

	@Override
	public Window getWindow() {
		return window;
	}

	private record FixedWidthFont() implements Font.Provider, GlyphSource {
		@Override
		public GlyphSource glyphs(FontDescription description) {
			return this;
		}

		@Override
		public @Nullable EffectGlyph effect() {
			return null;
		}

		@Override
		public BakedGlyph getGlyph(int codepoint) {
			return new PlainGlyph();
		}

		@Override
		public BakedGlyph getRandomGlyph(RandomSource random, int width) {
			return new PlainGlyph();
		}
	}

	private record PlainGlyph() implements BakedGlyph {
		@Override
		public GlyphInfo info() {
			return GlyphInfo.simple(CHAR_WIDTH);
		}

		@Override
		public TextRenderable.@Nullable Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
			return null;
		}
	}

	// without the constructors

	private static Unsafe unsafe() {
		try {
			Field field = Unsafe.class.getDeclaredField("theUnsafe");
			field.setAccessible(true);
			return (Unsafe) field.get(null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static <T> T allocate(Class<T> type) {
		try {
			return type.cast(UNSAFE.allocateInstance(type));
		} catch (InstantiationException e) {
			throw new IllegalStateException(e);
		}
	}

	@SuppressWarnings("removal")
	private static long offset(Class<?> type, String field) {
		try {
			return UNSAFE.objectFieldOffset(type.getDeclaredField(field));
		} catch (NoSuchFieldException e) {
			throw new IllegalStateException(e);
		}
	}
}
