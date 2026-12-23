package com.fiskmods.fisktag.common.event;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.SpectatorHandler;
import com.fiskmods.fisktag.client.gui.ExperienceBarRenderer;
import com.fiskmods.fisktag.client.gui.GuiSelectWeapon;
import com.fiskmods.fisktag.client.gui.HudElementTutorial;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElement;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementAbility;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.render.equipment.RenderEquipmentEvent;
import com.fiskmods.heroes.client.render.equipment.RewardGemRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent.Pre;
import org.lwjgl.opengl.GL11;

public enum ClientEventHandlerFT {
   INSTANCE;

   public static final String SCROLL_ABILITY_FUNC = "fisktagScroll";
   private final Minecraft mc = Minecraft.func_71410_x();
   private final List<Entity> loadedEntities = new ArrayList<>();

   ClientEventHandlerFT() {
   }

   public IntConsumer onScrollWheel(Hero hero) {
      if (!FTHelper.isGameInProgress(this.mc.field_71441_e)) {
         return null;
      } else {
         return hero != null && hero.getFuncBoolean(this.mc.field_71439_g, "fisktagScroll", false) ? i -> {
            int curr = this.mc.field_71439_g.field_71071_by.field_70461_c;
            curr = (curr + i) % 2;
            if (curr < 0) {
               curr = 1;
            }

            this.mc.field_71439_g.field_71071_by.field_70461_c = curr;
            HudElementTutorial.get().get(TutorialElementAbility.class).ifPresent(TutorialElement::close);
         } : i -> {};
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent event) {
      if (this.mc.field_71451_h != null && SpectatorHandler.isSpectating(this.mc.field_71439_g)) {
         if (event.phase == Phase.START) {
            this.mc.field_71474_y.field_74320_O = 0;
            SpectatorHandler.applyTransformation(this.mc.field_71451_h, false);
         } else {
            SpectatorHandler.applyTransformation(this.mc.field_71451_h, true);
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase != Phase.START && !this.mc.func_147113_T() && this.mc.field_71441_e != null) {
         if (SpectatorHandler.isSpectating(this.mc.field_71439_g)) {
            SpectatorHandler.update(this.mc);
         }

         ItemStack stack = this.mc.field_71439_g.func_70694_bm();
         FiskTagWeapon weapon;
         if (stack != null
            && (weapon = ItemFTWeapon.get(stack)) != null
            && this.mc.field_71462_r == null
            && FTHelper.hasNewWeaponControls(this.mc.field_71439_g, stack)) {
            boolean flag = IScopeWeapon.hasScope(stack) && this.mc.field_71474_y.field_74313_G.func_151470_d();
            if (flag && weapon.usesAmmo() && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(this.mc.field_71439_g) > 0.0F)) {
               flag = false;
            }

            Vars.SCOPING.set(this.mc.field_71439_g, flag).sync();
         }

         FiskTagSession session = FTMapData.get(this.mc.field_71441_e).getActiveSession();
         if (session != null) {
            if (this.mc.field_71439_g != null && this.mc.field_71462_r == null) {
               if (this.mc.field_71439_g.field_71075_bZ.field_75098_d || !GameSettings.func_100015_a(this.mc.field_71474_y.field_151445_Q)) {
                  GuiSelectWeapon.INSTANCE.closed = false;
               } else if (!GuiSelectWeapon.INSTANCE.closed) {
                  this.mc.func_147108_a(GuiSelectWeapon.INSTANCE.init());
               }
            }

            if (session.getMatch() != null) {
               if (this.mc.field_71441_e.field_73011_w.field_76574_g == 0) {
                  for (ControlPoint point : session.getMatch().controlPoints) {
                     point.tick(this.mc.field_71441_e, session.getMatch());
                  }

                  session.getMatch().shields.removeIf(t -> t.tick(this.mc.field_71441_e));
                  this.loadedEntities.clear();
                  this.loadedEntities.addAll(this.mc.field_71441_e.field_72996_f);

                  for (Entity entity : this.loadedEntities) {
                     if (entity instanceof EntityGrenade) {
                        EntityLivingBase thrower = ((EntityGrenade)entity).func_85052_h();
                        if (thrower != null) {
                           Vec3 rgb = ScoreTeam.optional(thrower).map(t -> SHRenderHelper.getColorFromHex(t.getGameColor()), SHRenderHelper.WHITE);
                           float f = 0.25F;

                           for (int i = -1; i <= 1; i++) {
                              double x = entity.field_70165_t + entity.field_70159_w * f * i;
                              double y = entity.field_70163_u + entity.field_70181_x * f * i;
                              double z = entity.field_70161_v + entity.field_70179_y * f * i;
                              EntityFX particle = SHParticlesClient.spawnParticleClient(
                                 SHParticleType.ENERGY_SMOKE, x, y, z, rgb.field_72450_a, rgb.field_72448_b, rgb.field_72449_c, 128.0
                              );
                              if (particle != null) {
                                 particle.func_70541_f(2.0F);
                              }
                           }
                        }
                     }
                  }
               }

               if (this.mc.field_71439_g != null) {
                  HeroIteration iter = HeroTracker.iter(this.mc.field_71439_g);
                  if (iter != null && iter.hero.getFuncBoolean(this.mc.field_71439_g, "fisktagScroll", false)) {
                     this.mc.field_71439_g.field_71071_by.field_70461_c = MathHelper.func_76125_a(this.mc.field_71439_g.field_71071_by.field_70461_c, 0, 1);
                  } else {
                     this.mc.field_71439_g.field_71071_by.field_70461_c = 0;
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderLivingPre(Pre event) {
      if (this.mc.field_71439_g != null && event.entity instanceof EntityPlayer) {
         if (FTHelper.isGameInProgress(event.entity.field_70170_p) && FTHelper.isFiskTagActive(event.entity.field_70170_p)) {
            FTPlayerData.PlayerState state = FTPlayerData.PlayerState.get(event.entity);
            if (state == FTPlayerData.PlayerState.SPECTATING || !state.isPlaying() && FTPlayerData.PlayerState.get(this.mc.field_71439_g).isPlaying()) {
               event.setCanceled(true);
            }
         }
      }
   }

   private void renderExperienceBadge(int level, int nameWidth, float r, float g, float b, float a) {
      float scale = 0.4375F;
      GL11.glPushMatrix();
      GL11.glTranslatef(-nameWidth - 5.5F, 3.5F, 0.0F);
      GL11.glScalef(scale, scale, -scale);
      ExperienceBarRenderer.drawDropshadowIcon(-8, -8, level, r, g, b, a);
      GL11.glPopMatrix();
   }

   @SubscribeEvent
   public void onRenderLivingSpecialsPre(net.minecraftforge.client.event.RenderLivingEvent.Specials.Pre event) {
      if (this.mc.field_71439_g != null && event.entity instanceof EntityPlayer && FTHelper.isFiskTagActive(event.entity.field_70170_p)) {
         FiskTagMatch match = FiskTagSession.get(event.entity.field_70170_p).map(FiskTagSession::getMatch).orElse(null);
         if (match != null) {
            if (SpectatorHandler.isSpectating(this.mc.field_71439_g)) {
               if (!FTPlayerData.PlayerState.get(event.entity).isPlaying()) {
                  event.setCanceled(true);
                  return;
               }
            } else {
               if (!match.getGamemode().isTeamBased()) {
                  event.setCanceled(true);
                  return;
               }

               ScoreTeam team = ScoreTeam.get(event.entity);
               if (team != null && !team.isMember(this.mc.field_71439_g)) {
                  event.setCanceled(true);
                  return;
               }
            }
         }

         if (Minecraft.func_71382_s()
            && event.entity != RenderManager.field_78727_a.field_78734_h
            && !event.entity.func_98034_c(Minecraft.func_71410_x().field_71439_g)
            && event.entity.field_70153_n == null) {
            float scale = 0.02666667F;
            double distSq = event.entity.func_70068_e(RenderManager.field_78727_a.field_78734_h);
            float maxRange = event.entity.func_70093_af() ? RendererLivingEntity.NAME_TAG_RANGE_SNEAK : RendererLivingEntity.NAME_TAG_RANGE;
            if (distSq >= maxRange * maxRange) {
               return;
            }

            event.setCanceled(true);
            FontRenderer fontRenderer = RenderManager.field_78727_a.func_78716_a();
            Tessellator tessellator = Tessellator.field_78398_a;
            String text = event.entity.func_145748_c_().func_150254_d();
            int textWidth = fontRenderer.func_78256_a(text) / 2;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)event.x, (float)event.y + event.entity.field_70131_O + 0.5F, (float)event.z);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-scale, -scale, scale);
            GL11.glEnable(3042);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            if (event.entity.func_70093_af()) {
               GL11.glTranslatef(0.0F, 0.25F / scale, 0.0F);
            } else {
               GL11.glDisable(2929);
            }

            Experience e = FTPlayerData.getData((EntityPlayer)event.entity).getExperience();
            float minX = -textWidth - 1 - 10;
            float maxX = textWidth + 1;
            GL11.glTranslatef(5.0F, 0.0F, 0.0F);
            GL11.glDisable(3553);
            tessellator.func_78382_b();
            tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.25F);
            tessellator.func_78377_a(minX, -1.0, 0.0);
            tessellator.func_78377_a(minX, 8.0, 0.0);
            tessellator.func_78377_a(maxX, 8.0, 0.0);
            tessellator.func_78377_a(maxX, -1.0, 0.0);
            tessellator.func_78381_a();
            GL11.glEnable(3553);
            if (event.entity.func_70093_af()) {
               GL11.glDepthMask(true);
               fontRenderer.func_78276_b(text, -textWidth, 0, 553648127);
               this.renderExperienceBadge(e.getLevel(), textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
            } else {
               fontRenderer.func_78276_b(text, -textWidth, 0, 553648127);
               this.renderExperienceBadge(e.getLevel(), textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
               GL11.glEnable(2929);
               GL11.glDepthMask(true);
               fontRenderer.func_78276_b(text, -textWidth, 0, -1);
               this.renderExperienceBadge(e.getLevel(), textWidth, 1.0F, 1.0F, 1.0F, 1.0F);
            }

            GL11.glEnable(2896);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
         }
      }
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent event) {
      if (event.gui instanceof GuiGameOver && FTHelper.isFiskTagActive(this.mc.field_71441_e)) {
         this.mc.field_71439_g.func_71004_bE();
         event.setCanceled(true);
      } else if (event.gui instanceof InventoryEffectRenderer
         && FTHelper.isFiskTagActive(this.mc.field_71441_e)
         && !this.mc.field_71439_g.field_71075_bZ.field_75098_d) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
      int x = event.target.field_72311_b;
      int y = event.target.field_72312_c;
      int z = event.target.field_72309_d;
      if (this.mc.field_71441_e.func_147439_a(x, y, z) == FTBlocks.barrier
         && (event.currentItem == null || event.currentItem.func_77973_b() != Item.func_150898_a(FTBlocks.barrier))) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderEquipment(RenderEquipmentEvent event) {
      if (event.renderer instanceof RewardGemRenderer && FTHelper.isGameInProgress(this.mc.field_71441_e)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
      if (SpectatorHandler.isSpectating(this.mc.field_71439_g)) {
         event.setCanceled(true);
      }
   }
}
