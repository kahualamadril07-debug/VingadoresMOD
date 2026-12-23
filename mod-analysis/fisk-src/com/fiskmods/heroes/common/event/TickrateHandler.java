package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Timer;
import net.minecraft.world.WorldServer;

public enum TickrateHandler {
   INSTANCE;

   private static Field clientTimer = null;
   public static float clientTickrate = 20.0F;
   private static long mspt = 50L;
   public float forceSlow;

   TickrateHandler() {
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.forceSlow = nbt.func_74760_g("ForceSlow");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.func_74776_a("ForceSlow", this.forceSlow);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.forceSlow != 0.0F) {
            updateServerTickrate(this.tick(false));
            return;
         }

         boolean flag = true;

         for (WorldServer world : MinecraftServer.func_71276_C().field_71305_c) {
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
      Minecraft mc = Minecraft.func_71410_x();
      if (mc.func_147113_T()) {
         updateClientTickrate(20.0F);
      } else if (mc.field_71441_e != null) {
         updateClientTickrate(this.tick(SpeedsterHelper.areAllPlayersSlowMotion(mc.field_71441_e)));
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
      Minecraft mc = Minecraft.func_71410_x();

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
            timer.field_74278_d = tickrate / 20.0F;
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
