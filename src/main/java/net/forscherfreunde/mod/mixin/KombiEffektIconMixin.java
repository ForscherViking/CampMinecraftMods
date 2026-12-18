package net.forscherfreunde.mod.mixin;

import net.forscherfreunde.mod.registry.effekt.KombiEffekt;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.StatusEffectSpriteManager;
import net.minecraft.entity.effect.StatusEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
 * Hat ein Kombi-Effekt kein eigenes Bild (textures/mob_effect/<name>.png),
 * zeigen wir einfach das Bild seines ersten Teil-Effekts statt dem lila-schwarzen Fehlerbild.
 */
@Mixin(StatusEffectSpriteManager.class)
public abstract class KombiEffektIconMixin {
    @Inject(method = "getSprite", at = @At("RETURN"), cancellable = true)
    private void forscherfreunde$ersatzBild(StatusEffect effect, CallbackInfoReturnable<Sprite> cir) {
        if (effect instanceof KombiEffekt kombi
                && cir.getReturnValue().getContents().getId().equals(MissingSprite.getMissingSpriteId())
                && !kombi.getTeilEffekte().isEmpty()) {
            cir.setReturnValue(((StatusEffectSpriteManager) (Object) this).getSprite(kombi.getTeilEffekte().get(0).effekt()));
        }
    }
}
