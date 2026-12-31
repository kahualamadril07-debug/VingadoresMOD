package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

// fiel: BlockSuitIterator original (1.7.10) integral — bloco sob o manequim que, ao energizar,
// avanca a iteracao do traje exibido para a proxima nao-vanity (loop fiel do original) e toca o
// som aux 1000; clique abre a GUI 6 (container ausente — ver NOTA).
// NOTA (1.21.1): Material.iron do ctor original (stub usava ground); metadata 0/1 vira POWERED;
// o scheduleBlockUpdate(1 tick) vira scheduleTick(pos, this, 1) (tickRate 1 do original —
// updateTick era no-op no 1.7, o agendamento e mantido por fidelidade estrutural); o array de
// SHHelper.getEquipment(Container, 0) montado dos slots (overload ausente no port; slot vazio
// volta null como no 1.7 p/ o nonNull); icones por face/meta (func_149691_a) adiados aos
// modelos (assets F6); a GUI 6 e o container adiados a F7 (molde BlockSuitFabricator).
public class BlockSuitIterator extends Block {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public BlockSuitIterator() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitIterator(float hardness, float resistance) {
      super(Material.props(Material.iron, hardness, resistance, -1.0F, Material.SOUND_METAL));
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(POWERED);
   }

   // fiel: func_149727_a (onBlockActivated) — canPlayerEdit + openGui("fiskheroes", 6); retorna true
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!level.isClientSide() && player.mayUseItemAt(pos, hit.getDirection(), stack)) {
         // fiel: openGui("fiskheroes", 6) original — container ausente no port (adiado a F7)
      }

      return ItemInteractionResult.SUCCESS;
   }

   // fiel: func_149695_a (onNeighborBlockChange) — borda de subida avanca a iteracao do manequim acima
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
      boolean prevPowered = state.getValue(POWERED);
      if (powered && !prevPowered) {
         level.scheduleTick(pos, this, 1);
         if (!level.isClientSide()) {
            BlockEntity tileEntity = level.getBlockEntity(pos.above());
            if (tileEntity instanceof TileEntityDisplayStandBase tile) {
               if (HeroTracker.getPartialHero(tile) != null) {
                  ItemStack[] equipment = new ItemStack[4];
                  for (int i = 0; i < 4; i++) {
                     ItemStack slotStack = tile.getItemStack(i);
                     equipment[i] = slotStack.isEmpty() ? null : slotStack;
                  }

                  HeroIteration iter = HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(equipment));
                  if (iter != null) {
                     do {
                        while ((iter = iter.hero.getIteration(iter.getId() + 1)) == null) {
                        }
                     } while (iter.isVanity());

                     for (int i = 0; i < 4; i++) {
                        ItemStack stack = tile.getItemStack(i);
                        if (!stack.isEmpty()) {
                           tile.setItem(i, ItemHeroArmor.set(stack, iter, false).copy());
                        }
                     }

                     level.levelEvent(1000, pos, 0);
                     tile.setChanged();
                  }
               }
            }
         }

         level.setBlock(pos, state.setValue(POWERED, true), 2);
      } else if (!powered && prevPowered) {
         level.scheduleTick(pos, this, 1);
         level.setBlock(pos, state.setValue(POWERED, false), 2);
      }
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockSuitIterator> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockSuitIterator());

   @Override
   public com.mojang.serialization.MapCodec<BlockSuitIterator> codec() {
      return CODEC;
   }
}
