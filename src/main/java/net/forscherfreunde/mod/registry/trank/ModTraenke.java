package net.forscherfreunde.mod.registry.trank;

import net.forscherfreunde.mod.TestMod;
import net.forscherfreunde.mod.registry.item.ModItems;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/*
 * Hier werden eure eigenen Tränke bei Minecraft angemeldet und ins Braustand-Rezept eingetragen.
 * Ihr müsst diese Klasse nicht anfassen - benutzt einfach Mod.TrankHinzufuegen(...) in der TestMod.
 *
 * Brauen geht so wie bei normalen Tränken:
 *   Wasserflasche + Netherwarze = Seltsamer Trank,  Seltsamer Trank + eure Zutat = euer Trank.
 * Wurf- und Verweiltränke (mit Schwarzpulver / Drachenatem) und Pfeile funktionieren automatisch.
 */
public class ModTraenke {

    // Alle eigenen Tränke, damit wir sie in den Creative-Tab legen können
    public static final List<Potion> trankListe = new ArrayList<>();

    public static Potion registriereTrank(String name, StatusEffect effekt, int sekunden, int stufe, String zutat) {
        String sauber = name.trim().toLowerCase(Locale.ROOT);
        if (stufe < 1) throw new IllegalArgumentException("Die Stufe beim Trank \"" + name + "\" muss 1 oder größer sein");

        // Der Name des Tranks im Spiel kommt aus der Sprachdatei: "item.minecraft.potion.effect.<name>"
        Potion trank = new Potion(sauber, new StatusEffectInstance(effekt, sekunden * 20, stufe - 1));
        Registry.register(Registries.POTION, new Identifier(TestMod.MOD_ID, sauber), trank);
        trankListe.add(trank);

        // Braustand: Seltsamer Trank + Zutat = unser Trank
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, HoleZutat(zutat, name), trank);
        return trank;
    }

    // Zutat suchen: zuerst eure eigenen Items ("ruby"), dann alle Minecraft-Items ("sugar", "minecraft:apple")
    private static Item HoleZutat(String zutat, String trankName) {
        Item eigenes = ModItems.GetItem(zutat);
        if (eigenes != null) return eigenes;
        String sauber = zutat.trim().toLowerCase(Locale.ROOT);
        // eigene Blöcke ("ruby_block") liegen unter unserem Mod-Namen
        Item item = Items.AIR;
        if (!sauber.contains(":") && Identifier.isValid(TestMod.MOD_ID + ":" + sauber)) {
            item = Registries.ITEM.get(new Identifier(TestMod.MOD_ID, sauber));
        }
        if (item == Items.AIR) {
            Identifier id = Identifier.tryParse(sauber);
            item = id == null ? Items.AIR : Registries.ITEM.get(id);
        }
        if (item == Items.AIR) {
            throw new IllegalArgumentException("Die Zutat \"" + zutat + "\" für den Trank \"" + trankName
                    + "\" gibt es nicht! Ist das Item weiter oben schon mit Mod.ItemHinzufuegen oder Mod.BlockHinzufuegen erstellt?");
        }
        return item;
    }

    // Für den Creative-Tab: normale Flasche, Wurftrank und Verweiltrank von jedem eigenen Trank
    public static List<ItemStack> alleTrankStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Potion trank : trankListe) {
            stacks.add(PotionUtil.setPotion(new ItemStack(Items.POTION), trank));
            stacks.add(PotionUtil.setPotion(new ItemStack(Items.SPLASH_POTION), trank));
            stacks.add(PotionUtil.setPotion(new ItemStack(Items.LINGERING_POTION), trank));
        }
        return stacks;
    }
}
