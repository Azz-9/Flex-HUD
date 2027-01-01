package me.azz_9.flex_hud.testing;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.User;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.util.RandomSource;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;

import me.azz_9.flex_hud.CommonClass;
import sun.misc.Unsafe;

/**
 * The running game of the tests: a font whose characters are all {@value #CHAR_WIDTH} pixels wide, a window and what
 * a screen of Flex Lib asks for. Everything else is null: add what a test needs. No constructor runs, since the one of {@link Minecraft} starts the game.
 */
public final class FakeMinecraft extends Minecraft {

	public static final int CHAR_WIDTH = 6;

	private static final Unsafe UNSAFE = unsafe();

	private static @Nullable FakeMinecraft installed;

	private Window window;
	private boolean shiftDown;
	private boolean controlDown;
	private int charWidth;

	private FakeMinecraft() {
		super(null);
		throw new AssertionError("only allocated");
	}

	/** The game the mod sees from now on, the same for all the tests, with a window of this size in GUI pixels. */
	public static FakeMinecraft install(int guiWidth, int guiHeight) {
		if (installed == null) {
			FakeMinecraft game = allocate(FakeMinecraft.class);
			game.window = allocate(Window.class);
			UNSAFE.putObject(game, offset(Minecraft.class, "font"), new Font(new FixedWidthFont(game)));
			UNSAFE.putObject(game, offset(Minecraft.class, "gui"), allocate(Gui.class));
			UNSAFE.putObject(game, offset(Minecraft.class, "mouseHandler"), allocate(FakeMouseHandler.class));
			UNSAFE.putObject(game, offset(Minecraft.class, "keyboardHandler"), allocate(FakeKeyboardHandler.class));
			UNSAFE.putObject(game, offset(Minecraft.class, "soundManager"), allocate(SilentSoundManager.class));
			UNSAFE.putObject(game, offset(Minecraft.class, "narrator"), allocate(SilentNarrator.class));
			UNSAFE.putObject(game, offset(Minecraft.class, "options"), fontOptions());
			try {
				Field instance = Minecraft.class.getDeclaredField("instance");
				instance.setAccessible(true);
				instance.set(null, game);
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException(e);
			}
			installed = game;
		}
		UNSAFE.putInt(installed.window, offset(Window.class, "guiScaledWidth"), guiWidth);
		UNSAFE.putInt(installed.window, offset(Window.class, "guiScaledHeight"), guiHeight);
		installed.holdKeys(false, false);
		installed.setCharWidth(CHAR_WIDTH);
		CommonClass.MINECRAFT = installed;
		return installed;
	}

	/** Only those that change the width of the texts. Neither has its name, that is not read. */
	private static Options fontOptions() {
		Options options = allocate(Options.class);
		UNSAFE.putObject(options, offset(Options.class, "forceUnicodeFont"), OptionInstance.createBoolean("", false));
		UNSAFE.putObject(options, offset(Options.class, "japaneseGlyphVariants"), OptionInstance.createBoolean("", false));
		return options;
	}

	/** The font of another resource pack, until the next {@link #install}. */
	public void setCharWidth(int width) {
		charWidth = width;
	}

	/** Until the next {@link #leaveWorld}, there is a world, of which nothing can be read. */
	public void enterWorld() {
		level = allocate(ClientLevel.class);
	}

	public void leaveWorld() {
		level = null;
	}

	@Override
	public Window getWindow() {
		return window;
	}

	@Override
	public User getUser() {
		return new User("Player", UUID.randomUUID(), "", Optional.empty(), Optional.empty());
	}

	@Override
	public InputType getLastInputType() {
		return InputType.MOUSE;
	}

	/** Until the next {@link #install}. */
	public void holdKeys(boolean shift, boolean control) {
		shiftDown = shift;
		controlDown = control;
	}

	@Override
	public boolean hasShiftDown() {
		return shiftDown;
	}

	@Override
	public boolean hasControlDown() {
		return controlDown;
	}

	@Override
	public TextInputManager textInputManager() {
		return allocate(FakeTextInputManager.class);
	}

	private static final class FakeTextInputManager extends TextInputManager {
		private FakeTextInputManager() {
			super(null);
		}

		@Override
		public void onTextInputFocusChange(Object owner, boolean focused) {
		}
	}

	/** With a clipboard of its own: the one of the computer is left alone. */
	private static final class FakeKeyboardHandler extends KeyboardHandler {
		private @Nullable String clipboard;

		private FakeKeyboardHandler() {
			super(null);
		}

		@Override
		public String getClipboard() {
			return clipboard == null ? "" : clipboard;
		}

		@Override
		public void setClipboard(String text) {
			clipboard = text;
		}
	}

	private static final class SilentNarrator extends GameNarrator {
		private SilentNarrator() {
			super(null);
		}

		@Override
		public boolean isActive() {
			return false;
		}
	}

	private static final class SilentSoundManager extends SoundManager {
		private SilentSoundManager() {
			super(null);
		}

		@Override
		public SoundEngine.PlayResult play(SoundInstance sound) {
			return SoundEngine.PlayResult.NOT_STARTED;
		}
	}

	/** The pointer is out of the window. */
	private static final class FakeMouseHandler extends MouseHandler {
		private FakeMouseHandler() {
			super(null);
		}

		@Override
		public double getScaledXPos(Window window) {
			return -1;
		}

		@Override
		public double getScaledYPos(Window window) {
			return -1;
		}
	}

	private record FixedWidthFont(FakeMinecraft game) implements Font.Provider, GlyphSource {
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
			return new PlainGlyph(game.charWidth);
		}

		@Override
		public BakedGlyph getRandomGlyph(RandomSource random, int width) {
			return new PlainGlyph(game.charWidth);
		}
	}

	private record PlainGlyph(int width) implements BakedGlyph {
		@Override
		public GlyphInfo info() {
			return GlyphInfo.simple(width);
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
