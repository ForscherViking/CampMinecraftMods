package net.forscherfreunde.mod.mixin;

import net.forscherfreunde.mod.ausruestung.CustomSchild;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/*
 * Minecraft prüft an manchen Stellen fest "ist das der normale Schild?".
 * Damit eigene Schilde genauso funktionieren, biegen wir diese Stellen hier um:
 *  - Schilde nutzen sich beim Blocken ab und können kaputtgehen
 *  - Eine Axt kann den eigenen Schild kurz ausschalten (Abklingzeit)
 * Nicht anfassen!
 */
@Mixin(PlayerEntity.class)
public abstract class SchildPlayerEntityMixin {

    @Redirect(method = "damageShield", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean forscherfreunde$auchEigeneSchildeAbnutzen(ItemStack stack, Item item) {
        return stack.isOf(item) || stack.getItem() instanceof CustomSchild;
    }

    @Redirect(method = "disableShield", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/ItemCooldownManager;set(Lnet/minecraft/item/Item;I)V"))
    private void forscherfreunde$auchEigeneSchildeAusschalten(ItemCooldownManager manager, Item item, int dauer) {
        manager.set(item, dauer);
        ItemStack aktiv = ((PlayerEntity) (Object) this).getActiveItem();
        if (aktiv.getItem() instanceof CustomSchild) {
            manager.set(aktiv.getItem(), dauer);
        }
    }
}
