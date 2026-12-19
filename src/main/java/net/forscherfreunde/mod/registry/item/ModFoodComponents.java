package net.forscherfreunde.mod.registry.item;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.FoodComponents;

public class ModFoodComponents {

    //erstellt neues FoodComponent für die Mod-Klasse mit einem int Hunger-Wert und einem float HungerModifizierer-Wert
    public static FoodComponent erstelleEssensItem(int Hunger, float HungerModifizierer) {
        return new FoodComponent.Builder().hunger(Hunger).saturationModifier(HungerModifizierer).build();
    }

    //erstellt Essen, das zusätzlich einen Effekt gibt (wie ein goldener Apfel)
    //sekunden: wie lange der Effekt hält, stufe: 1 = normal, 2 = stärker ...
    public static FoodComponent erstelleEssenMitEffekt(int Hunger, float HungerModifizierer, StatusEffect effekt, int sekunden, int stufe) {
        return new FoodComponent.Builder().hunger(Hunger).saturationModifier(HungerModifizierer)
                .statusEffect(new StatusEffectInstance(effekt, sekunden * 20, stufe - 1), 1.0f)
                .alwaysEdible() // kann man auch essen, wenn man satt ist - sonst kommt man nicht an den Effekt
                .build();
    }
}
