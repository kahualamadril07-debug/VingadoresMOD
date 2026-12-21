package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.item.EarthFragmentItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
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
					.tab(CreativeModeTabs.TOOLS_AND_UTILITIES)
					.stacksTo(1)
					.rarity(Rarity.EPIC)));
}
