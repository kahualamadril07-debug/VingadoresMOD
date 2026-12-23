package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public enum LaserImpactRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();
   private final List<LaserImpactRenderer.ImpactPoint> impacts = new ArrayList<>();

   LaserImpactRenderer() {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && !this.mc.func_147113_T() && this.mc.field_71441_e != null) {
         this.impacts.removeIf(LaserImpactRenderer.ImpactPoint::tick);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      this.mc.field_71460_t.func_78463_b(event.partialTicks);
      RenderHelper.func_74519_b();
      SHRenderHelper.setupRenderLightning();
      GL11.glTranslated(
         -TileEntityRendererDispatcher.field_147554_b, -TileEntityRendererDispatcher.field_147555_c, -TileEntityRendererDispatcher.field_147552_d
      );
      GL11.glDisable(2884);

      for (LaserImpactRenderer.ImpactPoint impact : this.impacts) {
         float f = impact.progress();
         float scale = f * MathHelper.func_76129_c(impact.radius / 10.0F);
         GL11.glPushMatrix();
         GL11.glTranslated(impact.pos.field_72450_a, impact.pos.field_72448_b, impact.pos.field_72449_c);
         SHRenderHelper.faceVec(impact.dir);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         this.drawCircle(impact.color(), MathHelper.func_76126_a((float)(Math.PI * (1.0 - Math.pow(1.0F - f, 2.0)))), scale);
         GL11.glPopMatrix();
      }

      GL11.glEnable(2884);
      SHRenderHelper.finishRenderLightning();
      RenderHelper.func_74518_a();
      this.mc.field_71460_t.func_78483_a(event.partialTicks);
   }

   private void drawCircle(int color, float fade, float scale) {
      Tessellator tessellator = Tessellator.field_78398_a;
      int corners = 24;
      float angle = (float)Math.toRadians(15.0);
      int a1 = Math.round(190.0F * fade);
      tessellator.func_78371_b(6);
      tessellator.func_78384_a(color, 0);
      tessellator.func_78377_a(0.0, 0.0, 0.0);
      tessellator.func_78384_a(color, a1);

      for (int i = 0; i <= 24; i++) {
         float a = (i - 0.5F) * angle;
         double xPos = 0.0F + MathHelper.func_76134_b(a) * scale;
         double zPos = 0.0F + MathHelper.func_76126_a(a) * scale;
         tessellator.func_78377_a(xPos, 0.0, zPos);
      }

      tessellator.func_78384_a(color, 0);
      tessellator.func_78377_a(0.0, 0.0, 0.0);
      tessellator.func_78381_a();
   }

   public static void addImpact(Vec3 pos, Vec3 dir, float size, Entity thrower) {
      INSTANCE.impacts.add(new LaserImpactRenderer.ImpactPoint(pos, dir, size, 6, thrower));
   }

   public static void addImpact(Vec3 pos, int side, float size, Entity thrower) {
      float f = 0.05F;
      ForgeDirection dir = ForgeDirection.getOrientation(side);
      pos = pos.func_72441_c(dir.offsetX * f, dir.offsetY * f, dir.offsetZ * f);
      addImpact(pos, Vec3.func_72443_a(dir.offsetX, dir.offsetY, dir.offsetZ), size, thrower);
   }

   private static class ImpactPoint {
      private final Vec3 pos;
      private final Vec3 dir;
      private final float radius;
      private final int maxTicks;
      private final Entity thrower;
      private Integer color;
      private int ticks;

      public ImpactPoint(Vec3 pos, Vec3 dir, float radius, int maxTicks, Entity thrower) {
         this.pos = pos;
         this.dir = dir;
         this.radius = radius;
         this.maxTicks = maxTicks;
         this.thrower = thrower;
      }

      public boolean tick() {
         return ++this.ticks >= this.maxTicks;
      }

      public float progress() {
         return (this.ticks + FiskHeroes.proxy.getRenderTick()) / this.maxTicks;
      }

      public int color() {
         if (this.color != null) {
            return this.color;
         }

         if (!(this.thrower instanceof EntityLivingBase)) {
            return -1;
         }

         ItemStack stack = ((EntityLivingBase)this.thrower).func_70694_bm();
         WeaponRenderer renderer;
         return stack != null && stack.func_77973_b() == FTItems.weapon && (renderer = WeaponRenderer.get(ItemFTWeapon.get(stack))) != null
            ? this.color = renderer.getBeamColor(this.thrower)
            : -1;
      }
   }
}
