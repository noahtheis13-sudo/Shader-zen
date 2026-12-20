package de.noahtheis13.shaderzen.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.noahtheis13.shaderzen.client.CritState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class AutoCritVisualMixin {
	@WrapOperation(
			method = "attackVisualEffects",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Player;playServerSideSound(Lnet/minecraft/sounds/SoundEvent;)V"
			)
	)
	private void shaderzen$suppressAutoCritSound(Player player, SoundEvent sound, Operation<Void> original) {
		if (!CritState.shouldSuppressSound(sound)) {
			original.call(player, sound);
		}
	}

	@WrapOperation(
			method = "attackVisualEffects",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Player;crit(Lnet/minecraft/world/entity/Entity;)V"
			)
	)
	private void shaderzen$suppressAutoCritParticles(Player player, Entity target, Operation<Void> original) {
		if (!CritState.shouldSuppressParticles()) {
			original.call(player, target);
		}
	}
}
