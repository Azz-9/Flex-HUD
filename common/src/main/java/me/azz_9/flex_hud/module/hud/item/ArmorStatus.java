package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import me.azz_9.flex_hud.client.modules.hud.DisplayMode;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.image.ItemImg;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.config.ConfigEntry;

/**
 * What the player wears and holds, with the durability or the number of each item. All in one box, or each one in its
 * own, that the player moves where they want.
 */
public final class ArmorStatus extends TextHudModule {

	private static final int ITEM_GAP = 1;
	private static final int VERTICAL_GAP = 1;
	private static final Length COLUMN_GAP = Length.px(VERTICAL_GAP);
	private static final Length ROW_GAP = Length.px(4);

	private final ConfigEntry<Boolean> showHelmet = config().boolEntry("showHelmet", true);
	private final ConfigEntry<Boolean> showChestplate = config().boolEntry("showChestplate", true);
	private final ConfigEntry<Boolean> showLeggings = config().boolEntry("showLeggings", true);
	private final ConfigEntry<Boolean> showBoots = config().boolEntry("showBoots", true);
	private final ConfigEntry<Boolean> showHeldItem = config().boolEntry("showHeldItem", true);
	private final ConfigEntry<Boolean> showOffHandItem = config().boolEntry("showOffHandItem", true);
	private final ConfigEntry<Boolean> showArrows = config().boolEntry("showArrowsWhenBowInHand", true);
	private final ConfigEntry<Boolean> separateArrowTypes = config().boolEntry("separateArrowTypes", false);
	private final ConfigEntry<Boolean> showDurabilityBar = config().boolEntry("showDurabilityBar", false);
	private final ConfigEntry<DurabilityType> durabilityType = config().enumEntry("durabilityType", DurabilityType.PERCENTAGE);
	private final ConfigEntry<DisplayMode> displayMode = config().enumEntry("displayMode", DisplayMode.VERTICAL);
	private final ConfigEntry<Alignment> alignment = config().enumEntry("alignment", Alignment.AUTO);
	private final ConfigEntry<Boolean> independent = config().boolEntry("moveEachPiecesIndependently", false);

	/** One for each {@link Piece}, in the same order as the boxes. */
	private final List<ItemLine> lines = Arrays.stream(Piece.values()).map(piece -> new ItemLine(ITEM_GAP)).toList();

	/** Whether each line is in its own box; null before they are in any. */
	private @Nullable Boolean split;

	public ArmorStatus() {
		super("armor_status", Arrays.stream(Piece.values())
				.map(piece -> HudPlacement.at(2, -30 + piece.ordinal() * (ItemImg.SIZE + VERTICAL_GAP), START, CENTER))
				.toList());
	}

	private boolean isUsed(Piece piece) {
		return switch (piece) {
			case HELMET -> showHelmet.value();
			case CHESTPLATE -> showChestplate.value();
			case LEGGINGS -> showLeggings.value();
			case BOOTS -> showBoots.value();
			case MAIN_HAND -> showHeldItem.value();
			case OFF_HAND -> showOffHandItem.value();
			case ARROWS -> showArrows.value();
			case SPECTRAL_ARROWS, TIPPED_ARROWS -> showArrows.value() && separateArrowTypes.value();
		};
	}

	@Override
	protected List<HudBox> usedBoxes() {
		if (!independent.value()) return List.of(box());
		List<HudBox> used = new ArrayList<>();
		for (Piece piece : Piece.VALUES) {
			if (isUsed(piece)) used.add(boxes().get(piece.ordinal()));
		}
		return used;
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected void update(HudContext context) {
		arrange();

		LocalPlayer player = context.preview() ? null : MINECRAFT.player;
		boolean inWorld = MINECRAFT.level != null;
		boolean withArrows = player == null
				|| isUsed(Piece.MAIN_HAND) && shootsArrows(player.getMainHandItem())
				|| isUsed(Piece.OFF_HAND) && shootsArrows(player.getOffhandItem());

		for (Piece piece : Piece.VALUES) {
			ItemLine line = lines.get(piece.ordinal());
			if (!isUsed(piece) || piece.isArrow() && !withArrows) {
				line.hide();
			} else if (inWorld) {
				show(line, piece, player, context);
			} else {
				// there are no items outside of a world
				setColor(line.text(), textColor(context));
				line.show(ItemStack.EMPTY, translate(piece.nameKey));
			}
		}
	}

	private static boolean shootsArrows(ItemStack stack) {
		return stack.is(Items.BOW) || stack.is(Items.CROSSBOW);
	}

	/** @param player null for an example */
	private void show(ItemLine line, Piece piece, @Nullable LocalPlayer player, HudContext context) {
		ItemStack stack = player == null || piece.isArrow() ? PlaceholderStacks.of(piece.example.get()) : piece.stackOf(player);
		if (stack.isEmpty()) {
			line.hide();
			return;
		}

		line.setUsageShown(showDurabilityBar.value());
		// not the stack itself: an unbreakable item has a durability too
		if (PlaceholderStacks.of(stack.getItem()).isDamageableItem()) {
			setColor(line.text(), ARGB.opaque(stack.getBarColor()));
			line.show(stack, switch (durabilityType.value()) {
				case NO -> "";
				case PERCENTAGE -> ItemUtils.getDurabilityPercentage(stack);
				case VALUE -> String.valueOf(ItemUtils.getDurabilityValue(stack));
			});
		} else {
			setColor(line.text(), textColor(context));
			line.show(stack, String.valueOf(player == null ? stack.getMaxStackSize() : count(piece, stack, player.getInventory())));
		}
	}

	private int count(Piece piece, ItemStack stack, Inventory inventory) {
		if (!piece.isArrow()) return ItemUtils.getStackCount(stack, inventory);
		if (separateArrowTypes.value()) return ItemUtils.getItemCount(piece.example.get(), inventory);
		return ItemUtils.getItemCount(Items.ARROW, inventory)
				+ ItemUtils.getItemCount(Items.SPECTRAL_ARROW, inventory)
				+ ItemUtils.getItemCount(Items.TIPPED_ARROW, inventory);
	}

	/** Puts the lines in the boxes the player asked for, with the items on the side of the closest edge of the window. */
	private void arrange() {
		boolean apart = independent.value();
		if (split == null || split != apart) {
			split = apart;
			for (HudBox box : boxes()) box.content().removeAll();
			for (int i = 0; i < lines.size(); i++) boxes().get(apart ? i : 0).content().add(lines.get(i));
		}

		boolean vertical = apart || displayMode.value() == DisplayMode.VERTICAL;
		Div content = box().content();
		content.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, vertical ? FlexDirection.COLUMN : FlexDirection.ROW)
				.set(StyleProperties.ALIGN_ITEMS, vertical ? alignment.value().toAlignItems(box().getAnchorX()) : AlignItems.START)
				.set(StyleProperties.GAP, vertical ? COLUMN_GAP : ROW_GAP);
		boolean itemAfterText = vertical && isInRightHalf(box());
		for (int i = 0; i < lines.size(); i++) {
			lines.get(i).setItemAfterText(apart ? isInRightHalf(boxes().get(i)) : itemAfterText);
		}
	}

	private static boolean isInRightHalf(HudBox box) {
		// half a pixel more: a box in the middle stays on the same side when its width changes
		return box.getX() + box.getScaledWidth() / 2 > MINECRAFT.getWindow().getGuiScaledWidth() / 2.0 + 0.5;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showHelmet).label(label("show_helmet")));
		options.add(BooleanOption.builder(showChestplate).label(label("show_chestplate")));
		options.add(BooleanOption.builder(showLeggings).label(label("show_leggings")));
		options.add(BooleanOption.builder(showBoots).label(label("show_boots")));
		options.add(BooleanOption.builder(showHeldItem).label(label("show_held_item")));
		options.add(BooleanOption.builder(showOffHandItem).label(label("show_off_hand_item")));
		BooleanOption arrowsOption = options.add(BooleanOption.builder(showArrows).label(label("show_arrows")));
		options.add(BooleanOption.builder(separateArrowTypes).label(label("separate_arrow_types")).dependsOn(arrowsOption));
		options.add(BooleanOption.builder(showDurabilityBar).label(label("show_durability_bar")));
		options.add(EnumOption.builder(durabilityType).label(label("show_durability")));
		BooleanOption independentOption = options.add(BooleanOption.builder(independent).label(label("move_each_pieces_independently")));
		EnumOption<DisplayMode> modeOption = options.add(EnumOption.builder(displayMode).label(label("orientation")).dependsOn(independentOption, false));
		options.add(EnumOption.builder(alignment).label(label("alignment"))
				.dependsOn(independentOption, false)
				.dependsOn(modeOption, DisplayMode.VERTICAL));
	}

	/** The order is the one of the boxes in the config file: it cannot change. */
	private enum Piece {
		HELMET("helmet", () -> Items.DIAMOND_HELMET),
		CHESTPLATE("chestplate", () -> Items.DIAMOND_CHESTPLATE),
		LEGGINGS("leggings", () -> Items.DIAMOND_LEGGINGS),
		BOOTS("boots", () -> Items.DIAMOND_BOOTS),
		MAIN_HAND("main_hand", () -> Items.BOW),
		OFF_HAND("offhand", () -> Items.SHIELD),
		ARROWS("arrows", () -> Items.ARROW),
		SPECTRAL_ARROWS("spectral_arrows", () -> Items.SPECTRAL_ARROW),
		TIPPED_ARROWS("tipped_arrows", () -> Items.TIPPED_ARROW);

		private static final Piece[] VALUES = values();

		private final String nameKey;
		/** The items may not be registered yet when the module is created. */
		private final Supplier<Item> example;

		Piece(String name, Supplier<Item> example) {
			this.nameKey = "flex_hud.armor_status.piece." + name;
			this.example = example;
		}

		private boolean isArrow() {
			return ordinal() >= ARROWS.ordinal();
		}

		private ItemStack stackOf(LocalPlayer player) {
			return switch (this) {
				case HELMET -> player.getItemBySlot(EquipmentSlot.HEAD);
				case CHESTPLATE -> player.getItemBySlot(EquipmentSlot.CHEST);
				case LEGGINGS -> player.getItemBySlot(EquipmentSlot.LEGS);
				case BOOTS -> player.getItemBySlot(EquipmentSlot.FEET);
				case MAIN_HAND -> player.getMainHandItem();
				case OFF_HAND -> player.getOffhandItem();
				case ARROWS, SPECTRAL_ARROWS, TIPPED_ARROWS -> ItemStack.EMPTY;
			};
		}
	}
}
