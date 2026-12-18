package net.sophia.keybindmod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@ModifyVariable(method = {"mouseClicked", "mouseReleased"}, at = @At("HEAD"), argsOnly = true) // get incoming MouseButtonEvent
	private MouseButtonEvent remapMouseButton(MouseButtonEvent event) {
        Minecraft mc = Minecraft.getInstance();

		// if attack keybind, return left click
        if (mc.options.keyAttack.matchesMouse(event)) {
            return new MouseButtonEvent(event.x(), event.y(), new MouseButtonInfo(0, event.modifiers()));
        }

		// if use keybind, return right click
        if (mc.options.keyUse.matchesMouse(event)) {
            return new MouseButtonEvent(event.x(), event.y(), new MouseButtonInfo(1, event.modifiers()));
        }

        return event;
    }

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true) // key pressed
    private void onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        int mappedButton = getMappedButton(event);
        
		// create new mouse event using button #
		if (mappedButton != -1) {
            MouseButtonEvent syntheticClick = createMouseEvent(mappedButton, event.modifiers());
            cir.setReturnValue(((AbstractContainerScreen<?>) (Object) this).mouseClicked(syntheticClick, false));
        }
    }

    @Inject(method = "keyReleased", at = @At("HEAD"), cancellable = true) // key pressed 
    private void onKeyReleased(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        int mappedButton = getMappedButton(event);

		// create new mouse event using button #
        if (mappedButton != -1) {
            MouseButtonEvent syntheticRelease = createMouseEvent(mappedButton, event.modifiers());
            cir.setReturnValue(((AbstractContainerScreen<?>) (Object) this).mouseReleased(syntheticRelease));
        }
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

		// grab mouse position based on window
        double mouseX = mc.mouseHandler.getScaledXPos(mc.getWindow());
        double mouseY = mc.mouseHandler.getScaledYPos(mc.getWindow());

        return new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, modifiers));
    }

}
