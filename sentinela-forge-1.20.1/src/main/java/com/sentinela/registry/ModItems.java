package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.item.EarthFragmentItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
	private ModItems() {}

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, SentinelaMod.MOD_ID);

	/** Usar este item inicia a incursao (alternativa ao comando /incursao start). */
	public static final RegistryObject<Item> EARTH_FRAGMENT = ITEMS.register("earth_fragment",
			() -> new EarthFragmentItem(new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)));

	// TODO TEMPLATE: capacete placeholder de TESTE (sem poderes/atributos).
	// NAO e um herói; obter apenas por /give ou aba criativa de teste.
	public static final RegistryObject<Item> TEMPLATE_HELMET = ITEMS.register("template_helmet",
			() -> new com.sentinela.template.TemplateHelmetItem(new Item.Properties()));
}
