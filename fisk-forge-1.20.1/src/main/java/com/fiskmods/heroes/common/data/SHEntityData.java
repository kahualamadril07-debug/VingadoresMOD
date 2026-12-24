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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.fiskmods.heroes.common.compat.IAttributeInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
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
         EntityTrickArrow arrow = data.getEntity(this.living.level);
         if (arrow != null) {
            arrow.posX = arrow.xo = this.living.getX();
            arrow.posY = arrow.yo = this.living.getBoundingBox().minY + this.living.height / 2.0F;
            arrow.posZ = arrow.zo = this.living.getZ();
            arrow.inEntityUpdate(this.living);
            if (!arrow.isAlive()) {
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
      IAttributeInstance speedAttribute = this.living.getAttribute(Attributes.MOVEMENT_SPEED);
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
      compound.putFloat("Temperature", this.temperature);
      if (!this.arrowsInEntity.isEmpty()) {
         ListTag list = new ListTag();

         for (IArrowData data : this.arrowsInEntity) {
            if (data != null) {
               CompoundTag tag = new CompoundTag();
               tag.putShort("id", (short)ArrowType.getIdFromArrow(data.getType()));
               data.save(tag);
               list.add(tag);
            }
         }

         compound.put("ArrowsInEntity", list);
      }

      if (!this.activeEffects.isEmpty()) {
         ListTag list = new ListTag();

         for (StatusEffect effect : this.activeEffects) {
            list.add(effect.save());
         }

         compound.put("Effects", list);
      }

      nbt.put("FiskHeroesEntity", compound);
   }

   public void loadNBTData(CompoundTag nbt) {
      CompoundTag compound = nbt.getCompound("FiskHeroesEntity");
      if (compound.contains("ArrowsInEntity", 9)) {
         ListTag list = compound.getList("ArrowsInEntity", 10);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(tag.getShort("id") & 65535);
            if (type != null) {
               IArrowData data = type.getDataFactory().apply(type, null);
               if (data != null) {
                  data.readFromNBT(tag);
               }
            }
         }
      }

      if (compound.contains("Effects", 9)) {
         ListTag nbttaglist = compound.getList("Effects", 10);
         this.activeEffects.clear();

         for (int i = 0; i < nbttaglist.size(); i++) {
            StatusEffect effect = StatusEffect.readFromNBT(nbttaglist.getCompound(i));
            if (effect != null) {
               this.activeEffects.add(effect);
            }
         }
      }

      if (compound.contains("Temperature")) {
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
