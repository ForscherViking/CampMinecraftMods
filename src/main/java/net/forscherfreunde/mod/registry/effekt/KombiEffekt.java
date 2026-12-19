package net.forscherfreunde.mod.registry.effekt;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.List;

/*
 * Ein KombiEffekt ist ein eigener Effekt, der mehrere normale Minecraft-Effekte auf einmal auslöst.
 * Beispiel: "superheld" = Schnelligkeit + Sprungkraft + Nachtsicht.
 *
 * Ihr müsst diese Klasse nicht anfassen! Eigene Kombi-Effekte baut ihr entweder
 *  - als JSON-Datei im Ordner src/main/resources/effekte/   (siehe superheld.json)
 *  - oder mit Mod.KombiEffektHinzufuegen(...) in der TestMod.
 *
 * So funktioniert es: Solange der KombiEffekt aktiv ist, gibt er dem Spieler immer wieder seine
 * Teil-Effekte, und zwar genau so lange, wie der KombiEffekt selbst noch läuft.
 */
public class KombiEffekt extends StatusEffect {

    // Ein Teil-Effekt: welcher Effekt und welche Stufe (Stufe 1 = normal, Stufe 2 = stärker, ...)
    public record TeilEffekt(StatusEffect effekt, int stufe) {}

    private final List<TeilEffekt> teilEffekte;

    public KombiEffekt(StatusEffectCategory art, int farbe, List<TeilEffekt> teilEffekte) {
        super(art, farbe);
        this.teilEffekte = List.copyOf(teilEffekte);
    }

    public List<TeilEffekt> getTeilEffekte() {
        return teilEffekte;
    }

    // Sofort-Effekte (z.B. Heilung) gibt es nur einmal, direkt beim Start.
    @Override
    public void onApplied(LivingEntity entity, int amplifier) {
        super.onApplied(entity, amplifier);
        if (entity.getWorld().isClient) return;
        for (TeilEffekt teil : teilEffekte) {
            if (teil.effekt().isInstant()) {
                teil.effekt().applyInstantEffect(null, null, entity, teil.stufe() - 1 + amplifier, 1.0);
            }
        }
    }

    // Jede halbe Sekunde (10 Ticks) prüfen, ob alle Teil-Effekte noch da sind
    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration == -1 || duration % 10 == 0;
    }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld().isClient) return;
        StatusEffectInstance ich = entity.getStatusEffect(this);
        if (ich == null) return;
        int restDauer = ich.getDuration(); // -1 heißt: unendlich

        for (TeilEffekt teil : teilEffekte) {
            if (teil.effekt().isInstant()) continue;
            int stufe = teil.stufe() - 1 + amplifier;
            StatusEffectInstance vorhanden = entity.getStatusEffect(teil.effekt());
            boolean fehlt = vorhanden == null
                    || vorhanden.getAmplifier() < stufe
                    || (restDauer != -1 && !vorhanden.isInfinite() && vorhanden.getDuration() < restDauer - 20);
            if (fehlt) {
                // Partikel aus, damit es nicht doppelt glitzert - der KombiEffekt zeigt schon welche.
                entity.addStatusEffect(new StatusEffectInstance(teil.effekt(), restDauer, stufe, ich.isAmbient(), false, true));
            }
        }
    }
}
