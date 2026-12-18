package net.forscherfreunde.mod.registry;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.forscherfreunde.mod.ausruestung.*;
import net.forscherfreunde.mod.registry.block.ModBlocks;
import net.forscherfreunde.mod.registry.item.ModFoodComponents;
import net.forscherfreunde.mod.registry.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WoodType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ToolItem;
import net.minecraft.util.math.intprovider.UniformIntProvider;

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

    //Bau-Blöcke: Treppen, Stufen, Zäune, Zauntore und Türen
    //Treppe, Stufe, Zaun und Zauntor sehen aus wie ihr Basis-Block und sind genauso hart und hell.
    //Wichtig: Den Basis-Block musst du VORHER mit Mod.BlockHinzufuegen erstellt haben!
    public static void TreppeHinzufuegen(String name, String basisBlock) {
        Block basis = HoleBasisBlock(basisBlock, name);
        ModBlocks.registerBlock(name, new StairsBlock(basis.getDefaultState(), FabricBlockSettings.copyOf(basis)));
    }

    public static void StufeHinzufuegen(String name, String basisBlock) {
        Block basis = HoleBasisBlock(basisBlock, name);
        ModBlocks.registerBlock(name, new SlabBlock(FabricBlockSettings.copyOf(basis)));
    }

    public static void ZaunHinzufuegen(String name, String basisBlock) {
        Block basis = HoleBasisBlock(basisBlock, name);
        ModBlocks.registerBlock(name, new FenceBlock(FabricBlockSettings.copyOf(basis)));
    }

    public static void ZauntorHinzufuegen(String name, String basisBlock) {
        Block basis = HoleBasisBlock(basisBlock, name);
        ModBlocks.registerBlock(name, new FenceGateBlock(FabricBlockSettings.copyOf(basis), WoodType.OAK));
    }

    //Türen brauchen eigene Bilder: name_top.png und name_bottom.png im Ordner textures/block
    //und name.png im Ordner textures/item. Die Tür lässt sich mit der Hand öffnen.
    public static void TuerHinzufuegen(String name, float strength, int leuchtlevel) {
        Block tuer = new DoorBlock(FabricBlockSettings
                .copyOf(Blocks.IRON_DOOR)
                .strength(strength)
                .luminance(leuchtlevel)
                .requiresTool()
                .nonOpaque(), BlockSetType.OAK);
        ModBlocks.registerBlock(name, tuer);

        AllTransparentBlocks.push(tuer);
    }

    //Hilfsfunktion: sucht den Basis-Block und erklärt freundlich, was fehlt
    private static Block HoleBasisBlock(String basisBlock, String neuerBlock) {
        Block basis = ModBlocks.GetBlock(basisBlock);
        if (basis == null) {
            throw new IllegalArgumentException("Für '" + neuerBlock + "' gibt es den Basis-Block '" + basisBlock
                    + "' noch nicht. Hast du ihn vorher mit Mod.BlockHinzufuegen erstellt? Achte auch auf Tippfehler!");
        }
        return basis;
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
