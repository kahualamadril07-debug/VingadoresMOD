package com.fiskmods.heroes.common.data.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

public class DefaultArrowData implements IArrowData {
   protected final ArrowType arrowType;
   protected EntityTrickArrow arrowEntity;

   public DefaultArrowData(ArrowType type, EntityTrickArrow arrow) {
      this.arrowType = type;
      if (arrow != null) {
         this.arrowEntity = type.newInstance(arrow.worldObj, arrow.posX, arrow.posY, arrow.posZ);
         if (this.arrowEntity != null) {
            this.arrowEntity.setEntityId(arrow.getEntityId());
            this.arrowEntity.setArrowItem(arrow.getArrowItem());
            this.arrowEntity.setArrowId(arrow.getArrowId());
            this.arrowEntity.setHero(arrow.getHero());
            this.arrowEntity.shootingEntity = arrow.shootingEntity;
            this.arrowEntity.canBePickedUp = arrow.canBePickedUp;
            if (arrow.getNoEntity()) {
               this.arrowEntity.setNoEntity();
            }
         }
      }
   }

   @Override
   public void fromBytes(ByteBuf buf) {
   }

   @Override
   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void readFromNBT(CompoundTag nbt) {
   }

   @Override
   public void writeToNBT(CompoundTag nbt) {
   }

   @Override
   public EntityTrickArrow getEntity(Level world) {
      if (this.arrowEntity == null) {
         this.arrowEntity = this.arrowType.newInstance(world);
      }

      return this.arrowEntity;
   }

   @Override
   public ArrowType getType() {
      return this.arrowType;
   }
}
