package me.azz_9.flex_hud.screen.custom;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifier;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers.ResolvedModifier;
import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.screen.custom.ContentModel.ChromaColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.ConditionElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.GradientColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.InlineElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.StaticColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleState;
import me.azz_9.flex_hud.screen.custom.ContentModel.TextElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.VariableElement;

/** Where the elements of a content are on its line, in pixels from its start, and what they look like. */
final class ContentLayout {

	static final int CHIP_PADDING = 4;
	static final int MODIFIER_PADDING = 4;
	static final int MODIFIER_GAP = 6;
	private static final int ADD_GAP = 5;
	static final int ADD_WIDTH = 8;

	/**
	 * An element of the content. A letter is only its label; a variable and a condition are in a box, the chip.
	 *
	 * @param modifiers those of a variable, one after the other in its chip
	 * @param add where the button that adds a modifier is, from the start of the piece
	 */
	record Piece(InlineElement element, int x, int width, Component label, List<Part> modifiers, int add) {

		boolean isChip() {
			return !(element instanceof TextElement);
		}

		int end() {
			return x + width;
		}
	}

	/** A modifier in the chip of its variable, {@code x} being from the start of the chip. */
	record Part(Component label, int x, int width, Component description) {
	}

	/** What the pointer is on. */
	enum Target {
		ELEMENT,
		MODIFIER,
		ADD_MODIFIER
	}

	/** @param modifier the index of the modifier, or -1 */
	record Hit(int index, Target target, int modifier) {
	}

	private final List<Piece> pieces = new ArrayList<>();
	private final List<@Nullable Integer> colors = new ArrayList<>();
	private final int width;

	ContentLayout(ContentModel model, Font font) {
		int x = 0;
		for (InlineElement element : model.elements()) {
			Piece piece = createPiece(element, x, font);
			pieces.add(piece);
			x += piece.width();
		}
		width = x;

		Map<GradientColorLayer, Span> gradients = new HashMap<>();
		for (Piece piece : pieces) colors.add(color(piece, gradients));
	}

	List<Piece> pieces() {
		return pieces;
	}

	int width() {
		return width;
	}

	/** The position of the caret when it is before the element of this index, or after the last one. */
	int caretX(int index) {
		return index < pieces.size() ? pieces.get(index).x() : width;
	}

	/** Where the caret goes when the player clicks here: on the side of the element that is the closest. */
	int caretAt(double x) {
		for (int i = 0; i < pieces.size(); i++) {
			Piece piece = pieces.get(i);
			if (x < piece.x() + piece.width() / 2.0) return i;
		}
		return pieces.size();
	}

	@Nullable Hit hit(double x) {
		for (int i = 0; i < pieces.size(); i++) {
			Piece piece = pieces.get(i);
			if (x < piece.x() || x >= piece.end()) continue;
			if (!(piece.element() instanceof VariableElement)) return new Hit(i, Target.ELEMENT, -1);

			double inside = x - piece.x();
			if (inside >= piece.add()) return new Hit(i, Target.ADD_MODIFIER, -1);
			for (int j = 0; j < piece.modifiers().size(); j++) {
				Part part = piece.modifiers().get(j);
				if (part.x() <= inside && inside < part.x() + part.width()) return new Hit(i, Target.MODIFIER, j);
			}
			return new Hit(i, Target.ELEMENT, -1);
		}
		return null;
	}

	/** In ARGB. It changes with the time when it is the one of the rainbow. */
	int color(int index) {
		Integer color = colors.get(index);
		return color == null ? ChromaColorTickable.getColor() : color;
	}

	// ---------------------------------------------------------------- pieces

	private static Piece createPiece(InlineElement element, int x, Font font) {
		Style style = styleOf(element.style());
		return switch (element) {
			case TextElement text -> {
				Component label = styled(text.text(), style);
				yield new Piece(element, x, Math.max(1, font.width(label)), label, List.of(), 0);
			}
			case VariableElement variable -> createVariable(variable, x, style, font);
			case ConditionElement condition -> {
				Component label = styled(Component.translatable("flex_hud.create_module_screen.editor.condition_chip").getString()
						+ " " + describe(condition.condition())
						+ " -> " + condition.content().visibleText(), style);
				yield new Piece(element, x, font.width(label) + 2 * CHIP_PADDING, label, List.of(), 0);
			}
		};
	}

	private static Piece createVariable(VariableElement variable, int x, Style style, Font font) {
		Component name = styled(variable.variable().getName().getString(), style);
		int end = CHIP_PADDING + font.width(name);
		List<Part> parts = new ArrayList<>();
		for (ResolvedModifier<?, ?> modifier : variable.modifiers()) {
			Modifier.UiMetadata metadata = modifier.modifier().uiMetadata();
			String key = modifier.modifier().key();
			String arguments = metadata.displayFormatter().apply(modifier.arguments());
			Component label = styled(metadata.getName(key).getString() + (arguments.isBlank() ? "" : "(" + arguments + ")"), style);

			int start = end + (parts.isEmpty() ? CHIP_PADDING : MODIFIER_GAP);
			Part part = new Part(label, start, font.width(label) + 2 * MODIFIER_PADDING, metadata.getDescription(key));
			parts.add(part);
			end = part.x() + part.width();
		}
		int add = end + ADD_GAP;
		return new Piece(variable, x, add + ADD_WIDTH + CHIP_PADDING, name, parts, add);
	}

	private static Component styled(String text, Style style) {
		return Component.literal(text).setStyle(style);
	}

	/** The obfuscated texts can be read here: they are being written. */
	private static Style styleOf(StyleState style) {
		return Style.EMPTY
				.withBold(style.bold())
				.withItalic(style.italic())
				.withUnderlined(style.underline())
				.withStrikethrough(style.strikethrough());
	}

	static String describe(CustomCondition.Condition condition) {
		return condition.displayText(connector -> connectorName(connector).getString());
	}

	static Component connectorName(CustomCondition.Connector connector) {
		return Component.translatable("flex_hud.create_module_screen.editor.condition_connector." + connector.key());
	}

	// ---------------------------------------------------------------- colors

	/** What a gradient goes through. */
	private record Span(int start, int end) {
	}

	/** Null for the rainbow. */
	private @Nullable Integer color(Piece piece, Map<GradientColorLayer, Span> gradients) {
		List<ColorLayer> layers = piece.element().style().colorLayers();
		if (layers.isEmpty()) return Colors.WHITE;
		return switch (layers.getLast()) {
			case StaticColorLayer color -> Colors.BLACK | color.rgb();
			case ChromaColorLayer chroma -> null;
			case GradientColorLayer gradient -> {
				Span span = gradients.computeIfAbsent(gradient, this::spanOf);
				float progress = (piece.x() + piece.width() / 2f - span.start()) / (span.end() - span.start());
				yield Colors.BLACK | CompiledCustomText.interpolateRgb(gradient.startColor(), gradient.endColor(), progress);
			}
		};
	}

	private Span spanOf(GradientColorLayer gradient) {
		List<Piece> colored = pieces.stream().filter(piece -> piece.element().style().colorLayers().contains(gradient)).toList();
		return new Span(colored.getFirst().x(), colored.getLast().end());
	}
}
