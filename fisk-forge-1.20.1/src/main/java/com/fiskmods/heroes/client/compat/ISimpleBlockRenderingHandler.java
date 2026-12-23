package com.fiskmods.heroes.client.compat;

/** Stub fiel de cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler (1.7.10). */
public interface ISimpleBlockRenderingHandler {
   void renderInventoryBlock(net.minecraft.world.level.block.Block block, int metadata, int modelId, RenderBlocks renderer);
   boolean renderWorldBlock(net.minecraft.world.level.BlockGetter world, int x, int y, int z, net.minecraft.world.level.block.Block block, int modelId, RenderBlocks renderer);
   boolean shouldRender3DInInventory(int modelId);
   int getRenderId();
}
