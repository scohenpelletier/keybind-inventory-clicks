package net.sophia.keybindmod;

import net.minecraft.client.input.KeyEvent;

public interface KeybindReleaseHandler {
	boolean keybindmod$onKeyReleased(KeyEvent event);
}
