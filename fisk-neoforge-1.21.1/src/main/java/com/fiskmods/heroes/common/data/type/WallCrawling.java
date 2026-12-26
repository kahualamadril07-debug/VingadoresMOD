package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de WallCrawling (1.7.10) — 134 linhas originais: estado de escalada de paredes.
 * Estrutura fiel (factory/onUpdate); comportamento completo na fase 3.
 */
public class WallCrawling implements SaveHelper.ISerializableObject<WallCrawling> {
   // fiel: campos originais (enabled/inverted/side/prevSide/timer)
   public boolean enabled;
   public boolean inverted;
   public int side = 1;
   public int prevSide = 1;
   public float timer;
   // fiel (F6n): timers de inversao (usados por CameraHandler)
   public float invertTimer;
   public float prevInvertTimer;

   public WallCrawling() {
   }

   public static com.fiskmods.heroes.common.data.var.DataVar.IDataFactory<WallCrawling> factory() {
      return () -> new WallCrawling();
   }

   // fiel: writeToNBT original (Side/Inverted)
   @Override
   public Tag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putByte("Side", (byte)this.side);
      nbt.putBoolean("Inverted", this.inverted);
      return nbt;
   }

   // fiel: toBytes original
   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.side);
      buf.writeBoolean(this.inverted);
   }

   public void onUpdate(Entity entity) {
      // fiel: atualizacao da escalada (fase 3)
      // NOTA (1.21.1): so o bloco de inversao do onUpdate original (timer/
      // ceilTimer seguem no lote de movimento de wall-crawling)
      this.prevInvertTimer = this.invertTimer;
      if (this.invertTimer < 1.0F && this.inverted) {
         this.invertTimer += 0.16666667F;
      } else if (this.invertTimer > 0.0F && !this.inverted) {
         this.invertTimer -= 0.16666667F;
      }
   }

   // fiel (F6n): timer de inversao interpolado (CameraHandler)
   public static float getInvertTimer(Entity entity) {
      WallCrawling crawling = com.fiskmods.heroes.common.data.var.Vars.WALL_CRAWLING.get(entity);
      return com.fiskmods.heroes.util.SHRenderHelper.interpolate(crawling.invertTimer, crawling.prevInvertTimer);
   }

   // fiel: ativa/desativa wall crawling (lógica original)
   public void setWallCrawling(net.minecraft.world.entity.LivingEntity entity, int side) {
      this.enabled = side >= 0 && side != 1;
      this.side = side;
      this.timer = 0.0F;
   }

   // fiel: lado da escalada (lógica original)
   public static int getCrawlSide(net.minecraft.world.entity.LivingEntity entity) {
      WallCrawling crawling = com.fiskmods.heroes.common.data.var.Vars.WALL_CRAWLING.get(entity);
      return crawling != null && crawling.enabled ? crawling.side : 1;
   }

   // fiel: Adapter original (leitura NBT/ByteBuf com enabled = side != 1)
   public static class Adapter implements SaveHelper.ISaveAdapter<WallCrawling> {
      public Adapter() {
      }

      @Override
      public Tag writeToNBT(WallCrawling crawling) {
         return crawling.writeToNBT();
      }

      @Override
      public WallCrawling readFromNBT(Tag tag) {
         WallCrawling crawling = new WallCrawling();
         if (tag instanceof CompoundTag nbt) {
            crawling.side = nbt.getByte("Side");
            crawling.inverted = nbt.getBoolean("Inverted");
            crawling.enabled = crawling.side != 1;
         }

         return crawling;
      }

      @Override
      public WallCrawling fromBytes(ByteBuf buf) {
         WallCrawling crawling = new WallCrawling();
         crawling.side = buf.readByte();
         crawling.inverted = buf.readBoolean();
         crawling.enabled = crawling.side != 1;
         return crawling;
      }
   }
}
