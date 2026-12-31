package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.joml.Matrix3x2fStack;

import me.azz_9.flex_hud.client.config.ConfigRegistry;
import me.azz_9.flex_hud.client.gui.components.config.entries.ColorButtonEntry;
import me.azz_9.flex_hud.client.gui.components.config.entries.CyclingButtonEntry;
import me.azz_9.flex_hud.client.gui.components.config.entries.ToggleButtonEntry;
import me.azz_9.flex_hud.client.gui.screens.AbstractConfigurationScreen;
import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText;
import me.azz_9.flex_hud.client.modules.hud.AbstractTextModule;

public class CustomModule extends AbstractTextModule {

	private CompiledCustomText compiledText = CompiledCustomText.compile("");
	private String text;

	private String name;

	private CustomModule(String name, String text) {
		super(CustomModuleRegistry.nameToId(name), 0, 0, AnchorPosition.START, AnchorPosition.START);
		// custom modules are enabled by default when created
		this.enabled.setDefaultValue(true);
		this.enabled.setValue(true);

		this.name = name;
		this.text = text;
	}

	/** @throws IllegalStateException if there is already a module of that name */
	public static CustomModule fromText(String id, String text) {
		// before its options take the place of those of the other module
		CustomModuleRegistry.checkNotRegistered(CustomModuleRegistry.nameToId(id));
		CustomModule module = new CustomModule(id, text);

		module.replaceCompiledText(CompiledCustomText.compile(text));

		module.init();
		return module;
	}

	@Override
	public void init() {
		setHeight(MINECRAFT.font.lineHeight);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		if (shouldNotRender()) {
			return;
		}

		CompiledCustomText.RenderData renderData = compiledText.getRenderData();
		setWidth(renderData.width());

		Matrix3x2fStack matrices = graphics.pose();
		matrices.pushMatrix();
		matrices.translate(getRoundedX(), getRoundedY());
		matrices.scale(getScale());

		drawBackground(graphics);

		graphics.text(
				MINECRAFT.font,
				renderData.text(),
				0, 0,
				renderData.hasOwnColors() ? 0xffffffff : getColor(),
				shadow.getValue()
		);

		matrices.popMatrix();
	}

	@Override
	public Component getName() {
		return Component.literal(name);
	}

	public void update(String name, String text) {
		String newId = CustomModuleRegistry.nameToId(name);
		if (!getID().equals(newId)) {
			ConfigRegistry.renameModule(getID(), newId);
			setId(newId);
		}

		this.name = name;
		this.text = text;
		replaceCompiledText(CompiledCustomText.compile(text));
		init();
	}

	public String getText() {
		return text;
	}

	public void recompile() {
		replaceCompiledText(CompiledCustomText.compile(text));
	}

	public void unload() {
		compiledText.close();
	}

	private void replaceCompiledText(CompiledCustomText newCompiledText) {
		CompiledCustomText oldCompiledText = compiledText;
		compiledText = newCompiledText;
		oldCompiledText.close();
	}

	@Override
	public AbstractConfigurationScreen getConfigScreen(Screen parent) {
		return new AbstractConfigurationScreen(getName(), parent) {
			@Override
			protected void initContent() {
				if (MINECRAFT.getLanguageManager().getSelected().equals("fr_fr")) {
					buttonWidth = 160;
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
								.build()
				);
			}
		};
	}
}
