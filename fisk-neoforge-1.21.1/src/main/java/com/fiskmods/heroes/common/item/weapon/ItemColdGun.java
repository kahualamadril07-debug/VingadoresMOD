package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityColdBall;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.mode.ColdGunMode;
import com.fiskmods.heroes.common.item.mode.IModeChangingItem;
import com.fiskmods.heroes.common.item.mode.ModeState;
import com.fiskmods.heroes.common.network.MessageSHSound;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de ItemColdGun (1.7.10): arma de frio com modos GRENADE (bola de frio)
 * e BEAM (feixe continuo que congela entidades e forma camadas de gelo).
 * Adaptacoes 1.21.1: hooks use/onUseTick/releaseUsing/getUseDuration/onEntitySwing
 * e HitResult no lugar de MovingObjectPosition (Raytrace do port usa clip vanilla).
 * NOTA: o campo hitInfo do MOP original (distancia do hit) vira a distancia
 * olho->hit; a metadata do BlockIceLayer nao existe no port (bloco sem
 * propriedades de estado), a comparacao de metadata foi omitida;
 * TileEntityIceLayer.setThickness nao existe no port (incremento direto do campo);
 * os SRGs field_150395_bd/field_150329_H/field_150330_I foram assumidos como
 * TALL_GRASS/WATER/LAVA (os liquidos ja sao excluidos pelo instanceof LiquidBlock).
 */
public class ItemColdGun extends com.fiskmods.heroes.common.item.ItemUntextured implements ICooldownWeapon, IModeChangingItem<ColdGunMode> {
   public ItemColdGun() {
      super(new Item.Properties().durability(1).stacksTo(1)); // fiel: func_77625_d(1)
   }

   @Override
   public ModeState<ColdGunMode> getState() {
      return ColdGunMode.STATE;
   }

   @Override
   public void onChangeMode(Player player, ItemStack stack, ColdGunMode from, ColdGunMode to) {
      player.level().playSound(null, player.blockPosition(), SHSounds.ITEM_COLDGUN_AIM.getEvent(), SoundSource.PLAYERS, 1.0F, 0.9F - to.ordinal() * 0.1F);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.mode", ChatFormatting.AQUA + I18n.get(ColdGunMode.STATE.get(stack).getUnlocalizedName())));
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      Hero hero;
      if ((hero = HeroTracker.get(player)) != null
         && hero.hasPermission(player, "USE_COLD_GUN")
         && Vars.AIMING_TIMER.get(player) >= 1.0F
         && Vars.RECOIL.get(player) == 0.0F) {
         if (ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE) {
            if (!level.isClientSide()) {
               level.addFreshEntity(new EntityColdBall(level, player, DamageProfiles.COLD_BALL, 1.0F));
            }

            level.playSound(null, player.blockPosition(), SHSounds.ITEM_COLDGUN_GRENADE.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F);
            ICooldownWeapon.setRecoil(player, stack, hero);
            return InteractionResultHolder.success(stack);
         } else {
            player.startUsingItem(hand);
            if (!level.isClientSide()) {
               SHNetworkManager.wrapper.sendToDimension(new MessageSHSound(player, "cold_gun"), level.dimension());
            }
            return InteractionResultHolder.consume(stack);
         }
      }

      return InteractionResultHolder.pass(stack);
   }

   @Override
   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int count) {
      count = this.getUseDuration(stack, entity) - count;
      if (count > 10) {
         Player player = entity instanceof Player ? (Player) entity : null;
         Hero hero;
         if (player != null
            && Vars.AIMING_TIMER.get(player) >= 1.0F
            && Vars.RECOIL.get(player) == 0.0F
            && (hero = HeroTracker.get(player)) != null
            && hero.hasPermission(player, "USE_COLD_GUN")) {
            float intensity = Math.min((count - 10) / 5.0F, 1.0F);
            double range = Rule.RANGE_COLDGUN.get(player, hero) * intensity;
            HitResult mop = Raytrace.rayTrace(player, (float) range, 3, 1.0F);
            if (mop != null
               && (!(mop instanceof BlockHitResult)
                  || !(level.getBlockState(((BlockHitResult) mop).getBlockPos()).getBlock() instanceof LiquidBlock))) {
               mop = Raytrace.rayTrace(player, (float) range, 0, 1.0F);
            }

            if (mop != null) {
               if (!(mop instanceof BlockHitResult)) {
                  if (mop instanceof EntityHitResult && ((EntityHitResult) mop).getEntity() != null) {
                     Entity target = ((EntityHitResult) mop).getEntity();
                     target.hurt(ModDamageSources.FREEZE.apply(player), Rule.DMG_COLDGUN.get(player, hero));
                     if (target instanceof LivingEntity) {
                        LivingEntity living = (LivingEntity) target;
                        if (TemperatureHelper.getCurrentBodyTemperature(living) > 0.0F) {
                           TemperatureHelper.setTemperature(living, TemperatureHelper.getTemperature(living) - 0.1F);
                        }
                     }
                  }
               } else {
                  BlockHitResult bhr = (BlockHitResult) mop;
                  BlockPos pos = bhr.getBlockPos();
                  int x = pos.getX();
                  int y = pos.getY();
                  int z = pos.getZ();
                  Direction dir = bhr.getDirection();
                  int side = dir.get3DDataValue();
                  BlockState state = level.getBlockState(pos);
                  Block block = state.getBlock();
                  if (!(block instanceof LiquidBlock)
                     && (block == Blocks.TALL_GRASS || block == Blocks.WATER || block == Blocks.LAVA || state.canBeReplaced())) {
                     if (state.canBeReplaced() && block != Blocks.TALL_GRASS) {
                        side = 1;
                        dir = Direction.UP;
                     }
                  } else {
                     x += dir.getStepX();
                     y += dir.getStepY();
                     z += dir.getStepZ();
                  }

                  if (GriefRules.COLDGUN.get()) {
                     List<Entity> list = level.getEntities(null, new AABB(x, y, z, x + 1, y + 1, z + 1));
                     boolean canPlaceLayer = list.isEmpty();
                     if (canPlaceLayer
                        && FiskServerUtils.canEntityEdit(player, bhr, stack)
                        && level.getBlockState(pos).getBlock() == ModBlocks.iceLayer) {
                        BlockEntity te = level.getBlockEntity(pos);
                        if (te instanceof TileEntityIceLayer && ((TileEntityIceLayer) te).thickness < 64) {
                           canPlaceLayer = false;
                           ((TileEntityIceLayer) te).thickness++;
                        }
                     }

                     BlockPos placePos = new BlockPos(x, y, z);
                     if (canPlaceLayer
                        && !level.isClientSide()
                        && FiskServerUtils.canEntityEdit(player, x, y, z, side, stack)
                        && (level.isEmptyBlock(placePos)
                           || level.getBlockState(pos).getBlock() == ModBlocks.iceLayer)) {
                        level.setBlock(placePos, ModBlocks.iceLayer.defaultBlockState(), 3);
                     }
                  }
               }
            }

            if (level.isClientSide()) {
               EffectRenderHandler.addPersistent(player, EffectBeam.COLD_BEAM);
            } else if (count > 610) {
               player.stopUsingItem();
            }

            Vars.HEAT_VISION_LENGTH.set(player, mop != null && mop.getType() != HitResult.Type.MISS ? mop.getLocation().distanceTo(player.getEyePosition(1.0F)) : range);
         } else if (player != null) {
            player.stopUsingItem();
         }
      }
   }

   @Override
   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int count) {
      ICooldownWeapon.setRecoil(entity, stack);
      if (HeroTracker.has(entity)) {
         level.playSound(null, entity.blockPosition(), SHSounds.ITEM_COLDGUN_BEAM_STOP.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F);
      }
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @Override
   public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE ? Rule.COOLDOWN_COLDGUN.get(entity, hero) : 4;
   }
}
