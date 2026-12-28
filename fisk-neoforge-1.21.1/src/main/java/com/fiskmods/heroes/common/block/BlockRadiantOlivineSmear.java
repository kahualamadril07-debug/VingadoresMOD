package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockRadiantOlivineSmear original (1.7.10) integral — mancha de poeira olivina radiante fina nas paredes (bits 0..3 = SUL/NORTE/LESTE/OESTE) e variante de chao (dust2); quebra por sub-caixa (so a parede acertada), suporte lateral solido (ar conta como solido, fiel ao isSideSolid(...,true) 1.7), poeira derrubada ao perder suporte (dropAmount mutavel), drops de radiantOlivineDust
// NOTA (1.21.1): RenderBlockRadiantOlivineSmear ausente no port → RenderShape.INVISIBLE (assets F6); luz do func_149677_c (fullbright) via lightLevel do material helper (0.75 do stub); o dropAmount mutavel e honrado via getDrops + popResource nos caminhos de queda.
public class BlockRadiantOlivineSmear extends Block {
   public static final BooleanProperty NORTH = BooleanProperty.create("north");
   public static final BooleanProperty SOUTH = BooleanProperty.create("south");
   public static final BooleanProperty EAST = BooleanProperty.create("east");
   public static final BooleanProperty WEST = BooleanProperty.create("west");
   // fiel: bits do metadata 1.7 — bit0=SUL(+Z), bit1=NORTE(−Z), bit2=LESTE(+X), bit3=OESTE(−X)
   private static final BooleanProperty[] BITS = {SOUTH, NORTH, EAST, WEST};
   private static final double F = 0.0625;
   private int dropAmount = 1;

   public BlockRadiantOlivineSmear() {
      super(Material.props(Material.plants, -1.0F, -1.0F, 0.75F, null).noCollission().noOcclusion());
      this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(SOUTH, false).setValue(EAST, false).setValue(WEST, false));
   }

   private boolean isDust2() {
      return this == ModBlocks.radiantOlivineDust2;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(NORTH, SOUTH, EAST, WEST);
   }

   private List<AABB> wallBoxes(BlockState state) {
      java.util.ArrayList<AABB> boxes = new java.util.ArrayList<>();
      if (state.getValue(SOUTH)) {
         boxes.add(new AABB(0.0, 0.0, 1.0 - F, 1.0, 1.0, 1.0));
      }

      if (state.getValue(NORTH)) {
         boxes.add(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, F));
      }

      if (state.getValue(EAST)) {
         boxes.add(new AABB(1.0 - F, 0.0, 0.0, 1.0, 1.0, 1.0));
      }

      if (state.getValue(WEST)) {
         boxes.add(new AABB(0.0, 0.0, 0.0, F, 1.0, 1.0));
      }

      return boxes;
   }

   private int metaOf(BlockState state) {
      int meta = 0;
      for (int i = 0; i < 4; i++) {
         if (state.getValue(BITS[i])) {
            meta |= 1 << i;
         }
      }

      return meta;
   }

   private BlockState stateOfMeta(int meta) {
      BlockState state = this.defaultBlockState();
      for (int i = 0; i < 4; i++) {
         state = state.setValue(BITS[i], (meta & 1 << i) != 0);
      }

      return state;
   }

   private int countSides(int metadata) {
      int i;
      for (i = 0; metadata > 0; i++) {
         metadata &= metadata - 1;
      }

      return this.isDust2() ? i + 1 : i;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = Shapes.empty();
      for (AABB box : this.wallBoxes(state)) {
         shape = Shapes.or(shape, Shapes.create(box));
      }

      if (shape.isEmpty() && this.isDust2()) {
         shape = Shapes.box(0.0, 0.0, 0.0, 1.0, F, 1.0);
      }

      return shape;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   // fiel: isSideSolid(..., true) do Forge 1.7 — o default true faz o ar contar como solido
   private boolean isSideSolidFiel(LevelReader level, BlockPos pos, Direction face) {
      BlockState state = level.getBlockState(pos);
      return state.isAir() || state.isFaceSturdy(level, pos, face);
   }

   // fiel: func_149742_c (canPlaceBlockAt) — qualquer parede lateral solida ou o chao (so dust2)
   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return this.isSideSolidFiel(level, pos.west(), Direction.EAST)
         || this.isSideSolidFiel(level, pos.east(), Direction.WEST)
         || this.isSideSolidFiel(level, pos.north(), Direction.SOUTH)
         || this.isSideSolidFiel(level, pos.south(), Direction.NORTH)
         || this.isDust2() && this.isSideSolidFiel(level, pos.below(), Direction.UP);
   }

   // fiel: func_149695_a (neighborChanged)
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      this.checkCanStayOrDropBlock(level, pos, state);
   }

   // fiel: checkCanStayOrDropBlock original
   protected void checkCanStayOrDropBlock(Level level, BlockPos pos, BlockState state) {
      if (this.dropBlockIfCantStay(level, pos, state)) {
         int metadata = this.metaOf(state);
         int prevMeta = metadata;
         boolean flag = false;

         // fiel: loop ForgeDirection 1..5 — (1=abaixo so dust2; 2..5 = bits 0..3)
         for (int i = this.isDust2() ? 1 : 2; i < 6; i++) {
            Direction dir = Direction.from3DDataValue(i);
            BlockPos supportPos = pos.relative(dir.getOpposite());
            if (!this.isSideSolidFiel(level, supportPos, dir)) {
               if (i == 1) {
                  flag = true;
               } else {
                  metadata &= 15 ^ 1 << i - 2;
               }
            }
         }

         if (flag || metadata != prevMeta) {
            this.dropAmount = this.countSides(prevMeta) - this.countSides(metadata) + (flag ? 1 : 0);
            this.dropItems(level, pos);
            if (flag) {
               if (metadata > 0) {
                  level.setBlock(pos, ModBlocks.radiantOlivineDust.defaultBlockState().setValues(stateOfMeta(metadata)), 3);
               } else {
                  level.destroyBlock(pos, false);
               }
            } else if (metadata <= 0 && !this.isDust2()) {
               level.destroyBlock(pos, false);
            } else {
               level.setBlock(pos, this.stateOfMeta(metadata), 3);
            }

            this.dropAmount = 1;
         }
      }
   }

   // fiel: dropBlockIfCantStay original
   protected boolean dropBlockIfCantStay(Level level, BlockPos pos, BlockState state) {
      if (!this.canSurvive(state, level, pos)) {
         if (level.getBlockState(pos).is(this)) {
            this.dropAmount = this.countSides(this.metaOf(state));
            this.dropItems(level, pos);
            level.destroyBlock(pos, false);
            this.dropAmount = 1;
         }

         return false;
      }

      return true;
   }

   private void dropItems(Level level, BlockPos pos) {
      if (this.dropAmount > 0) {
         Block.popResource(level, pos, new ItemStack(ModItems.radiantOlivineDust, this.dropAmount));
      }
   }

   // fiel: removedByPlayer original — raytrace do jogador, apaga so a parede acertada (subHit)
   @Override
   public boolean playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      double reach = player.getBlockReach();
      Vec3 src = Vectors.getPosition(player, 1.0F).add(0.0, Vectors.getOffset(player), 0.0);
      Vec3 dst = Vectors.add(src, Vectors.multiply(player.getViewVector(1.0F), reach));
      BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(src, dst, net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
      if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)) {
         int metadata = this.metaOf(state);
         int subHit = this.subHitOf(state, pos, src, dst);
         if (subHit == -1 && this.isDust2()) {
            if (metadata > 0) {
               level.setBlock(pos, ModBlocks.radiantOlivineDust.defaultBlockState().setValues(this.stateOfMeta(metadata)), 3);
               return false;
            }

            return super.playerWillDestroy(level, pos, state, player);
         }

         if (subHit >= 0) {
            metadata &= 15 ^ 1 << subHit;
            if (metadata > 0 || this.isDust2()) {
               level.setBlock(pos, this.stateOfMeta(metadata), 3);
               return false;
            }
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   // teste de slab do raio contra as caixas das paredes (equivalente moderno do subHit 1.7); -1 = chao do dust2 / nada
   private int subHitOf(BlockState state, BlockPos pos, Vec3 srcWorld, Vec3 dstWorld) {
      // caixas locais ao bloco: converte o raio mundial para o espaco local
      Vec3 src = srcWorld.subtract(pos.getX(), pos.getY(), pos.getZ());
      Vec3 dst = dstWorld.subtract(pos.getX(), pos.getY(), pos.getZ());
      double bestT = Double.MAX_VALUE;
      int best = -1;
      List<AABB> boxes = this.wallBoxes(state);
      for (int i = 0; i < 4; i++) {
         if (!state.getValue(BITS[i])) {
            continue;
         }

         double t = rayBoxT(src, dst, boxes.stream().filter(b -> wallBitOf(b) == i).findFirst().orElse(null));
         if (t >= 0.0 && t < bestT) {
            bestT = t;
            best = i;
         }
      }

      if (this.isDust2()) {
         double t = rayBoxT(src, dst, new AABB(0.0, 0.0, 0.0, 1.0, F, 1.0));
         if (t >= 0.0 && t < bestT) {
            best = -1;
         }
      }

      return best;
   }

   private int wallBitOf(AABB box) {
      if (box.minZ >= 1.0 - F) {
         return 0;
      }

      if (box.maxZ <= F) {
         return 1;
      }

      if (box.minX >= 1.0 - F) {
         return 2;
      }

      return 3;
   }

   private double rayBoxT(Vec3 src, Vec3 dst, AABB box) {
      if (box == null) {
         return -1.0;
      }

      double tmin = 0.0;
      double tmax = 1.0;
      double[] s = {src.x, src.y, src.z};
      double[] d = {dst.x - src.x, dst.y - src.y, dst.z - src.z};
      double[] mn = {box.minX, box.minY, box.minZ};
      double[] mx = {box.maxX, box.maxY, box.maxZ};
      for (int axis = 0; axis < 3; axis++) {
         if (Math.abs(d[axis]) < 1e-9) {
            if (s[axis] < mn[axis] || s[axis] > mx[axis]) {
               return -1.0;
            }
         } else {
            double inv = 1.0 / d[axis];
            double t1 = (mn[axis] - s[axis]) * inv;
            double t2 = (mx[axis] - s[axis]) * inv;
            if (t1 > t2) {
               double tmp = t1;
               t1 = t2;
               t2 = tmp;
            }

            tmin = Math.max(tmin, t1);
            tmax = Math.min(tmax, t2);
            if (tmin > tmax) {
               return -1.0;
            }
         }
      }

      return tmin;
   }

   @Override
   public List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity blockEntity, net.minecraft.world.entity.Entity entity, ItemStack tool) {
      // fiel: quantityDropped() original — dropAmount mutavel (fortuna ignorada)
      return this.dropAmount > 0 ? List.of(new ItemStack(ModItems.radiantOlivineDust, this.dropAmount)) : List.of();
   }

   @Override
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return new ItemStack(ModItems.radiantOlivineDust);
   }

   @Override
   public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   @Override
   public boolean isRandomlyTicking(BlockState state) {
      return false;
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockRadiantOlivineSmear> CODEC = Block.simpleCodec(props -> new BlockRadiantOlivineSmear());

   @Override
   public MapCodec<? extends Block> codec() {
      return CODEC;
   }
}
