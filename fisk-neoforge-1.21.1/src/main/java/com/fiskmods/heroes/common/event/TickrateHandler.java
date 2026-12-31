package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// fiel: TickrateHandler original (1.7.10) integral — enum do tickrate dinamico (camera lenta):
// forca bruta (forceSlow persistido em NBT "ForceSlow", via comando forceslow) ou estado global
// (todos os jogadores em slow-motion: servidor 4 TPS / cliente 4 TPS); servidor escala delays via
// getModifiedTickRate (mspt); cliente publica clientTickrate (consumidores: sons/throttle de scroll).
// NOTA (1.21.1): o hack de reflection no Timer do cliente (field_74278_d) sem equivalente (Timer do
// Minecraft removido) — updateClientTickrate so publica o campo como no original (manipulacao real
// do relogio do cliente adiada a F7); Phase.END vira ServerTickEvent.Post/ClientTickEvent.Post;
// o metodo de cliente e @OnlyIn(CLIENT) p/ o enum common nao carregar Minecraft no servidor.
public enum TickrateHandler {
   INSTANCE;

   public static float clientTickrate = 20.0F;
   private static long mspt = 50L;
   public float forceSlow;

   TickrateHandler() {
   }

   public void readFromNBT(CompoundTag nbt) {
      this.forceSlow = nbt.getFloat("ForceSlow");
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putFloat("ForceSlow", this.forceSlow);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent.Post event) {
      if (this.forceSlow != 0.0F) {
         updateServerTickrate(this.tick(false));
         return;
      }

      boolean flag = true;
      MinecraftServer server = event.getServer();

      for (Level world : server.getAllLevels()) {
         if (!SpeedsterHelper.areAllPlayersSlowMotion(world)) {
            flag = false;
            break;
         }
      }

      updateServerTickrate(this.tick(flag));
   }

   @SubscribeEvent
   @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
   public void onClientTick(ClientTickEvent.Post event) {
      net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
      if (mc.isPaused()) {
         updateClientTickrate(20.0F);
      } else if (mc.level != null) {
         updateClientTickrate(this.tick(SpeedsterHelper.areAllPlayersSlowMotion(mc.level)));
      }
   }

   private float tick(boolean allSlow) {
      if (this.forceSlow > 1.0F) {
         return 2.0F + 2.0F * (2.0F - this.forceSlow);
      } else if (this.forceSlow != 0.0F) {
         return 4.0F + 16.0F * (1.0F - this.forceSlow);
      } else {
         return allSlow ? 4.0F : 20.0F;
      }
   }

   public static float getForceSlow() {
      return INSTANCE.forceSlow;
   }

   // fiel: updateClientTickrate original — NOTA: reflection no Timer 1.7 sem equivalente (ver cabecalho)
   public static void updateClientTickrate(float tickrate) {
      if (tickrate != clientTickrate) {
         clientTickrate = tickrate;
      }
   }

   public static void updateServerTickrate(float tickrate) {
      mspt = (long)(1000.0F / tickrate);
   }

   public static long getModifiedTickRate(long l) {
      return l * mspt / 50L;
   }

   public static int getModifiedTickRate(int i) {
      return (int)(i * mspt / 50L);
   }
}
