package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.block.CorruptedBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
	private ModBlocks() {}

	public static final DeferredRegister<Block> BLOCKS =
			DeferredRegister.create(ForgeRegistries.BLOCKS, SentinelaMod.MOD_ID);
	public static final DeferredRegister<Item> BLOCK_ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, SentinelaMod.MOD_ID);

	public static final RegistryObject<Block> CORRUPTED_BLOCK = register("corrupted_block",
			() -> new CorruptedBlock(BlockBehaviour.Properties.of()
					.mapColor(MapColor.COLOR_RED)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.strength(1.5f, 6.0f)
					.sound(SoundType.NETHERRACK)
					.lightLevel(state -> 5)
					.randomTicks()));

	private static RegistryObject<Block> register(String name, java.util.function.Supplier<Block> supplier) {
		// IMPORTANTE: o bloco so pode ser CONSTRUIDO dentro do supplier (durante o
		// Register<Block>); construir cedo demais dispara "Registry is already frozen".
		RegistryObject<Block> registered = BLOCKS.register(name, supplier);
		// Bloco primeiro, depois o item: e a ordem que o jogo espera.
		BLOCK_ITEMS.register(name, () -> new BlockItem(registered.get(),
				new Item.Properties()));
		return registered;
	}
}
