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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

public class SHEntityData implements IExtendedEntityProperties {
   public static final String IDENTIFIER = "FiskHeroesEntity";
   public static final UUID WEB_ATTR_UUID = UUID.fromString("a18d9c38-53c0-4511-8484-491f26e72d38");
   public Set<IArrowData> arrowsInEntity = new HashSet<>();
   public List<StatusEffect> activeEffects = new ArrayList<>();
   private final List<StatusEffect> expiredEffects = new ArrayList<>();
   public float temperature = 36.0F;
   public float webSlowness;
   public Hero prevHero;
   private EntityLivingBase living;

   public SHEntityData() {
   }

   public static SHEntityData getData(EntityLivingBase entity) {
      return (SHEntityData)entity.getExtendedProperties("FiskHeroesEntity");
   }

   public void onUpdate() {
      Iterator<IArrowData> iter = this.arrowsInEntity.iterator();

      while (iter.hasNext()) {
         IArrowData data = iter.next();
         EntityTrickArrow arrow = data.getEntity(this.living.field_70170_p);
         if (arrow != null) {
            arrow.field_70165_t = arrow.field_70169_q = this.living.field_70165_t;
            arrow.field_70163_u = arrow.field_70167_r = this.living.field_70121_D.field_72338_b + this.living.field_70131_O / 2.0F;
            arrow.field_70161_v = arrow.field_70166_s = this.living.field_70161_v;
            arrow.inEntityUpdate(this.living);
            if (!arrow.func_70089_S()) {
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
      IAttributeInstance speedAttribute = this.living.func_110148_a(SharedMonsterAttributes.field_111263_d);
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

   public void saveNBTData(NBTTagCompound nbt) {
      NBTTagCompound compound = new NBTTagCompound();
      compound.func_74776_a("Temperature", this.temperature);
      if (!this.arrowsInEntity.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (IArrowData data : this.arrowsInEntity) {
            if (data != null) {
               NBTTagCompound tag = new NBTTagCompound();
               tag.func_74777_a("id", (short)ArrowType.getIdFromArrow(data.getType()));
               data.writeToNBT(tag);
               list.func_74742_a(tag);
            }
         }

         compound.func_74782_a("ArrowsInEntity", list);
      }

      if (!this.activeEffects.isEmpty()) {
         NBTTagList list = new NBTTagList();

         for (StatusEffect effect : this.activeEffects) {
            list.func_74742_a(effect.writeToNBT());
         }

         compound.func_74782_a("Effects", list);
      }

      nbt.func_74782_a("FiskHeroesEntity", compound);
   }

   public void loadNBTData(NBTTagCompound nbt) {
      NBTTagCompound compound = nbt.func_74775_l("FiskHeroesEntity");
      if (compound.func_150297_b("ArrowsInEntity", 9)) {
         NBTTagList list = compound.func_150295_c("ArrowsInEntity", 10);

         for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound tag = list.func_150305_b(i);
            ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(tag.func_74765_d("id") & 65535);
            if (type != null) {
               IArrowData data = type.getDataFactory().apply(type, null);
               if (data != null) {
                  data.readFromNBT(tag);
               }
            }
         }
      }

      if (compound.func_150297_b("Effects", 9)) {
         NBTTagList nbttaglist = compound.func_150295_c("Effects", 10);
         this.activeEffects.clear();

         for (int i = 0; i < nbttaglist.func_74745_c(); i++) {
            StatusEffect effect = StatusEffect.readFromNBT(nbttaglist.func_150305_b(i));
            if (effect != null) {
               this.activeEffects.add(effect);
            }
         }
      }

      if (compound.func_74764_b("Temperature")) {
         this.temperature = compound.func_74760_g("Temperature");
      }
   }

   public void init(Entity entity, World world) {
      if (entity instanceof EntityLivingBase) {
         this.living = (EntityLivingBase)entity;
      }
   }

   public void copy(SHEntityData props) {
      this.arrowsInEntity = props.arrowsInEntity;
      this.activeEffects = props.activeEffects;
      this.temperature = props.temperature;
   }
}
