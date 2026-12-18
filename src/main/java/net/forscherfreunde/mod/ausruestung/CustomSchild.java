package net.forscherfreunde.mod.ausruestung;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;

/*
 * Ein eigener Schild. Funktioniert wie der normale Minecraft-Schild (rechte Maustaste = blocken),
 * kann aber eine eigene Haltbarkeit, eigene Reparatur-Zutaten und eine eigene Textur haben.
 *
 * Ihr müsst diese Klasse nicht anfassen - benutzt einfach Mod.SchildHinzufuegen(...) in der TestMod.
 */
public class CustomSchild extends ShieldItem {

    private final Item[] reparaturZutaten;

    public CustomSchild(Settings settings, Item... reparaturZutaten) {
        super(settings);
        this.reparaturZutaten = reparaturZutaten;
    }

    // Im Amboss reparierbar mit Holzbrettern (wie der normale Schild) oder mit den eigenen Reparatur-Zutaten
    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        for (Item zutat : reparaturZutaten) {
            if (zutat != null && ingredient.isOf(zutat)) {
                return true;
            }
        }
        return super.canRepair(stack, ingredient);
    }
}
