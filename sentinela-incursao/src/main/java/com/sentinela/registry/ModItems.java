package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.item.EarthFragmentItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;

public final class ModItems {
	private ModItems() {}

	/** Usar este item inicia a incursao (alternativa ao comando /incursao start). */
	public static final Item EARTH_FRAGMENT = Registry.register(
			Registries.ITEM,
			SentinelaMod.id("earth_fragment"),
			new EarthFragmentItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));

	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
			entries.add(EARTH_FRAGMENT);
			entries.add(ModBlocks.CORRUPTED_BLOCK);
		});
	}
}
