package net.sophia.keybindmod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.sophia.keybindmod.KeybindReleaseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.blaze3d.platform.InputConstants;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen implements KeybindReleaseHandler {
    protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}
    
    @Unique private final boolean[] keybindmod$held = new boolean[2]; // [0]=attack, [1]=use
	@Unique private long keybindmod$lastPressTime;
	@Unique private int keybindmod$lastPressButton = -1;
    @Unique private double keybindmod$lastX = 0;
	@Unique private double keybindmod$lastY = 0;


	@ModifyVariable(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true) // get incoming MouseButtonEvent
	private MouseButtonEvent remapMouseButton(MouseButtonEvent event) {
        Minecraft mc = Minecraft.getInstance();

		// if attack keybind, return left click
        if (mc.options.keyAttack.matchesMouse(event)) {
            return new MouseButtonEvent(event.x(), event.y(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, event.modifiers()));
        }

		// if use keybind, return right click
        if (mc.options.keyUse.matchesMouse(event)) {
            return new MouseButtonEvent(event.x(), event.y(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, event.modifiers()));
        }

        return event;
    }

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true) // key pressed
    private void onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        int button = getMappedButton(event);
		if (button == -1) {
            return;
        }

        // swallow any auto-repeats, so holding down the keybind doesn't spam left-right click
		if (keybindmod$held[button]) {
			cir.setReturnValue(true);
			return;
		}

		keybindmod$held[button] = true;

        // check to see if this is a double click
		long now = Util.getMillis();
		boolean doubleClick = (button == keybindmod$lastPressButton) && (now - keybindmod$lastPressTime < 250L);
		keybindmod$lastPressTime = now;
		keybindmod$lastPressButton = button;

        // set return value to the fake mouse click
		var screen = (AbstractContainerScreen<?>) (Object) this;
		cir.setReturnValue(screen.mouseClicked(createMouseEvent(button, event.modifiers()), doubleClick));
    }

    @Override
	public boolean keybindmod$onKeyReleased(KeyEvent event) {
		int mappedButton = getMappedButton(event);

        // check to see if it's even one of the keybinds
		if (mappedButton == -1) {
			return false;
		}

        // otherwise, create new mouse event using button #
		keybindmod$held[mappedButton] = false; // you can now press the key again
		MouseButtonEvent syntheticRelease = createMouseEvent(mappedButton, event.modifiers());
		((AbstractContainerScreen<?>) (Object) this).mouseReleased(syntheticRelease);

		return true;
	}

    private int getMappedButton(KeyEvent event) {
        Minecraft mc = Minecraft.getInstance();

		// return left at attack keybind, right at use keybind
        if (mc.options.keyAttack.matches(event)) {
			return 0;
		} else if (mc.options.keyUse.matches(event)) { 
			return 1; 
		}

        return -1; // return -1 if neither
    }

    private MouseButtonEvent createMouseEvent(int button, int modifiers) {
        Minecraft mc = Minecraft.getInstance();

		// grab mouse position based on window, mouse button based on #
        double mouseX = mc.mouseHandler.getScaledXPos(mc.getWindow());
        double mouseY = mc.mouseHandler.getScaledYPos(mc.getWindow());
        int mouseButton = (button == 0) ? InputConstants.MOUSE_BUTTON_LEFT : InputConstants.MOUSE_BUTTON_RIGHT;

        return new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(mouseButton, modifiers));
    }

    @Override
    public void mouseMoved(double mx, double my) {
        double dx = mx - keybindmod$lastX;
        double dy = my - keybindmod$lastY;

        var screen = (AbstractContainerScreen<?>) (Object) this;

        // if attack keybind is held
        if (keybindmod$held[0]) {
		    screen.mouseDragged(createMouseEvent(0, 0), dx, dy);

        // else if it's the use keybind that's held
        } else if (keybindmod$held[1]) {
		    screen.mouseDragged(createMouseEvent(1, 0), dx, dy);
        }

        // update the last position
        keybindmod$lastX = mx;
        keybindmod$lastY = my;

    }

}
