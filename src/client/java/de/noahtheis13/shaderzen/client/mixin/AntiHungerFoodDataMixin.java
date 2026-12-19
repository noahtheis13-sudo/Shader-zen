package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.AntiHungerState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class AntiHungerFoodDataMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void shaderzen$preventHungerTick(ServerPlayer player, CallbackInfo callback) {
		if (AntiHungerState.shouldPreventHunger(player)) {
			callback.cancel();
		}
	}
}
