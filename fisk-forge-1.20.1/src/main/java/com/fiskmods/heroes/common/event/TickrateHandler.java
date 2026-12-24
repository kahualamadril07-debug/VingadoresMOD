package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.compat.event.TickEvent.ServerTickEvent;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import com.fiskmods.heroes.client.compat.Timer;
import net.minecraft.server.level.ServerLevel;

public enum TickrateHandler {
   INSTANCE;

   private static Field clientTimer = null;
   public static float clientTickrate = 20.0F;
   private static long mspt = 50L;
   public float forceSlow;

   TickrateHandler() {
   }

   public void readFromNBT(CompoundTag nbt) {
      this.forceSlow = nbt.getFloat("ForceSlow");
   }

   public void save(CompoundTag nbt) {
      nbt.putFloat("ForceSlow", this.forceSlow);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.forceSlow != 0.0F) {
            updateServerTickrate(this.tick(false));
            return;
         }

         boolean flag = true;

         for (ServerLevel world : MinecraftServer.getServer().worldServers) {
            if (!SpeedsterHelper.areAllPlayersSlowMotion(world)) {
               flag = false;
               break;
            }
         }

         updateServerTickrate(this.tick(flag));
      }
   }

   @SubscribeEvent
   @SideOnly(Side.CLIENT)
   public void onClientTick(ClientTickEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.isGamePaused()) {
         updateClientTickrate(20.0F);
      } else if (mc.theWorld != null) {
         updateClientTickrate(this.tick(SpeedsterHelper.areAllPlayersSlowMotion(mc.theWorld)));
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

   public static void updateClientTickrate(float tickrate) {
      Minecraft mc = Minecraft.getInstance();

      try {
         if (tickrate != clientTickrate) {
            if (clientTimer == null) {
               for (Field f : mc.getClass().getDeclaredFields()) {
                  if (f.getType() == Timer.class) {
                     clientTimer = f;
                     clientTimer.setAccessible(true);
                     break;
                  }
               }
            }

            Timer timer = (Timer)clientTimer.get(mc);
            timer.timerSpeed = tickrate / 20.0F;
            clientTickrate = tickrate;
         }
      } catch (Exception e) {
         e.printStackTrace();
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
