package com.sentinela.template;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/**
 * Capacete-herói do sistema de seleção (item de IDENTIDADE do herói).
 *
 * Um único capacete por jogador: trocou o capacete, trocou o herói.
 * SEM poderes, atributos ou vantagens ainda — os poderes chegam um herói por
 * vez, sempre com plano aprovado (PLANO-PROJETO.md). Os ícones são placeholder
 * até o usuário enviar os definitivos.
 *
 * Obter para teste: /give @s sentinela:helmet_sentinela  (ou aba criativa).
 */
public class TemplateHelmetItem extends ArmorItem {

	/** id do herói dono deste capacete (ver HeroRegistry); null = template de teste. */
	private final String heroId;

	public TemplateHelmetItem(Properties properties) {
		this(properties, null);
	}

	public TemplateHelmetItem(Properties properties, String heroId) {
		super(TemplateArmorMaterial.INSTANCE.get(), Type.HELMET, properties);
		this.heroId = heroId;
	}

	public String heroId() {
		return heroId;
	}
}
