package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.IExtendedEntityProperties;

public class SHEntityData implements IExtendedEntityProperties {
   public static final String IDENTIFIER = "FiskHeroesEntity";
   public static final UUID WEB_ATTR_UUID = UUID.fromString("a18d9c38-53c0-4511-8484-491f26e72d38");
   public Set<IArrowData> arrowsInEntity = new HashSet<>();
   public List<StatusEffect> activeEffects = new ArrayList<>();
   private final List<StatusEffect> expiredEffects = new ArrayList<>();
   public float temperature = 36.0F;
   public float webSlowness;
   public Hero prevHero;
   private LivingEntity living;

   public SHEntityData() {
   }

   public static SHEntityData getData(LivingEntity entity) {
      return com.fiskmods.heroes.common.compat.ExtendedEntityProps.get((SHEntityData)entity, "FiskHeroesEntity");
   }

   public void onUpdate() {
      Iterator<IArrowData> iter = this.arrowsInEntity.iterator();

      while (iter.hasNext()) {
         IArrowData data = iter.next();
         EntityTrickArrow arrow = data.getEntity(this.living.worldObj);
         if (arrow != null) {
            arrow.posX = arrow.prevPosX = this.living.posX;
            arrow.posY = arrow.prevPosY = this.living.boundingBox.minY + this.living.height / 2.0F;
            arrow.posZ = arrow.prevPosZ = this.living.posZ;
            arrow.inEntityUpdate(this.living);
            if (!arrow.isEntityAlive()) {
               iter.remove();
            }
         }
      }

      this.expiredEffects.clear();

      for (int i = 0; i < this.activeEffects.size(); i++) {
         StatusEffect status = this.activeEffects.get(i);
         status.effect.onUpdate(this.living, status);
         if (!status.isMaxDuration() && --status.duration <= 0 || !status.effect.canRemain(this.living, status)) {
            this.expiredEffects.add(status);
            this.activeEffects.remove(i);
         }
      }

      if (!this.expiredEffects.isEmpty()) {
         this.expiredEffects.forEach(t -> t.effect.onRemoved(this.living, t, true));
         Collections.sort(this.activeEffects);
      }

      TemperatureHelper.updateTemperature(this.living);
      IAttributeInstance speedAttribute = this.living.getEntityAttribute(Attributes.movementSpeed);
      if (speedAttribute != null) {
         if (this.webSlowness > 0.0F) {
            double d = Math.max(1.0F / (1.0F + this.webSlowness), 0.0F) - 1.0F;
            SHAttributes.applyModifier(speedAttribute, WEB_ATTR_UUID, d / 1.25, 1);
         } else {
            SHAttributes.removeModifier(speedAttribute, WEB_ATTR_UUID);
         }
      }

      this.webSlowness = 0.0F;
   }

   public void saveNBTData(CompoundTag nbt) {
      CompoundTag compound = new CompoundTag();
      compound.setFloat("Temperature", this.temperature);
      if (!this.arrowsInEntity.isEmpty()) {
         ListTag list = new ListTag();

         for (IArrowData data : this.arrowsInEntity) {
            if (data != null) {
               CompoundTag tag = new CompoundTag();
               tag.setShort("id", (short)ArrowType.getIdFromArrow(data.getType()));
               data.writeToNBT(tag);
               list.appendTag(tag);
            }
         }

         compound.setTag("ArrowsInEntity", list);
      }

      if (!this.activeEffects.isEmpty()) {
         ListTag list = new ListTag();

         for (StatusEffect effect : this.activeEffects) {
            list.appendTag(effect.writeToNBT());
         }

         compound.setTag("Effects", list);
      }

      nbt.setTag("FiskHeroesEntity", compound);
   }

   public void loadNBTData(CompoundTag nbt) {
      CompoundTag compound = nbt.getCompoundTag("FiskHeroesEntity");
      if (compound.hasKey("ArrowsInEntity", 9)) {
         ListTag list = compound.getTagList("ArrowsInEntity", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            CompoundTag tag = list.getCompoundTagAt(i);
            ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(tag.getShort("id") & 65535);
            if (type != null) {
               IArrowData data = type.getDataFactory().apply(type, null);
               if (data != null) {
                  data.readFromNBT(tag);
               }
            }
         }
      }

      if (compound.hasKey("Effects", 9)) {
         ListTag nbttaglist = compound.getTagList("Effects", 10);
         this.activeEffects.clear();

         for (int i = 0; i < nbttaglist.tagCount(); i++) {
            StatusEffect effect = StatusEffect.readFromNBT(nbttaglist.getCompoundTagAt(i));
            if (effect != null) {
               this.activeEffects.add(effect);
            }
         }
      }

      if (compound.hasKey("Temperature")) {
         this.temperature = compound.getFloat("Temperature");
      }
   }

   public void init(Entity entity, Level world) {
      if (entity instanceof LivingEntity) {
         this.living = (LivingEntity)entity;
      }
   }

   public void copy(SHEntityData props) {
      this.arrowsInEntity = props.arrowsInEntity;
      this.activeEffects = props.activeEffects;
      this.temperature = props.temperature;
   }
}
