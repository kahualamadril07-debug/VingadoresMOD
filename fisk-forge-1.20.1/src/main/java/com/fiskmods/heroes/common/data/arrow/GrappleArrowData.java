package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

public class GrappleArrowData extends DefaultArrowData {
   private boolean isCableCut;

   public GrappleArrowData(ArrowType type, EntityTrickArrow arrow) {
      super(type, arrow);
      if (arrow instanceof EntityGrappleArrow) {
         this.setIsCableCut(((EntityGrappleArrow)arrow).getIsCableCut());
      }
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      this.isCableCut = buf.readBoolean();
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.isCableCut);
   }

   @Override
   public void readFromNBT(CompoundTag nbt) {
      this.isCableCut = nbt.getBoolean("IsCableCut");
   }

   @Override
   public void writeToNBT(CompoundTag nbt) {
      nbt.setBoolean("IsCableCut", this.isCableCut);
   }

   @Override
   public EntityTrickArrow getEntity(Level world) {
      EntityTrickArrow arrow = super.getEntity(world);
      if (arrow instanceof EntityGrappleArrow) {
         ((EntityGrappleArrow)arrow).setIsCableCut(this.isCableCut);
      }

      return arrow;
   }

   public boolean getIsCableCut() {
      return this.isCableCut;
   }

   public void setIsCableCut(boolean flag) {
      this.isCableCut = flag;
   }
}
