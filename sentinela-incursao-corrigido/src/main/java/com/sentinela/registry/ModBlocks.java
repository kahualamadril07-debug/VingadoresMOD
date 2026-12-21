package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.block.CorruptedBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
	private ModBlocks() {}

	public static final Block CORRUPTED_BLOCK = register("corrupted_block",
			new CorruptedBlock(AbstractBlock.Settings.create()
					.mapColor(MapColor.RED)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.strength(1.5f, 6.0f)
					.sounds(BlockSoundGroup.NETHERRACK)
					.luminance(state -> 5)
					.ticksRandomly()));

	private static Block register(String name, Block block) {
		Identifier id = SentinelaMod.id(name);
		// Bloco primeiro, depois o item: e a ordem que o jogo espera.
		Block registered = Registry.register(Registries.BLOCK, id, block);
		Registry.register(Registries.ITEM, id, new BlockItem(registered, new Item.Settings()));
		return registered;
	}

	/** Chamar para forcar o carregamento da classe (e dos registros acima). */
	public static void init() {}
}
