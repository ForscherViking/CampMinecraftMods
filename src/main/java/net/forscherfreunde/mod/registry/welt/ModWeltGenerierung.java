package net.forscherfreunde.mod.registry.welt;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.forscherfreunde.mod.TestMod;
import net.forscherfreunde.mod.registry.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.structure.rule.BlockMatchRuleTest;
import net.minecraft.structure.rule.TagMatchRuleTest;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.YOffset;
import net.minecraft.world.gen.blockpredicate.BlockPredicate;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.placementmodifier.*;
import net.minecraft.world.gen.stateprovider.BlockStateProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/*
 * Hier passiert die Magie, damit eure Blöcke von ganz alleine in der Welt auftauchen.
 *
 * Normalerweise braucht Minecraft dafür mehrere JSON-Dateien pro Block ("configured_feature" und "placed_feature").
 * Damit ihr das nicht machen müsst, bauen wir diese Dateien hier direkt im Code, jedes Mal wenn eine Welt lädt.
 * Ihr schreibt nur eine Zeile in TestMod - zum Beispiel:
 *
 *      Mod.ErzInDerWeltVerteilen("ruby_ore", "oberwelt", 8, 6, -64, 32);
 *
 * Wichtig: Minecraft baut nur NEUE Chunks mit euren Blöcken. Also eine neue Welt anlegen
 * oder weit weg laufen, wo ihr noch nie wart!
 */
public class ModWeltGenerierung {

    // Alle Welt-Merkmale (so heißen "Features" auf Deutsch), die wir in jede neue Welt einbauen
    private static final Map<RegistryKey<PlacedFeature>, PlacedFeature> ALLE_MERKMALE = new HashMap<>();
    private static int zaehler = 0;
    private static boolean eingerichtet = false;

    // Erze: Adern aus dem Block, versteckt im Stein
    public static void erzVerteilen(String blockName, String wo, int adernProChunk, int bloeckeProAder,
                                    int minHoehe, int maxHoehe) {
        Block block = findeBlock(blockName);
        pruefe(adernProChunk >= 1, "adernProChunk muss mindestens 1 sein (bei \"" + blockName + "\")");
        pruefe(bloeckeProAder >= 1 && bloeckeProAder <= 64, "bloeckeProAder muss zwischen 1 und 64 liegen (bei \"" + blockName + "\")");
        pruefe(minHoehe < maxHoehe, "minHoehe muss kleiner als maxHoehe sein (bei \"" + blockName + "\")");

        // In welchen Steinen darf das Erz stecken? In allen: normaler Stein, Tiefenschiefer, Netherrack und Endstein.
        List<OreFeatureConfig.Target> ziele = List.of(
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.STONE_ORE_REPLACEABLES), block.getDefaultState()),
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), block.getDefaultState()),
                OreFeatureConfig.createTarget(new TagMatchRuleTest(BlockTags.BASE_STONE_NETHER), block.getDefaultState()),
                OreFeatureConfig.createTarget(new BlockMatchRuleTest(Blocks.END_STONE), block.getDefaultState())
        );

        ConfiguredFeature<?, ?> erzAder = new ConfiguredFeature<>(Feature.ORE, new OreFeatureConfig(ziele, bloeckeProAder));
        PlacedFeature platzierung = new PlacedFeature(RegistryEntry.of(erzAder), List.of(
                CountPlacementModifier.of(adernProChunk),                       // so oft pro Chunk versuchen
                SquarePlacementModifier.of(),                                   // irgendwo im Chunk verteilen
                HeightRangePlacementModifier.uniform(YOffset.fixed(minHoehe), YOffset.fixed(maxHoehe)), // zwischen diesen Höhen
                BiomePlacementModifier.of()                                     // nur im passenden Biom
        ));

        merkmalHinzufuegen(blockName + "_erz", wo, GenerationStep.Feature.UNDERGROUND_ORES, platzierung);
    }

    // Fundstücke: kleine Grüppchen aus dem Block, die oben auf dem Boden liegen (wie Blumen oder Kürbisse)
    public static void oberflaecheVerteilen(String blockName, String wo, int seltenheit, int bloeckeProFundstelle) {
        Block block = findeBlock(blockName);
        pruefe(seltenheit >= 1, "seltenheit muss mindestens 1 sein (bei \"" + blockName + "\")");
        pruefe(bloeckeProFundstelle >= 1, "bloeckeProFundstelle muss mindestens 1 sein (bei \"" + blockName + "\")");

        // Ein einzelner Block darf nur in die Luft gesetzt werden, und darunter muss fester Boden sein
        Vec3i darunter = Direction.DOWN.getVector();
        RegistryEntry<PlacedFeature> einzelnerBlock = PlacedFeatures.createEntry(
                Feature.SIMPLE_BLOCK,
                new SimpleBlockFeatureConfig(BlockStateProvider.of(block)),
                BlockPredicate.bothOf(BlockPredicate.IS_AIR, BlockPredicate.hasSturdyFace(darunter, Direction.UP)));

        // Eine Fundstelle: mehrere Versuche um einen Punkt herum (wie ein Blumenfeld)
        ConfiguredFeature<?, ?> fundstelle = new ConfiguredFeature<>(Feature.RANDOM_PATCH,
                new RandomPatchFeatureConfig(bloeckeProFundstelle * 8, 3, 1, einzelnerBlock));

        PlacedFeature platzierung = new PlacedFeature(RegistryEntry.of(fundstelle), List.of(
                RarityFilterPlacementModifier.of(seltenheit),                   // nur in jedem X-ten Chunk
                SquarePlacementModifier.of(),
                HeightmapPlacementModifier.of(Heightmap.Type.WORLD_SURFACE_WG), // ganz oben auf den Boden
                BiomePlacementModifier.of()
        ));

        merkmalHinzufuegen(blockName + "_fundstelle", wo, GenerationStep.Feature.VEGETAL_DECORATION, platzierung);
    }

    // ************************************************************************************************
    // Ab hier: Technik, die ihr nicht anfassen müsst

    private static void merkmalHinzufuegen(String name, String wo, GenerationStep.Feature schritt, PlacedFeature platzierung) {
        einrichten();
        zaehler++;
        RegistryKey<PlacedFeature> schluessel = RegistryKey.of(RegistryKeys.PLACED_FEATURE,
                new Identifier(TestMod.MOD_ID, name + "_" + zaehler));
        ALLE_MERKMALE.put(schluessel, platzierung);
        BiomeModifications.addFeature(welcheBiome(wo), schritt, schluessel);
    }

    // "oberwelt", "nether", "ende" oder der Name eines Bioms wie "desert", "forest", "cherry_grove"
    private static Predicate<BiomeSelectionContext> welcheBiome(String wo) {
        String text = wo.toLowerCase().trim();
        switch (text) {
            case "oberwelt": case "overworld": return BiomeSelectors.foundInOverworld();
            case "nether": return BiomeSelectors.foundInTheNether();
            case "ende": case "end": return BiomeSelectors.foundInTheEnd();
            case "überall": case "ueberall": return BiomeSelectors.all();
        }
        Identifier biomName = Identifier.tryParse(text);
        pruefe(biomName != null, "\"" + wo + "\" ist kein gültiger Ort. Nimm \"oberwelt\", \"nether\", \"ende\" oder einen Biom-Namen wie \"desert\"");
        RegistryKey<Biome> biom = RegistryKey.of(RegistryKeys.BIOME, biomName);
        return BiomeSelectors.includeByKey(biom);
    }

    private static Block findeBlock(String blockName) {
        Block block = ModBlocks.GetBlock(blockName);
        if (block != null) return block;

        // Kein eigener Block? Dann vielleicht ein normaler Minecraft-Block wie "diamond_ore"
        Identifier id = Identifier.tryParse(blockName);
        if (id != null && Registries.BLOCK.containsId(id)) return Registries.BLOCK.get(id);

        throw new IllegalArgumentException("Den Block \"" + blockName + "\" gibt es nicht! "
                + "Ist der Name richtig geschrieben, und steht die Zeile, die den Block hinzufügt, WEITER OBEN in TestMod?");
    }

    private static void pruefe(boolean ok, String fehler) {
        if (!ok) throw new IllegalArgumentException(fehler);
    }

    // Jedes Mal, wenn Minecraft eine Welt lädt, legen wir unsere Merkmale in die Liste, bevor die Biome sie suchen
    private static void einrichten() {
        if (eingerichtet) return;
        eingerichtet = true;
        DynamicRegistrySetupCallback.EVENT.register(registries ->
                registries.<PlacedFeature>getOptional(RegistryKeys.PLACED_FEATURE).ifPresent(liste -> {
                    for (Map.Entry<RegistryKey<PlacedFeature>, PlacedFeature> merkmal : ALLE_MERKMALE.entrySet()) {
                        Registry.register(liste, merkmal.getKey(), merkmal.getValue());
                    }
                }));
    }
}
