package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.xray.XrayState;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class XrayBlockStateMixin {
	@Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
	private void shaderzen$xray(CallbackInfoReturnable<RenderShape> callback) {
		BlockState state = (BlockState) (Object) this;
		if (XrayState.shouldHide(state)) {
			callback.setReturnValue(RenderShape.INVISIBLE);
		}
	}
}
