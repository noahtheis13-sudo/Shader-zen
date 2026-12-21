package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.HitboxState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class HitboxEntityMixin {
	@Inject(
			method = "makeBoundingBox(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;",
			at = @At("RETURN"),
			cancellable = true
	)
	private void shaderzen$scaleOwnerHitbox(Vec3 position, CallbackInfoReturnable<AABB> callback) {
		AABB original = callback.getReturnValue();
		AABB scaled = HitboxState.apply((Entity) (Object) this, original);
		if (scaled != original) {
			callback.setReturnValue(scaled);
		}
	}
}
