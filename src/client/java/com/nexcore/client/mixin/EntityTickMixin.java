package com.nexcore.client.mixin;

import com.nexcore.client.NexCoreState;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EntitySpeed: разгоняет того, на ком едет игрок (лошадь, волк, свинья...).
 * Модификатор снимается каждый тик, когда модуль выключен, — скорость
 * не «застревает» после выхода из мира.
 */
@Mixin(LivingEntity.class)
public abstract class EntityTickMixin {

	private static final Identifier ID = Identifier.fromNamespaceAndPath("nexcore", "entity_speed");

	@Inject(method = "baseTick()V", at = @At("TAIL"))
	private void nexcore$onBaseTick(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		Minecraft mc = Minecraft.getInstance();
		Entity vehicle = mc.player == null ? null : mc.player.getVehicle();
		if (vehicle != self) {
			return;
		}
		AttributeInstance attribute = self.getAttribute(Attributes.MOVEMENT_SPEED);
		if (attribute == null) {
			return;
		}
		if (NexCoreState.entitySpeed) {
			if (!attribute.hasModifier(ID)) {
				attribute.addTransientModifier(new AttributeModifier(
						ID, 1.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
		} else {
			attribute.removeModifier(ID);
		}
	}
}
