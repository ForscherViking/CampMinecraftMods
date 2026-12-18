package net.forscherfreunde.mod.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.forscherfreunde.mod.TestMod;
import net.forscherfreunde.mod.registry.block.ModBlocks;
import net.forscherfreunde.mod.registry.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.data.server.loottable.BlockLootTableGenerator;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LeafEntry;
import net.minecraft.loot.entry.LootPoolEntry;
import net.minecraft.loot.function.ApplyBonusLootFunction;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;

public class ModLootTableProvider extends FabricBlockLootTableProvider {
    public ModLootTableProvider(FabricDataOutput dataOutput) {
        super(dataOutput);
    }

    @Override
    public void generate() {
        addDrop(ModBlocks.GetBlock("ruby_block"));
        addDrop(ModBlocks.GetBlock("ruby_glass"));
        addDrop(ModBlocks.GetBlock("ruby_stairs"));
        addDrop(ModBlocks.GetBlock("ruby_fence"));
        addDrop(ModBlocks.GetBlock("ruby_fence_gate"));

        //Stufen und Türen brauchen eine eigene Regel (doppelte Stufe gibt 2 zurück, Tür nur 1 statt 2)
        addDrop(ModBlocks.GetBlock("ruby_slab"), slabDrops(ModBlocks.GetBlock("ruby_slab")));
        addDrop(ModBlocks.GetBlock("ruby_door"), doorDrops(ModBlocks.GetBlock("ruby_door")));

        addDrop(ModBlocks.GetBlock("ruby_ore"), copperLikeOreDrops(ModBlocks.GetBlock("ruby_ore"), ModItems.GetItem("ruby")));

    }

    public LootTable.Builder copperLikeOreDrops(Block drop, Item item) {
        return BlockLootTableGenerator.dropsWithSilkTouch(drop, (LootPoolEntry.Builder)this.applyExplosionDecay(drop,
                ((LeafEntry.Builder)
                        ItemEntry.builder(item)
                                .apply(SetCountLootFunction
                                        .builder(UniformLootNumberProvider
                                                .create(2.0f, 5.0f))))
                        .apply(ApplyBonusLootFunction
                                .oreDrops(Enchantments.FORTUNE))));
    }
}
