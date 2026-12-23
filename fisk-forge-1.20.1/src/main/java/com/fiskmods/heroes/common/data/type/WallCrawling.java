package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;

public class WallCrawling implements SaveHelper.ISerializableObject<WallCrawling> {
   public boolean enabled;
   public boolean inverted;
   public int side = 1;
   public int prevSide = 1;
   public float timer;
   public float prevTimer;
   public float ceilTimer;
   public float prevCeilTimer;
   public float invertTimer;
   public float prevInvertTimer;

   public WallCrawling() {
   }

   public void setWallCrawling(Entity entity, int s) {
      if (s != this.side) {
         this.prevSide = this.side;
         this.timer = 0.0F;
         if (s == 0) {
            Vars.PLAYER_ANIMATION.get(entity).add(Animation.CEILING_CRAWL, 6);
            this.inverted = true;
         } else if (s > 1 && this.side <= 1) {
            Vars.PLAYER_ANIMATION.get(entity).add(Animation.WALL_CRAWL, 6);
         }

         if (entity.worldObj.isRemote && entity instanceof LivingEntity && s != 1 != this.enabled) {
            SHHelper.dispatchSound((LivingEntity)entity, this.enabled ? SoundTrigger.DISMOUNT : SoundTrigger.MOUNT, Modifier.WALL_CRAWLING);
         }

         this.enabled = s != 1;
         this.side = s;
         if (this.side == 1) {
            this.inverted = false;
         }
      }
   }

   public void onUpdate(Entity entity) {
      this.prevTimer = this.timer;
      this.prevCeilTimer = this.ceilTimer;
      this.prevInvertTimer = this.invertTimer;
      if (this.timer < 1.0F) {
         this.timer += 0.1F;
      }

      boolean flag = this.enabled && this.side == 0;
      if (this.ceilTimer < 1.0F && flag) {
         this.ceilTimer += 0.05F;
      } else if (this.ceilTimer > 0.0F && !flag) {
         this.ceilTimer -= 0.05F;
      }

      if (this.invertTimer < 1.0F && this.inverted) {
         this.invertTimer += 0.16666667F;
      } else if (this.invertTimer > 0.0F && !this.inverted) {
         this.invertTimer -= 0.16666667F;
      }
   }

   @Override
   public Tag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.setByte("Side", (byte)this.side);
      nbt.setBoolean("Inverted", this.inverted);
      return nbt;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.side);
      buf.writeBoolean(this.inverted);
   }

   public static int getCrawlSide(Entity entity) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      return crawling.enabled ? crawling.side : 1;
   }

   public static boolean isInverted(Entity entity) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      return crawling.enabled && crawling.inverted;
   }

   public static float getInvertTimer(Entity entity) {
      WallCrawling crawling = Vars.WALL_CRAWLING.get(entity);
      return SHRenderHelper.interpolate(crawling.invertTimer, crawling.prevInvertTimer);
   }

   public static DataVar.IDataFactory<WallCrawling> factory() {
      return DataVar.IDataFactory.create(WallCrawling::new, false);
   }

   public static class Adapter implements SaveHelper.ISaveAdapter<WallCrawling> {
      public Adapter() {
      }

      public WallCrawling readFromNBT(Tag tag) {
         WallCrawling crawling = new WallCrawling();
         if (tag instanceof CompoundTag) {
            CompoundTag nbt = (CompoundTag)tag;
            crawling.side = nbt.getByte("Side");
            crawling.inverted = nbt.getBoolean("Inverted");
            crawling.enabled = crawling.side != 1;
         }

         return crawling;
      }

      public WallCrawling fromBytes(ByteBuf buf) {
         WallCrawling crawling = new WallCrawling();
         crawling.side = buf.readByte();
         crawling.inverted = buf.readBoolean();
         crawling.enabled = crawling.side != 1;
         return crawling;
      }
   }
}
