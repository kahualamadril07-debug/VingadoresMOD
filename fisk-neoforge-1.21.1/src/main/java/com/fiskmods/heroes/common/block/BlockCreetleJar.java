package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockCreetleJar original (1.7.10) integral — jar de vidro com um creetle dentro: alimentar com creetleChip (particulas de item + sons burp/eat), dados (Food/CustomName) fluem item↔bloco↔tile, quebra em sobrevivencia derruba o item com os dados (delay 10), redstone pelo power do creetle
// NOTA (1.21.1): o damage 5 forcado no chip (setDamage(5)+decremento) vira shrink(1) fiel no efeito; sons "random.burp"/"random.eat" via SoundEvent por ResourceLocation (sem equivalente registrado moderno); dados no item via CUSTOM_DATA (Food/CustomName) + CUSTOM_NAME quando nomeado.
public class BlockCreetleJar extends BaseEntityBlock {
   private static final VoxelShape SHAPE = Shapes.box(0.125, 0.0, 0.125, 0.875, 1.0, 0.875);

   public BlockCreetleJar() {
      super(Material.props(Material.cloth, -1.0F, -1.0F, -1.0F, net.minecraft.world.level.block.SoundType.GLASS).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityCreetleJar(pos, state);
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityCreetleJar)tile).tick();
   }

   // fiel: func_149727_a (onBlockActivated) original — alimentar com creetleChip
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof TileEntityCreetleJar jar) {
         ItemStack held = player.getItemInHand(hand);
         if (!held.isEmpty() && held.is(ModItems.creetleChip)) {
            if (!level.isClientSide()) {
               jar.feed();
               if (!player.getAbilities().instabuild) {
                  held.shrink(1);
               }
            }

            EntityCreetle creetle = jar.getCreetle();
            if (creetle != null) {
               for (int i = 0; i < 10; i++) {
                  Vec3 mot = new Vec3((level.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                  mot = Vectors.rotateAroundX(mot, player.getXRot() * (float)Math.PI / 180.0F);
                  mot = Vectors.rotateAroundY(mot, -(player.getYRot() + 180.0F) * (float)Math.PI / 180.0F);
                  Vec3 p = new Vec3((level.random.nextFloat() - 0.5) * 0.3, -level.random.nextFloat() * 0.6 - 0.3, 0.6);
                  p = Vectors.rotateAroundX(p, player.getXRot() * (float)Math.PI / 180.0F);
                  p = Vectors.rotateAroundY(p, -(player.getYRot() + 180.0F) * (float)Math.PI / 180.0F);
                  p = p.add(creetle.getX(), creetle.getY() + creetle.getEyeHeight(), creetle.getZ());
                  level.addParticle(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, held), p.x, p.y, p.z, mot.x, mot.y + 0.05, mot.z);
               }
            }

            if (level.random.nextFloat() < 0.3F) {
               level.playSound(player, player.blockPosition(), SoundEvent.createVariableRangeEvent(ResourceLocation.withDefaultNamespace("random.burp")), SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
            }

            level.playSound(player, player.blockPosition(), SoundEvent.createVariableRangeEvent(ResourceLocation.withDefaultNamespace("random.eat")), SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: func_149689_a (onBlockPlacedBy) — Food/CustomName do item para a tile
   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (level.getBlockEntity(pos) instanceof TileEntityCreetleJar jar) {
         jar.setFoodLevel(readFoodLevel(stack));
         String name = readCustomName(stack);
         if (name != null) {
            jar.setCustomName(name);
         }
      }
   }

   private static int readFoodLevel(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null ? data.copyTag().getInt("Food") : 0;
   }

   private static String readCustomName(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      if (data != null && data.copyTag().contains("CustomName", 8)) {
         return data.copyTag().getString("CustomName");
      }

      Component custom = stack.get(DataComponents.CUSTOM_NAME);
      return custom != null ? custom.getString() : null;
   }

   // fiel: writeToItemStack original — Food (damage) + nome, via CUSTOM_DATA/CUSTOM_NAME modernos
   public void writeToItemStack(TileEntityCreetleJar tile, ItemStack stack) {
      net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
      tag.putInt("Food", tile.getFoodLevel());
      if (tile.getCustomName() != null) {
         tag.putString("CustomName", tile.getCustomName());
         stack.set(DataComponents.CUSTOM_NAME, Component.literal(tile.getCustomName()));
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   @Override
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack stack = new ItemStack(this);
      if (level.getBlockEntity(pos) instanceof TileEntityCreetleJar tile) {
         this.writeToItemStack(tile, stack);
      }

      return stack;
   }

   // fiel: removedByPlayer original — em sobrevivencia derruba o jar com os dados (delay 10); sem loot (0)
   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack tool) {
      super.playerDestroy(level, player, pos, state, blockEntity, tool);
      if (!level.isClientSide() && !player.getAbilities().instabuild) {
         ItemStack stack = new ItemStack(this);
         if (blockEntity instanceof TileEntityCreetleJar tile) {
            this.writeToItemStack(tile, stack);
         }

         float f = 0.7F;
         double d0 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(level, pos.getX() + d0, pos.getY() + d1, pos.getZ() + d2, stack);
         entityitem.setPickUpDelay(10);
         level.addFreshEntity(entityitem);
      }
   }

   // fiel: func_149736_g (getWeakRedstonePower por lado) + hasComparator — power do creetle
   @Override
   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return level.getBlockEntity(pos) instanceof TileEntityCreetleJar tile ? tile.getPower() : 0;
   }

   @Override
   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return 0;
   }

   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof TileEntityCreetleJar tile ? tile.getPower() : 0;
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockCreetleJar> CODEC = Block.simpleCodec(props -> new BlockCreetleJar());

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }
}
