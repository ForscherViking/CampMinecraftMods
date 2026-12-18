package net.forscherfreunde.mod.registry.schild;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.forscherfreunde.mod.TestMod;
import net.forscherfreunde.mod.registry.Mod;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*
 * Alles, was der Client für eigene Schilde braucht. Wird von TestModClient aufgerufen.
 *
 * Normalerweise bräuchte jeder Schild drei Dinge von Hand:
 *   1. ein Item-Modell (JSON) mit "builtin/entity" und den Positionen in der Hand,
 *   2. ein zweites Modell für die "Blocken"-Haltung,
 *   3. einen eigenen Renderer, der das 3D-Schild-Modell mit der Textur zeichnet.
 * Das erledigen wir hier automatisch für jeden Schild aus Mod.SchildHinzufuegen(...).
 */
public class SchildClient {

    public static void registriereSchilde() {
        Set<Identifier> modellIds = new HashSet<>();

        for (Map.Entry<String, Item> eintrag : Mod.GetAllSchilde().entrySet()) {
            String name = eintrag.getKey();
            Item schild = eintrag.getValue();

            // 3D-Modell mit eigener Textur zeichnen
            BuiltinItemRendererRegistry.INSTANCE.register(schild, new SchildRenderer(name));

            // "blocking" = 1, solange der Spieler mit dem Schild blockt -> Blocken-Haltung
            ModelPredicateProviderRegistry.register(schild, new Identifier("blocking"),
                    (stack, world, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F);

            modellIds.add(new Identifier(TestMod.MOD_ID, "item/" + name));
        }

        // Item-Modelle direkt im Code erzeugen -> keine JSON-Datei nötig.
        // Wir erben die Positionen vom normalen Minecraft-Schild.
        ModelLoadingPlugin.register(plugin -> plugin.resolveModel().register(context -> {
            if (!modellIds.contains(context.id())) {
                return null;
            }
            return JsonUnbakedModel.deserialize("""
                    {
                      "parent": "minecraft:item/shield",
                      "overrides": [
                        { "predicate": { "blocking": 1 }, "model": "minecraft:item/shield_blocking" }
                      ]
                    }
                    """);
        }));
    }
}
