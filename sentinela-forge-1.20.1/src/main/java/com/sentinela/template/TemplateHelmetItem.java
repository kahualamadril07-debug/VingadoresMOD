package com.sentinela.template;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/**
 * TODO TEMPLATE: capacete placeholder do sistema de heróis.
 *
 * ESTE ITEM NÃO É UM HERÓI. Ele não tem nome de personagem, não dá poderes,
 * atributos, resistência, força, velocidade, voo, energia, passivas ou qualquer
 * vantagem. Serve apenas para testar a estrutura de "capacete equipado".
 *
 * Obter para teste: /give @s sentinela:template_helmet  (ou aba criativa).
 */
public class TemplateHelmetItem extends ArmorItem {

	public TemplateHelmetItem(Properties properties) {
		super(TemplateArmorMaterial.INSTANCE.get(), Type.HELMET, properties);
	}

	// TODO TEMPLATE: no futuro, métodos de detecção de herói/efeitos visuais
	// serão ligados aqui (ou numa classe base de capacete). NÃO implementar agora.
}
