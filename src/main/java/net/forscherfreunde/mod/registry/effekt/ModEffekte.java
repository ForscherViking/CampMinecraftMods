package net.forscherfreunde.mod.registry.effekt;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.forscherfreunde.mod.TestMod;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/*
 * Hier wohnen alle Effekte: die normalen aus Minecraft (mit deutschen Namen) und eure eigenen Kombi-Effekte.
 * Ihr müsst diese Klasse nicht anfassen.
 *
 * Effekt-Namen, die ihr in Mod.EssenMitEffektHinzufuegen, Mod.TrankHinzufuegen und in JSON-Dateien benutzen könnt:
 *  - die deutschen Namen aus der Liste unten, z.B. "schnelligkeit" oder "sprungkraft"
 *  - die englischen Minecraft-Namen, z.B. "speed" oder "jump_boost"
 *  - eure eigenen Kombi-Effekte, z.B. "superheld"
 */
public class ModEffekte {

    // Deutscher Name -> Minecraft-Name
    private static final Map<String, String> DEUTSCHE_NAMEN = new LinkedHashMap<>();
    static {
        DEUTSCHE_NAMEN.put("schnelligkeit", "speed");
        DEUTSCHE_NAMEN.put("langsamkeit", "slowness");
        DEUTSCHE_NAMEN.put("eile", "haste");
        DEUTSCHE_NAMEN.put("abbaulähmung", "mining_fatigue");
        DEUTSCHE_NAMEN.put("abbaulaehmung", "mining_fatigue");
        DEUTSCHE_NAMEN.put("stärke", "strength");
        DEUTSCHE_NAMEN.put("staerke", "strength");
        DEUTSCHE_NAMEN.put("heilung", "instant_health");
        DEUTSCHE_NAMEN.put("schaden", "instant_damage");
        DEUTSCHE_NAMEN.put("sprungkraft", "jump_boost");
        DEUTSCHE_NAMEN.put("übelkeit", "nausea");
        DEUTSCHE_NAMEN.put("uebelkeit", "nausea");
        DEUTSCHE_NAMEN.put("regeneration", "regeneration");
        DEUTSCHE_NAMEN.put("resistenz", "resistance");
        DEUTSCHE_NAMEN.put("feuerresistenz", "fire_resistance");
        DEUTSCHE_NAMEN.put("unterwasseratmung", "water_breathing");
        DEUTSCHE_NAMEN.put("unsichtbarkeit", "invisibility");
        DEUTSCHE_NAMEN.put("blindheit", "blindness");
        DEUTSCHE_NAMEN.put("nachtsicht", "night_vision");
        DEUTSCHE_NAMEN.put("hunger", "hunger");
        DEUTSCHE_NAMEN.put("schwäche", "weakness");
        DEUTSCHE_NAMEN.put("schwaeche", "weakness");
        DEUTSCHE_NAMEN.put("vergiftung", "poison");
        DEUTSCHE_NAMEN.put("gift", "poison");
        DEUTSCHE_NAMEN.put("verdorrung", "wither");
        DEUTSCHE_NAMEN.put("extraherzen", "health_boost");
        DEUTSCHE_NAMEN.put("absorption", "absorption");
        DEUTSCHE_NAMEN.put("sättigung", "saturation");
        DEUTSCHE_NAMEN.put("saettigung", "saturation");
        DEUTSCHE_NAMEN.put("leuchten", "glowing");
        DEUTSCHE_NAMEN.put("schweben", "levitation");
        DEUTSCHE_NAMEN.put("glück", "luck");
        DEUTSCHE_NAMEN.put("glueck", "luck");
        DEUTSCHE_NAMEN.put("pech", "unluck");
        DEUTSCHE_NAMEN.put("sanfter_fall", "slow_falling");
        DEUTSCHE_NAMEN.put("meereskraft", "conduit_power");
        DEUTSCHE_NAMEN.put("gunst_des_delfins", "dolphins_grace");
        DEUTSCHE_NAMEN.put("delfin", "dolphins_grace");
        DEUTSCHE_NAMEN.put("held_des_dorfes", "hero_of_the_village");
        DEUTSCHE_NAMEN.put("dunkelheit", "darkness");
    }

    // Alle eigenen Kombi-Effekte: Name -> Effekt
    private static final Map<String, StatusEffect> EIGENE_EFFEKTE = new HashMap<>();
    private static boolean dateienGeladen = false;

    // Sucht einen Effekt über seinen Namen. Gibt eine verständliche Fehlermeldung, wenn es ihn nicht gibt.
    public static StatusEffect HoleEffekt(String name) {
        ladeEffektDateien();
        String sauber = name.trim().toLowerCase(Locale.ROOT);
        StatusEffect eigener = EIGENE_EFFEKTE.get(sauber);
        if (eigener != null) return eigener;
        return HoleMinecraftEffekt(sauber);
    }

    // Nur die normalen Minecraft-Effekte (für die Teile eines Kombi-Effekts)
    public static StatusEffect HoleMinecraftEffekt(String name) {
        String sauber = name.trim().toLowerCase(Locale.ROOT);
        String minecraftName = DEUTSCHE_NAMEN.getOrDefault(sauber, sauber);
        Identifier id = Identifier.tryParse(minecraftName);
        StatusEffect effekt = id == null ? null : Registries.STATUS_EFFECT.get(id);
        if (effekt == null) {
            throw new IllegalArgumentException("Den Effekt \"" + name + "\" gibt es nicht! Erlaubt sind zum Beispiel: "
                    + String.join(", ", DEUTSCHE_NAMEN.keySet())
                    + (EIGENE_EFFEKTE.isEmpty() ? "" : " und eure eigenen: " + String.join(", ", EIGENE_EFFEKTE.keySet())));
        }
        return effekt;
    }

    // Einen Kombi-Effekt aus mehreren Effekten bauen und bei Minecraft anmelden
    public static StatusEffect registriereKombiEffekt(String name, StatusEffectCategory art, Integer farbe, List<KombiEffekt.TeilEffekt> teile) {
        String sauber = name.trim().toLowerCase(Locale.ROOT);
        if (teile.isEmpty()) {
            throw new IllegalArgumentException("Der Kombi-Effekt \"" + name + "\" braucht mindestens einen Effekt!");
        }
        if (EIGENE_EFFEKTE.containsKey(sauber)) {
            throw new IllegalArgumentException("Den Kombi-Effekt \"" + name + "\" gibt es schon zweimal!");
        }
        int endFarbe = farbe != null ? farbe : mischeFarben(teile);
        KombiEffekt effekt = new KombiEffekt(art, endFarbe, teile);
        Registry.register(Registries.STATUS_EFFECT, new Identifier(TestMod.MOD_ID, sauber), effekt);
        EIGENE_EFFEKTE.put(sauber, effekt);
        TestMod.LOGGER.info("Kombi-Effekt \"" + sauber + "\" mit " + teile.size() + " Effekten angemeldet");
        return effekt;
    }

    private static int mischeFarben(List<KombiEffekt.TeilEffekt> teile) {
        int r = 0, g = 0, b = 0;
        for (KombiEffekt.TeilEffekt t : teile) {
            int c = t.effekt().getColor();
            r += (c >> 16) & 0xFF; g += (c >> 8) & 0xFF; b += c & 0xFF;
        }
        int n = teile.size();
        return ((r / n) << 16) | ((g / n) << 8) | (b / n);
    }

    /*
     * Liest alle JSON-Dateien aus dem Ordner src/main/resources/effekte/ ein.
     * Der Dateiname ist der Name des Effekts: superheld.json -> "superheld".
     */
    public static void ladeEffektDateien() {
        if (dateienGeladen) return;
        dateienGeladen = true;

        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(TestMod.MOD_ID);
        if (mod.isEmpty()) return;

        for (Path ordner : mod.get().getRootPaths()) {
            Path effektOrdner = ordner.resolve("effekte");
            if (!Files.isDirectory(effektOrdner)) continue;
            List<Path> dateien;
            try (Stream<Path> s = Files.list(effektOrdner)) {
                dateien = s.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().toList();
            } catch (Exception e) {
                throw new RuntimeException("Konnte den Ordner effekte/ nicht lesen", e);
            }
            for (Path datei : dateien) {
                String dateiName = datei.getFileName().toString();
                String name = dateiName.substring(0, dateiName.length() - ".json".length());
                try (Reader reader = Files.newBufferedReader(datei)) {
                    leseEffektDatei(name, JsonParser.parseReader(reader).getAsJsonObject());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Fehler in effekte/" + dateiName + ": " + e.getMessage(), e);
                } catch (Exception e) {
                    throw new RuntimeException("Fehler in effekte/" + dateiName + " - ist die Datei richtiges JSON? Achte auf Kommas und Klammern! (" + e.getMessage() + ")", e);
                }
            }
        }
    }

    private static void leseEffektDatei(String name, JsonObject json) {
        // "art": "gut" oder "schlecht" (optional, Standard: gut)
        StatusEffectCategory art = StatusEffectCategory.BENEFICIAL;
        if (json.has("art")) {
            String a = json.get("art").getAsString().toLowerCase(Locale.ROOT);
            if (a.equals("schlecht")) art = StatusEffectCategory.HARMFUL;
            else if (a.equals("neutral")) art = StatusEffectCategory.NEUTRAL;
            else if (!a.equals("gut")) throw new IllegalArgumentException("\"art\" muss \"gut\", \"schlecht\" oder \"neutral\" sein, nicht \"" + a + "\"");
        }

        // "farbe": "#FFAA00" (optional, sonst werden die Farben der Teil-Effekte gemischt)
        Integer farbe = null;
        if (json.has("farbe")) {
            String f = json.get("farbe").getAsString().replace("#", "");
            try {
                farbe = Integer.parseInt(f, 16);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"farbe\" muss so aussehen: \"#FFAA00\"");
            }
        }

        // "effekte": [ { "effekt": "schnelligkeit", "stufe": 2 }, "nachtsicht", ... ]
        if (!json.has("effekte") || !json.get("effekte").isJsonArray()) {
            throw new IllegalArgumentException("Es fehlt die Liste \"effekte\": [ ... ]");
        }
        JsonArray liste = json.getAsJsonArray("effekte");
        List<KombiEffekt.TeilEffekt> teile = new ArrayList<>();
        for (JsonElement el : liste) {
            if (el.isJsonPrimitive()) {
                teile.add(new KombiEffekt.TeilEffekt(HoleMinecraftEffekt(el.getAsString()), 1));
            } else {
                JsonObject o = el.getAsJsonObject();
                if (!o.has("effekt")) throw new IllegalArgumentException("Jeder Eintrag braucht \"effekt\": \"...\"");
                int stufe = o.has("stufe") ? o.get("stufe").getAsInt() : 1;
                if (stufe < 1) throw new IllegalArgumentException("\"stufe\" muss 1 oder größer sein");
                teile.add(new KombiEffekt.TeilEffekt(HoleMinecraftEffekt(o.get("effekt").getAsString()), stufe));
            }
        }
        registriereKombiEffekt(name, art, farbe, teile);
    }
}
