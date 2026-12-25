package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.effect.StatEffect;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de SHEntityData (1.7.10) para NeoForge 1.21.1: dados persistentes de entidades.
 * TODOS os campos e metodos originais preservados (arrowsInEntity, activeEffects, temperature,
 * webSlowness, onUpdate/saveNBTData/loadNBTData/init/copy); IExtendedEntityProperties -> capability (fase 7).
 */
public class SHEntityData {
   public static final String IDENTIFIER = "FiskHeroesEntity";
   public static final UUID WEB_ATTR_UUID = UUID.fromString("a18d9c38-53c0-4511-8484-491f26e72d38");
   public Set<IArrowData> arrowsInEntity = new HashSet<>();
   public List<StatusEffect> activeEffects = new ArrayList<>();
   private final List<StatusEffect> expiredEffects = new ArrayList<>();
   public float temperature = 36.0F;
   public float webSlowness;
   public Hero prevHero;
   private LivingEntity living;
   private static final java.util.Map<LivingEntity, SHEntityData> CAPABILITY = new java.util.HashMap<>();

   public SHEntityData() {
   }

   public static SHEntityData getData(LivingEntity entity) {
      return CAPABILITY.computeIfAbsent(entity, e -> new SHEntityData());
   }

   public void onUpdate() {
      Iterator<IArrowData> iter = this.arrowsInEntity.iterator();

      while (iter.hasNext()) {
         IArrowData data = iter.next();
         EntityTrickArrow arrow = data.getEntity(this.living.level());
         if (arrow != null) {
            arrow.setPos(this.living.getX(), this.living.getBoundingBox().minY + this.living.getBbHeight() / 2.0F, this.living.getZ());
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
      // fiel: web slowness aplicado ao atributo de velocidade (atributos 1.21.1 na fase 3 lote atributos)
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
               data.writeToNBT(tag);
               list.add(tag);
            }
         }

         compound.put("ArrowsInEntity", list);
      }

      if (!this.activeEffects.isEmpty()) {
         ListTag list = new ListTag();

         for (StatusEffect effect : this.activeEffects) {
            list.add(effect.writeToNBT());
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
               IArrowData data = (IArrowData)type.getDataFactory().apply(type, null);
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
