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
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.Options;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent.Pre;
import org.lwjgl.opengl.GL11;

public enum ClientEventHandlerFT {
   INSTANCE;

   public static final String SCROLL_ABILITY_FUNC = "fisktagScroll";
   private final Minecraft mc = Minecraft.getMinecraft();
   private final List<Entity> loadedEntities = new ArrayList<>();

   ClientEventHandlerFT() {
   }

   public IntConsumer onScrollWheel(Hero hero) {
      if (!FTHelper.isGameInProgress(this.mc.theWorld)) {
         return null;
      } else {
         return hero != null && hero.getFuncBoolean(this.mc.thePlayer, "fisktagScroll", false) ? i -> {
            int curr = this.mc.thePlayer.inventory.currentItem;
            curr = (curr + i) % 2;
            if (curr < 0) {
               curr = 1;
            }

            this.mc.thePlayer.inventory.currentItem = curr;
            HudElementTutorial.get().get(TutorialElementAbility.class).ifPresent(TutorialElement::close);
         } : i -> {};
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent event) {
      if (this.mc.renderViewEntity != null && SpectatorHandler.isSpectating(this.mc.thePlayer)) {
         if (event.phase == Phase.START) {
            this.mc.gameSettings.thirdPersonView = 0;
            SpectatorHandler.applyTransformation(this.mc.renderViewEntity, false);
         } else {
            SpectatorHandler.applyTransformation(this.mc.renderViewEntity, true);
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase != Phase.START && !this.mc.isGamePaused() && this.mc.theWorld != null) {
         if (SpectatorHandler.isSpectating(this.mc.thePlayer)) {
            SpectatorHandler.update(this.mc);
         }

         ItemStack stack = this.mc.thePlayer.getHeldItem();
         FiskTagWeapon weapon;
         if (stack != null
            && (weapon = ItemFTWeapon.get(stack)) != null
            && this.mc.currentScreen == null
            && FTHelper.hasNewWeaponControls(this.mc.thePlayer, stack)) {
            boolean flag = IScopeWeapon.hasScope(stack) && this.mc.gameSettings.keyBindUseItem.getIsKeyPressed();
            if (flag && weapon.usesAmmo() && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(this.mc.thePlayer) > 0.0F)) {
               flag = false;
            }

            Vars.SCOPING.set(this.mc.thePlayer, flag).sync();
         }

         FiskTagSession session = FTMapData.get(this.mc.theWorld).getActiveSession();
         if (session != null) {
            if (this.mc.thePlayer != null && this.mc.currentScreen == null) {
               if (this.mc.thePlayer.capabilities.isCreativeMode || !GameSettings.isKeyDown(this.mc.gameSettings.keyBindInventory)) {
                  GuiSelectWeapon.INSTANCE.closed = false;
               } else if (!GuiSelectWeapon.INSTANCE.closed) {
                  this.mc.displayGuiScreen(GuiSelectWeapon.INSTANCE.init());
               }
            }

            if (session.getMatch() != null) {
               if (this.mc.theWorld.provider.dimensionId == 0) {
                  for (ControlPoint point : session.getMatch().controlPoints) {
                     point.tick(this.mc.theWorld, session.getMatch());
                  }

                  session.getMatch().shields.removeIf(t -> t.tick(this.mc.theWorld));
                  this.loadedEntities.clear();
                  this.loadedEntities.addAll(this.mc.theWorld.loadedEntityList);

                  for (Entity entity : this.loadedEntities) {
                     if (entity instanceof EntityGrenade) {
                        LivingEntity thrower = ((EntityGrenade)entity).getThrower();
                        if (thrower != null) {
                           Vec3 rgb = ScoreTeam.optional(thrower).map(t -> SHRenderHelper.getColorFromHex(t.getGameColor()), SHRenderHelper.WHITE);
                           float f = 0.25F;

                           for (int i = -1; i <= 1; i++) {
                              double x = entity.posX + entity.motionX * f * i;
                              double y = entity.posY + entity.motionY * f * i;
                              double z = entity.posZ + entity.motionZ * f * i;
                              EntityFX particle = SHParticlesClient.spawnParticleClient(
                                 SHParticleType.ENERGY_SMOKE, x, y, z, rgb.xCoord, rgb.yCoord, rgb.zCoord, 128.0
                              );
                              if (particle != null) {
                                 particle.multipleParticleScaleBy(2.0F);
                              }
                           }
                        }
                     }
                  }
               }

               if (this.mc.thePlayer != null) {
                  HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
                  if (iter != null && iter.hero.getFuncBoolean(this.mc.thePlayer, "fisktagScroll", false)) {
                     this.mc.thePlayer.inventory.currentItem = Mth.clamp_int(this.mc.thePlayer.inventory.currentItem, 0, 1);
                  } else {
                     this.mc.thePlayer.inventory.currentItem = 0;
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderLivingPre(Pre event) {
      if (this.mc.thePlayer != null && event.entity instanceof Player) {
         if (FTHelper.isGameInProgress(event.entity.worldObj) && FTHelper.isFiskTagActive(event.entity.worldObj)) {
            FTPlayerData.PlayerState state = FTPlayerData.PlayerState.get(event.entity);
            if (state == FTPlayerData.PlayerState.SPECTATING || !state.isPlaying() && FTPlayerData.PlayerState.get(this.mc.thePlayer).isPlaying()) {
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
      if (this.mc.thePlayer != null && event.entity instanceof Player && FTHelper.isFiskTagActive(event.entity.worldObj)) {
         FiskTagMatch match = FiskTagSession.get(event.entity.worldObj).map(FiskTagSession::getMatch).orElse(null);
         if (match != null) {
            if (SpectatorHandler.isSpectating(this.mc.thePlayer)) {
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
               if (team != null && !team.isMember(this.mc.thePlayer)) {
                  event.setCanceled(true);
                  return;
               }
            }
         }

         if (Minecraft.isGuiEnabled()
            && event.entity != RenderManager.instance.livingPlayer
            && !event.entity.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)
            && event.entity.riddenByEntity == null) {
            float scale = 0.02666667F;
            double distSq = event.entity.getDistanceSqToEntity(RenderManager.instance.livingPlayer);
            float maxRange = event.entity.isSneaking() ? RendererLivingEntity.NAME_TAG_RANGE_SNEAK : RendererLivingEntity.NAME_TAG_RANGE;
            if (distSq >= maxRange * maxRange) {
               return;
            }

            event.setCanceled(true);
            FontRenderer fontRenderer = RenderManager.instance.getFontRenderer();
            Tessellator tessellator = Tessellator.instance;
            String text = event.entity.getFormattedCommandSenderName().getFormattedText();
            int textWidth = fontRenderer.getStringWidth(text) / 2;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)event.x, (float)event.y + event.entity.height + 0.5F, (float)event.z);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-scale, -scale, scale);
            GL11.glEnable(3042);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            if (event.entity.isSneaking()) {
               GL11.glTranslatef(0.0F, 0.25F / scale, 0.0F);
            } else {
               GL11.glDisable(2929);
            }

            Experience e = FTPlayerData.getData((Player)event.entity).getExperience();
            float minX = -textWidth - 1 - 10;
            float maxX = textWidth + 1;
            GL11.glTranslatef(5.0F, 0.0F, 0.0F);
            GL11.glDisable(3553);
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
            tessellator.addVertex(minX, -1.0, 0.0);
            tessellator.addVertex(minX, 8.0, 0.0);
            tessellator.addVertex(maxX, 8.0, 0.0);
            tessellator.addVertex(maxX, -1.0, 0.0);
            tessellator.draw();
            GL11.glEnable(3553);
            if (event.entity.isSneaking()) {
               GL11.glDepthMask(true);
               fontRenderer.drawString(text, -textWidth, 0, 553648127);
               this.renderExperienceBadge(e.getLevel(), textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
            } else {
               fontRenderer.drawString(text, -textWidth, 0, 553648127);
               this.renderExperienceBadge(e.getLevel(), textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
               GL11.glEnable(2929);
               GL11.glDepthMask(true);
               fontRenderer.drawString(text, -textWidth, 0, -1);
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
      if (event.gui instanceof GuiGameOver && FTHelper.isFiskTagActive(this.mc.theWorld)) {
         this.mc.thePlayer.respawnPlayer();
         event.setCanceled(true);
      } else if (event.gui instanceof InventoryEffectRenderer
         && FTHelper.isFiskTagActive(this.mc.theWorld)
         && !this.mc.thePlayer.capabilities.isCreativeMode) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
      int x = event.target.blockX;
      int y = event.target.blockY;
      int z = event.target.blockZ;
      if (this.mc.theWorld.getBlock(x, y, z) == FTBlocks.barrier
         && (event.currentItem == null || event.currentItem.getItem() != Item.getItemFromBlock(FTBlocks.barrier))) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderEquipment(RenderEquipmentEvent event) {
      if (event.renderer instanceof RewardGemRenderer && FTHelper.isGameInProgress(this.mc.theWorld)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
      if (SpectatorHandler.isSpectating(this.mc.thePlayer)) {
         event.setCanceled(true);
      }
   }
}
