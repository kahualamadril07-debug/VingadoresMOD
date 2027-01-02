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
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.particle.SHParticleType;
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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de ClientEventHandlerFT (fisktag 1.7.10): eventos de cliente do fisktag.
 * NOTA (1.21.1): o onRenderTick vira RenderFrameEvent.Pre/Post (força 1ª pessoa via
 * Options.setCameraType); na placa de nome, as checagens de alcance/invisibilidade do
 * 1.7 são implícitas (o evento só dispara quando o vanilla desenharia a etiqueta) e a
 * escala da partícula de trilha (func_70541_f) não tem equivalente no Particle vanilla.
 */
@OnlyIn(Dist.CLIENT)
public enum ClientEventHandlerFT {
   INSTANCE;

   public static final String SCROLL_ABILITY_FUNC = "fisktagScroll";
   private final Minecraft mc = Minecraft.getInstance();
   private final List<Entity> loadedEntities = new ArrayList<>();

   ClientEventHandlerFT() {
   }

   public IntConsumer onScrollWheel(Hero hero) {
      if (!FTHelper.isGameInProgress(this.mc.level)) {
         return null;
      } else {
         return hero != null && hero.getFuncBoolean(this.mc.player, "fisktagScroll", false) ? i -> {
            int curr = this.mc.player.getInventory().selected;
            curr = (curr + i) % 2;
            if (curr < 0) {
               curr = 1;
            }

            this.mc.player.getInventory().selected = curr;
            HudElementTutorial.get().get(TutorialElementAbility.class).ifPresent(TutorialElement::close);
         } : i -> {};
      }
   }

   @SubscribeEvent
   public void onRenderFramePre(RenderFrameEvent.Pre event) {
      if (this.mc.getCameraEntity() != null && SpectatorHandler.isSpectating(this.mc.player)) {
         this.mc.options.setCameraType(CameraType.FIRST_PERSON);
         SpectatorHandler.applyTransformation(this.mc.getCameraEntity(), false);
      }
   }

   @SubscribeEvent
   public void onRenderFramePost(RenderFrameEvent.Post event) {
      if (this.mc.getCameraEntity() != null && SpectatorHandler.isSpectating(this.mc.player)) {
         SpectatorHandler.applyTransformation(this.mc.getCameraEntity(), true);
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (!this.mc.isPaused() && this.mc.level != null) {
         if (this.mc.player != null && SpectatorHandler.isSpectating(this.mc.player)) {
            SpectatorHandler.update(this.mc);
         }

         ItemStack stack = this.mc.player.getMainHandItem();
         FiskTagWeapon weapon;
         if (stack != null
            && (weapon = ItemFTWeapon.get(stack)) != null
            && this.mc.screen == null
            && FTHelper.hasNewWeaponControls(this.mc.player, stack)) {
            boolean flag = IScopeWeapon.hasScope(stack) && this.mc.options.keyUse.isDown();
            if (flag && weapon.usesAmmo() && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(this.mc.player) > 0.0F)) {
               flag = false;
            }

            Vars.SCOPING.set(this.mc.player, flag).sync();
         }

         FiskTagSession session = FTMapData.get(this.mc.level).getActiveSession();
         if (session != null) {
            if (this.mc.player != null && this.mc.screen == null) {
               if (this.mc.player.getAbilities().mayfly || !this.mc.options.keyPlayerList.isDown()) {
                  GuiSelectWeapon.INSTANCE.closed = false;
               } else if (!GuiSelectWeapon.INSTANCE.closed) {
                  this.mc.setScreen(GuiSelectWeapon.INSTANCE.open());
               }
            }

            if (this.mc.level.dimension() == Level.OVERWORLD && session.getMatch() != null) {
               for (ControlPoint point : session.getMatch().controlPoints) {
                  point.tick(this.mc.level, session.getMatch());
               }

               session.getMatch().shields.removeIf(t -> t.tick(this.mc.level));
               this.loadedEntities.clear();
               for (Entity entity : this.mc.level.entitiesForRendering()) {
                  this.loadedEntities.add(entity);
               }
               for (Entity entity : this.loadedEntities) {
                  if (entity instanceof EntityGrenade grenade) {
                     LivingEntity thrower = grenade.getThrower();
                     if (thrower != null) {
                        net.minecraft.world.phys.Vec3 rgb = ScoreTeam.optional(thrower).map(t -> SHRenderHelper.getColorFromHex(t.getGameColor()), SHRenderHelper.WHITE);
                        float f = 0.25F;

                        for (int i = -1; i <= 1; i++) {
                           double x = entity.getX() + entity.getDeltaMovement().x * f * i;
                           double y = entity.getY() + entity.getDeltaMovement().y * f * i;
                           double z = entity.getZ() + entity.getDeltaMovement().z * f * i;
                           Particle particle = SHParticlesClient.spawnParticleClient(
                              SHParticleType.ENERGY_SMOKE, x, y, z, rgb.x, rgb.y, rgb.z, 128.0
                           );
                           if (particle != null) {
                              // NOTA (1.21.1): particle.func_70541_f(2.0F) sem equivalente no Particle vanilla
                           }
                        }
                     }
                  }
               }
            }

            if (session.getMatch() != null && this.mc.player != null) {
               HeroIteration iter = HeroTracker.iter(this.mc.player);
               if (iter != null && iter.hero.getFuncBoolean(this.mc.player, "fisktagScroll", false)) {
                  this.mc.player.getInventory().selected = Mth.clamp(this.mc.player.getInventory().selected, 0, 1);
               } else {
                  this.mc.player.getInventory().selected = 0;
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderLivingPre(RenderLivingEvent.Pre event) {
      if (this.mc.player != null && event.getEntity() instanceof Player player) {
         if (FTHelper.isGameInProgress(player.level()) && FTHelper.isFiskTagActive(player.level())) {
            FTPlayerData.PlayerState state = FTPlayerData.PlayerState.get(player);
            if (state == FTPlayerData.PlayerState.SPECTATING || !state.isPlaying() && FTPlayerData.PlayerState.get(this.mc.player).isPlaying()) {
               event.setCanceled(true);
            }
         }
      }
   }

   private void renderExperienceBadge(PoseStack pose, int level, int nameWidth, float r, float g, float b, float a) {
      float scale = 0.4375F;
      pose.pushPose();
      pose.translate(-nameWidth - 5.5F, 3.5F, 0.0D);
      pose.scale(scale, scale, -scale);
      ExperienceBarRenderer.drawDropshadowIcon(pose, -8, -8, level, r, g, b, a);
      pose.popPose();
   }

   @SubscribeEvent
   public void onRenderLivingSpecialsPre(RenderNameTagEvent event) {
      if (this.mc.player != null && event.getEntity() instanceof Player player && FTHelper.isFiskTagActive(player.level())) {
         FiskTagMatch match = FiskTagSession.get(player.level()).map(FiskTagSession::getMatch).orElse(null);
         if (match != null) {
            if (SpectatorHandler.isSpectating(this.mc.player)) {
               if (!FTPlayerData.PlayerState.get(player).isPlaying()) {
                  event.setCanRender(TriState.FALSE);
                  return;
               }
            } else {
               if (!match.getGamemode().isTeamBased()) {
                  event.setCanRender(TriState.FALSE);
                  return;
               }

               ScoreTeam team = ScoreTeam.get(player);
               if (team != null && !team.isMember(this.mc.player)) {
                  event.setCanRender(TriState.FALSE);
                  return;
               }
            }
         }

         if (player != this.mc.getCameraEntity() && !player.isPassenger()) {
            event.setCanRender(TriState.FALSE);
            PoseStack pose = event.getPoseStack();
            MultiBufferSource buffers = event.getMultiBufferSource();
            Font font = this.mc.font;
            String text = event.getContent().getString();
            int textWidth = font.width(text) / 2;
            float scale = 0.02666667F;
            pose.pushPose();
            pose.translate(0.0, player.getBbHeight() + 0.5F, 0.0);
            pose.mulPose(this.mc.gameRenderer.getMainCamera().rotation());
            pose.mulPose(new Quaternionf().setAngleAxis((float)Math.PI, new Vector3f(0.0F, 1.0F, 0.0F)));
            pose.scale(-scale, -scale, scale);
            int level = FTPlayerData.getData(player).getExperience().getLevel();
            float minX = -textWidth - 1 - 10;
            float maxX = textWidth + 1;
            pose.translate(5.0F, 0.0F, 0.0F);
            boolean sneak = player.isShiftKeyDown();
            if (!sneak) {
               RenderSystem.disableDepthTest();
            }

            // NOTA (1.21.1): fundo via Tesselator POSITION_COLOR (o par GL imediato do 1.7)
            RenderSystem.setShader(com.mojang.blaze3d.shaders.GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.vertex.BufferBuilder bgBuffer = com.mojang.blaze3d.vertex.Tesselator.getInstance()
               .begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
            Matrix4f matrix = pose.last().pose();
            bgBuffer.addVertex(matrix, minX, -1.0F, 0.0F).setColor(0.0F, 0.0F, 0.0F, 0.25F);
            bgBuffer.addVertex(matrix, minX, 8.0F, 0.0F).setColor(0.0F, 0.0F, 0.0F, 0.25F);
            bgBuffer.addVertex(matrix, maxX, 8.0F, 0.0F).setColor(0.0F, 0.0F, 0.0F, 0.25F);
            bgBuffer.addVertex(matrix, maxX, -1.0F, 0.0F).setColor(0.0F, 0.0F, 0.0F, 0.25F);
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(bgBuffer.build());
            RenderSystem.disableBlend();
            if (sneak) {
               pose.translate(0.0F, 0.25F / scale, 0.0F);
               RenderSystem.enableDepthTest();
               font.drawInBatch(text, -textWidth, 0, 553648127, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, event.getPackedLight());
               this.renderExperienceBadge(pose, level, textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
            } else {
               font.drawInBatch(text, -textWidth, 0, 553648127, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, event.getPackedLight());
               this.renderExperienceBadge(pose, level, textWidth, 1.0F, 1.0F, 1.0F, 0.125F);
               RenderSystem.enableDepthTest();
               font.drawInBatch(text, -textWidth, 0, -1, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, event.getPackedLight());
               this.renderExperienceBadge(pose, level, textWidth, 1.0F, 1.0F, 1.0F, 1.0F);
            }

            pose.popPose();
         }
      }
   }

   @SubscribeEvent
   public void onGuiOpen(ScreenEvent.Opening event) {
      if (event.getNewScreen() instanceof DeathScreen && FTHelper.isFiskTagActive(this.mc.level)) {
         this.mc.player.respawn();
         event.setCanceled(true);
      } else if (event.getNewScreen() instanceof InventoryScreen
         && FTHelper.isFiskTagActive(this.mc.level)
         && !this.mc.player.getAbilities().mayfly) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(RenderHighlightEvent.Block event) {
      BlockPos pos = event.getTarget().getBlockPos();
      ItemStack currentItem = this.mc.player.getMainHandItem();
      if (this.mc.level.getBlockState(pos).getBlock() == FTBlocks.barrier
         && (currentItem.isEmpty() || currentItem.getItem() != Item.byBlock(FTBlocks.barrier))) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderEquipment(RenderEquipmentEvent event) {
      if (event.renderer instanceof RewardGemRenderer && FTHelper.isGameInProgress(this.mc.level)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
      if (this.mc.player != null && SpectatorHandler.isSpectating(this.mc.player)) {
         event.setCanceled(true);
      }
   }
}
