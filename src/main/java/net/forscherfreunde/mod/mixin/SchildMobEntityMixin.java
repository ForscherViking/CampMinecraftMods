package net.forscherfreunde.mod.mixin;

import net.forscherfreunde.mod.ausruestung.CustomSchild;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/*
 * Wenn ein Monster mit Axt (z.B. ein Vindicator) zuschlägt, soll es auch eigene Schilde kurz ausschalten.
 * Nicht anfassen!
 */
@Mixin(MobEntity.class)
public abstract class SchildMobEntityMixin {

    @Redirect(method = "disablePlayerShield", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean forscherfreunde$auchEigeneSchilde(ItemStack stack, Item item) {
        return stack.isOf(item) || stack.getItem() instanceof CustomSchild;
    }

    @Redirect(method = "disablePlayerShield", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/ItemCooldownManager;set(Lnet/minecraft/item/Item;I)V"))
    private void forscherfreunde$auchEigeneSchildeAusschalten(ItemCooldownManager manager, Item item, int dauer,
                                                              PlayerEntity player, ItemStack mobStack, ItemStack playerStack) {
        manager.set(item, dauer);
        if (playerStack.getItem() instanceof CustomSchild) {
            manager.set(playerStack.getItem(), dauer);
        }
    }
}
