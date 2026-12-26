package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityCreetleJar (1.7.10): getters do renderer fiéis; tick completo na fase entity. */
public class TileEntityCreetleJar extends BlockEntity {
   public static final int MAX_FOOD = 8;
   private EntityCreetle creetle;
   private String customName;
   private int foodLevel;
   private int power;

   public TileEntityCreetleJar(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityCreetleJar"), pos, state);
   }

   public EntityCreetle getCreetle() {
      return this.creetle;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public int getPower() {
      return this.power;
   }

   // fiel: 0.8F + 1.2F * (foodLevel / 8.0F)
   public float getScale() {
      return 0.8F + 1.2F * (this.getFoodLevel() / 8.0F);
   }

   public String getCustomName() {
      return this.customName;
   }
}
