package de.noahtheis13.shaderzen.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import de.noahtheis13.shaderzen.client.InvMoveState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class InvMoveMixin extends ClientInput {
	@Inject(method = "tick", at = @At("TAIL"))
	private void shaderzen$inventoryMovement(CallbackInfo callback) {
		Minecraft minecraft = Minecraft.getInstance();
		Screen screen = minecraft.gui.screen();
		if (!InvMoveState.enabled()
				|| !(screen instanceof AbstractContainerScreen)
				|| screen.getFocused() instanceof EditBox) {
			return;
		}
		Options options = minecraft.options;
		boolean forward = isDown(options.keyUp);
		boolean backward = isDown(options.keyDown);
		boolean left = isDown(options.keyLeft);
		boolean right = isDown(options.keyRight);
		keyPresses = new Input(
				forward,
				backward,
				left,
				right,
				isDown(options.keyJump),
				isDown(options.keyShift),
				isDown(options.keySprint)
		);
		moveVector = new Vec2(impulse(left, right), impulse(forward, backward)).normalized();
	}

	private static boolean isDown(KeyMapping mapping) {
		InputConstants.Key key = ((KeyMappingAccessor) (Object) mapping).shaderzen$key();
		return key.getType() == InputConstants.Type.KEYBOARD && InputConstants.isKeyDown(key.getValue());
	}

	private static float impulse(boolean positive, boolean negative) {
		if (positive == negative) {
			return 0.0F;
		}
		return positive ? 1.0F : -1.0F;
	}
}
