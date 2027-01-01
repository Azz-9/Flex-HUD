package me.azz_9.flex_hud.client.gui.undoManager;

import com.mojang.blaze3d.platform.InputConstants;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class UndoManager {
	private final Deque<Action> undoStack = new ArrayDeque<>();
	private final Deque<Action> redoStack = new ArrayDeque<>();

	public void addAction(Action action) {
		undoStack.push(action);
		redoStack.clear();
	}

	public void undo() {
		if (!undoStack.isEmpty()) {
			Action action = undoStack.pop();
			action.undo();
			redoStack.push(action);
		}
	}

	public void redo() {
		if (!redoStack.isEmpty()) {
			Action action = redoStack.pop();
			action.redo();
			undoStack.push(action);
		}
	}

	public boolean handleKeyPressed(int keyCode, int scanCode, int modifiers) {
		boolean control = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
		boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;

		if (!control) {
			return false;
		}

		boolean z = types(keyCode, scanCode, "z", InputConstants.KEY_Z);
		if (z && !shift) { // ctrl + z
			undo();
			return true;
		}

		if (z || types(keyCode, scanCode, "y", InputConstants.KEY_Y)) { // ctrl + y or ctrl + shift + z
			redo();
			return true;
		}

		return false;
	}

	/** Whether the key types this letter with the current keyboard layout, or is there on a QWERTY one if unknown. */
	private static boolean types(int keyCode, int scanCode, String letter, int qwertyKey) {
		String name = GLFW.glfwGetKeyName(keyCode, scanCode);
		return name != null ? name.equalsIgnoreCase(letter) : keyCode == qwertyKey;
	}
}
