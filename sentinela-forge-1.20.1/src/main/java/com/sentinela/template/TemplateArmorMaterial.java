package com.sentinela.template;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;

/**
 * TODO TEMPLATE: material de armadura do template.
 * Sem defesa (0), sem encantabilidade, sem resistência/empurrão — não altera o gameplay.
 * É só a estrutura mínima para o capacete placeholder existir.
 */
public class TemplateArmorMaterial implements ArmorMaterial {
	public static final Lazy<TemplateArmorMaterial> INSTANCE = Lazy.of(TemplateArmorMaterial::new);

	/** Duração pequena e neutra (não importa: é placeholder de teste). */
	private static final int DURABILITY = 20;

	@Override
	public int getDurabilityForType(ArmorItem.Type type) {
		return DURABILITY;
	}

	@Override
	public int getDefenseForType(ArmorItem.Type type) {
		return 0; // TODO TEMPLATE: defesa zero proposital (sem vantagem).
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}

	@Override
	public Holder<SoundEvent> getEquipSound() {
		return SoundEvents.ARMOR_EQUIP_LEATHER;
	}

	@Override
	public Ingredient getIngredient() {
		return Ingredient.of(); // sem material de reparo (sem receitas).
	}

	@Override
	public String getName() {
		// Textura placeholder: assets/sentinela/textures/models/armor/template_layer_1.png
		return "sentinela:template";
	}

	@Override
	public float getToughness() {
		return 0.0f;
	}

	@Override
	public float getKnockbackResistance() {
		return 0.0f;
	}
}
