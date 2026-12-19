package net.forscherfreunde.mod.registry;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.forscherfreunde.mod.ausruestung.*;
import net.forscherfreunde.mod.registry.block.ModBlocks;
import net.forscherfreunde.mod.registry.effekt.KombiEffekt;
import net.forscherfreunde.mod.registry.effekt.ModEffekte;
import net.forscherfreunde.mod.registry.trank.ModTraenke;
import net.forscherfreunde.mod.registry.item.ModFoodComponents;
import net.forscherfreunde.mod.registry.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.GlassBlock;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ToolItem;
import net.minecraft.util.math.intprovider.UniformIntProvider;

import java.util.ArrayList;
import java.util.List;

import static net.forscherfreunde.mod.registry.block.ModBlocks.AllTransparentBlocks;

public class Mod {

    //Item und Food Test
    public static void ItemHinzufuegen(String name) {
        ModItems.registerItem(name, new Item(new FabricItemSettings()));
    }
    public static void FoodItemHinzufuegen(String name, int Hunger, float HungerModifizierer) {
        ModItems.registerItem(name, new Item(new FabricItemSettings().food(ModFoodComponents.erstelleEssensItem(Hunger, HungerModifizierer))));
    }

    //Essen mit Effekt - effekt z.B. "schnelligkeit", "sprungkraft" oder ein eigener Kombi-Effekt
    public static void EssenMitEffektHinzufuegen(String name, int Hunger, float HungerModifizierer, String effekt, int sekunden) {
        EssenMitEffektHinzufuegen(name, Hunger, HungerModifizierer, effekt, sekunden, 1);
    }
    public static void EssenMitEffektHinzufuegen(String name, int Hunger, float HungerModifizierer, String effekt, int sekunden, int stufe) {
        ModItems.registerItem(name, new Item(new FabricItemSettings().food(
                ModFoodComponents.erstelleEssenMitEffekt(Hunger, HungerModifizierer, ModEffekte.HoleEffekt(effekt), sekunden, stufe))));
    }

    //Tränke - zutat ist das Item, das man im Braustand in einen Seltsamen Trank gibt (z.B. "ruby" oder "sugar")
    public static void TrankHinzufuegen(String name, String effekt, int sekunden, String zutat) {
        TrankHinzufuegen(name, effekt, sekunden, 1, zutat);
    }
    public static void TrankHinzufuegen(String name, String effekt, int sekunden, int stufe, String zutat) {
        ModTraenke.registriereTrank(name, ModEffekte.HoleEffekt(effekt), sekunden, stufe, zutat);
    }

    //Eigener Kombi-Effekt aus mehreren Effekten (alle Stufe 1). Für Stufen: JSON-Datei im Ordner effekte/ benutzen.
    public static void KombiEffektHinzufuegen(String name, String... effekte) {
        List<KombiEffekt.TeilEffekt> teile = new ArrayList<>();
        for (String effekt : effekte) {
            teile.add(new KombiEffekt.TeilEffekt(ModEffekte.HoleMinecraftEffekt(effekt), 1));
        }
        ModEffekte.registriereKombiEffekt(name, StatusEffectCategory.BENEFICIAL, null, teile);
    }

    //Block Test
    public static void BlockHinzufuegen(String name, float strength,
                                        int leuchtlevel) {
        ModBlocks.registerBlock(name, new Block(FabricBlockSettings
                .copyOf(Blocks.IRON_BLOCK).strength(strength)
                .luminance(leuchtlevel).requiresTool()));
    }

    public static void ErzBlockHinzufuegen(String name, float strength, int leuchtlevel) {
        ModBlocks.registerBlock(name, new ExperienceDroppingBlock(FabricBlockSettings.copyOf(Blocks.IRON_ORE).requiresTool()
                .luminance(leuchtlevel).strength(strength), UniformIntProvider.create(2, 5)));
    }

    public static void TransparentenBlockHinzufuegen(String name, float strength, int leuchtlevel)
    {
        Block BLOCK = new GlassBlock(FabricBlockSettings
                .copyOf(Blocks.GLASS)
                .luminance(leuchtlevel)
                .requiresTool()
                .strength(strength)
                .nonOpaque());
        ModBlocks.registerBlock(name, BLOCK);

        AllTransparentBlocks.push(BLOCK);
    }

    //Werkzeuge/Waffen Test
    public static void SpitzhackeHinzufuegen(String name, AusruestungsMaterial material, int AngriffsSchaden, float AngriffsGeschwindigkeit) {
        ToolItem spitzhacke = new CustomPickaxe(material, AngriffsSchaden, AngriffsGeschwindigkeit, new FabricItemSettings());
        ModItems.registerItem(name, spitzhacke);
    }

    public static void AxtHinzufuegen(String name, AusruestungsMaterial material, int AngriffsSchaden, float AngriffsGeschwindigkeit) {
        ToolItem axt = new CustomAxe(material, AngriffsSchaden, AngriffsGeschwindigkeit, new FabricItemSettings());
        ModItems.registerItem(name, axt);
    }

    public static void SchaufelHinzufuegen(String name, AusruestungsMaterial material, int AngriffsSchaden, float AngriffsGeschwindigkeit) {
        ToolItem schaufel = new CustomShovel(material, AngriffsSchaden, AngriffsGeschwindigkeit, new FabricItemSettings());
        ModItems.registerItem(name, schaufel);
    }

    public static void FeldhackeHinzufuegen(String name, AusruestungsMaterial material, int AngriffsSchaden, float AngriffsGeschwindigkeit) {
        ToolItem feldhacke = new CustomHoe(material, AngriffsSchaden, AngriffsGeschwindigkeit, new FabricItemSettings());
        ModItems.registerItem(name, feldhacke);
    }

    public static void SchwertHinzufuegen(String name, AusruestungsMaterial material, int AngriffsSchaden, float AngriffsGeschwindigkeit) {
        ToolItem schwert = new CustomSword(material, AngriffsSchaden, AngriffsGeschwindigkeit, new FabricItemSettings());
        ModItems.registerItem(name, schwert);
    }

    //Rüstung Test
    public static void RuestungHinzufuegen(String name, ModRuestungsMaterial material, ArmorItem.Type type) {
        ArmorItem armorItem = new ArmorItem(material, type, new FabricItemSettings());
        ModItems.registerItem(name, armorItem);
    }

//    Monster und Tiere Test


    //Allgemeine Funktionen - getter
    public static Item HoleItem(String name) {
        return ModItems.GetItem(name);
    }
    public static List<Block> GetAllTransparentBlocks() {return AllTransparentBlocks;}
}
