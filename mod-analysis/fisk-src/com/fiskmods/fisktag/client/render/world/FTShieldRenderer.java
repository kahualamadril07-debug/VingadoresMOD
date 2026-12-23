package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.render.shader.ShieldShader;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.interaction.InteractionPlaceShield;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public enum FTShieldRenderer {
   INSTANCE;

   private static final int[] ROT_MATRIX = new int[]{0, 0, 0, 2, 1, -1, 0};
   private final Minecraft mc = Minecraft.func_71410_x();
   private final ICamera camera = new Frustrum();

   FTShieldRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         this.camera
            .func_78547_a(TileEntityRendererDispatcher.field_147554_b, TileEntityRendererDispatcher.field_147555_c, TileEntityRendererDispatcher.field_147552_d);
         this.mc.field_71460_t.func_78463_b(event.partialTicks);
         RenderHelper.func_74519_b();
         SHRenderHelper.setupRenderLightning();
         GL11.glTranslated(
            -TileEntityRendererDispatcher.field_147554_b, -TileEntityRendererDispatcher.field_147555_c, -TileEntityRendererDispatcher.field_147552_d
         );
         GL11.glDisable(2884);
         EntityLivingBase player = RenderManager.field_78727_a.field_78734_h;
         if (!match.shields.isEmpty()) {
            ShieldShader shader = SHResourceHandler.getShieldShader();
            if (shader != null) {
               shader.start();
               shader.setTime((this.mc.field_71439_g.field_70173_aa + event.partialTicks) / 20.0F);
            }

            for (ShieldBarrier shield : match.shields) {
               if (this.camera.func_78546_a(shield.getRenderBounds())) {
                  float h = shield.getHeight() / 2.0F;
                  GL11.glPushMatrix();
                  GL11.glTranslatef((float)shield.pos.field_72450_a, (float)shield.pos.field_72448_b + h, (float)shield.pos.field_72449_c);
                  GL11.glRotatef(90 * ROT_MATRIX[shield.facing.ordinal()], 0.0F, 1.0F, 0.0F);
                  this.drawShield(shield, shield.getColor(this.mc.field_71441_e), shader, event.partialTicks);
                  GL11.glPopMatrix();
               }
            }

            if (shader != null) {
               shader.stop();
            }

            if (player != null && !this.mc.field_71474_y.field_74319_N) {
               GL11.glDisable(2929);
               GL11.glBlendFunc(770, 771);

               for (ShieldBarrier shield : match.shields) {
                  if (this.camera.func_78546_a(shield.getRenderBounds())) {
                     double dist = shield.getDistanceSqToEntity(player);
                     double range = 64.0;
                     if (!(dist > range * range)) {
                        float h = shield.getHeight() / 2.0F;
                        GL11.glPushMatrix();
                        GL11.glTranslatef((float)shield.pos.field_72450_a, (float)shield.pos.field_72448_b + h * 2.5F, (float)shield.pos.field_72449_c);
                        this.renderHealth(shield, shield.getUIColor(this.mc.field_71441_e), event.partialTicks);
                        GL11.glPopMatrix();
                     }
                  }
               }

               GL11.glEnable(2929);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }

         if (player != null
            && player.func_70694_bm() == null
            && player instanceof EntityPlayer
            && FTPlayerData.getData((EntityPlayer)player).shieldCooldown <= 0) {
            MovingObjectPosition mop = this.mc.field_71476_x;
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, FTModifiers.SHIELD)) != null) {
               if (mop == null || mop.field_72313_a != MovingObjectType.BLOCK || mop.field_72310_e != 1) {
                  float r = 3.0F;
                  Vec3 look = player.func_70676_i(event.partialTicks);
                  Vec3 src = Vectors.getPosition(player, event.partialTicks)
                     .func_72441_c(look.field_72450_a * 3.0, look.field_72448_b * 3.0 + Vectors.getOffset(player), look.field_72449_c * 3.0);
                  Vec3 dst = src.func_72441_c(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
                  mop = player.field_70170_p.func_147447_a(src, dst, false, false, true);
               }

               if (mop != null && mop.field_72313_a == MovingObjectType.BLOCK && mop.field_72310_e == 1) {
                  int color = ScoreTeam.optional(player).map(FTTeam::getGameColor, 16777215);
                  this.drawPreview(
                     player,
                     e,
                     color,
                     mop.field_72307_f.field_72450_a,
                     mop.field_72307_f.field_72448_b + 0.5,
                     mop.field_72307_f.field_72449_c,
                     event.partialTicks
                  );
               }
            }
         }

         GL11.glEnable(2884);
         SHRenderHelper.finishRenderLightning();
         RenderHelper.func_74518_a();
         this.mc.field_71460_t.func_78483_a(event.partialTicks);
      }
   }

   private void drawPreview(EntityLivingBase entity, ModifierEntry e, int color, double x, double y, double z, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      ForgeDirection dir = InteractionPlaceShield.getFacing(entity);
      float w = e.get(PowerProperty.MAX_WIDTH) / 2.0F;
      float h = e.get(PowerProperty.MAX_HEIGHT);
      float t = entity.field_70173_aa + partialTicks;
      int a = Math.round(80.0F + 20.0F * MathHelper.func_76126_a((float) Math.PI * t / 10.0F));
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 32772);
      tessellator.func_78382_b();
      tessellator.func_78384_a(color, a);
      tessellator.func_78377_a(x - dir.offsetZ * w, y + h, z - dir.offsetX * w);
      tessellator.func_78377_a(x + dir.offsetZ * w, y + h, z + dir.offsetX * w);
      tessellator.func_78377_a(x + dir.offsetZ * w, y - 0.5, z + dir.offsetX * w);
      tessellator.func_78377_a(x - dir.offsetZ * w, y - 0.5, z - dir.offsetX * w);
      tessellator.func_78381_a();
   }

   private void renderHealth(ShieldBarrier shield, int color, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      FontRenderer fontRenderer = RenderManager.field_78727_a.func_78716_a();
      float scale = 0.0125F;
      float opacity = 0.3F;
      int h = 30;
      if (shield.healthDisplayTicks > 0) {
         float t = shield.healthDisplayTicks - partialTicks;
         t = FiskMath.animate(t, 60.0F, 0.0F, 10.0F, 4.0F);
         opacity += 0.7F * FiskMath.curve(t);
      }

      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-scale, -scale, scale);
      shield.getRenderer().render(0.0F, -h / 2, 0.0F, h, color, opacity);
   }

   private void drawShield(ShieldBarrier shield, int color, ShieldShader shader, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float w = shield.getWidth() / 2.0F;
      float h = shield.getHeight() / 2.0F;
      float t = SHRenderHelper.interpolate(shield.timer, shield.prevTimer);
      float opacity = 1.0F;
      if (shield.isDestroyed()) {
         opacity *= t;
      } else {
         double c4 = Math.PI * 2.0 / 3.0;
         opacity *= (float)(t == 0.0F ? 0.0 : (t == 1.0F ? 1.0 : Math.pow(2.0, -10.0F * t) * Math.sin((t * 10.0F - 0.75) * c4) + 1.0));
         opacity *= 0.4F + 0.6F * shield.getHealth() / shield.getMaxHealth();
         t = Math.min(t * 3.0F, 1.0F);
         w *= t * t * t;
      }

      if (shield.damageFlash > 0) {
         t = (shield.damageFlash - partialTicks) / 6.0F;
         opacity *= 1.0F - 0.2F * MathHelper.func_76126_a((float) Math.PI * t * 3.0F) - 0.2F * MathHelper.func_76126_a((float) Math.PI * t);
      }

      float bx = 0.3F;
      float by = 0.5F;
      float indent = 0.3F;
      float xbendLength = MathHelper.func_76129_c(bx * bx * w * w + indent * indent) / w;
      float ybendLength = MathHelper.func_76129_c(by * by * h * h + indent * indent) / h;
      float totU = 2.0F + xbendLength * 2.0F;
      float totV = 2.0F + ybendLength * 2.0F;
      float ux = xbendLength / totU;
      float uy = ybendLength / totV;
      bx++;
      by++;
      if (shader != null) {
         shader.setAR(w / h * totU / totV);
         shader.setSize(5.0F * h);
      }

      int a = Math.round(255.0F * opacity);
      tessellator.func_78382_b();
      tessellator.func_78384_a(color, a);
      tessellator.func_78374_a(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.func_78374_a(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.func_78374_a(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.func_78374_a(-w, -h, 0.0, ux, uy);
      tessellator.func_78374_a(-w * bx, h, indent, 0.0, 1.0F - uy);
      tessellator.func_78374_a(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.func_78374_a(-w, -h, 0.0, ux, uy);
      tessellator.func_78374_a(-w * bx, -h, indent, 0.0, uy);
      tessellator.func_78374_a(w * bx, h, indent, 1.0, 1.0F - uy);
      tessellator.func_78374_a(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.func_78374_a(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.func_78374_a(w * bx, -h, indent, 1.0, uy);
      tessellator.func_78374_a(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.func_78374_a(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.func_78374_a(w, h * by, indent, 1.0F - ux, 1.0);
      tessellator.func_78374_a(-w, h * by, indent, ux, 1.0);
      tessellator.func_78374_a(-w, -h, 0.0, ux, uy);
      tessellator.func_78374_a(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.func_78374_a(w, -h * by, indent, 1.0F - ux, 0.0);
      tessellator.func_78374_a(-w, -h * by, indent, ux, 0.0);
      tessellator.func_78381_a();
      tessellator.func_78371_b(4);
      tessellator.func_78384_a(color, a);
      tessellator.func_78374_a(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.func_78374_a(-w * bx, h, indent, 0.0, 1.0F - uy);
      tessellator.func_78374_a(-w, h * by, indent, ux, 1.0);
      tessellator.func_78374_a(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.func_78374_a(w * bx, h, indent, 1.0, 1.0F - uy);
      tessellator.func_78374_a(w, h * by, indent, 1.0F - ux, 1.0);
      tessellator.func_78374_a(-w, -h, 0.0, ux, uy);
      tessellator.func_78374_a(-w * bx, -h, indent, 0.0, uy);
      tessellator.func_78374_a(-w, -h * by, indent, ux, 0.0);
      tessellator.func_78374_a(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.func_78374_a(w * bx, -h, indent, 1.0, uy);
      tessellator.func_78374_a(w, -h * by, indent, 1.0F - ux, 0.0);
      tessellator.func_78381_a();
   }
}
