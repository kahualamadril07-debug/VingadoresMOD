package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;

public class MessageShieldCreate extends AbstractMessage<MessageShieldCreate> {
   private ShieldBarrier shield;
   private int id;

   public MessageShieldCreate() {
   }

   public MessageShieldCreate(LivingEntity entity, ShieldBarrier shield) {
      this.id = entity.getEntityId();
      this.shield = shield;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.shield = new ShieldBarrier(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      this.shield.toBytes(buf);
   }

   @Override
   public void receive() {
      FiskTagSession.get(this.getWorld()).map(FiskTagSession::getMatch).ifPresent(t -> {
         Player player = FiskHeroes.proxy.getPlayer();
         t.shields.add(this.shield);
         if (player.getEntityId() == this.id) {
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, FTModifiers.SHIELD)) != null) {
               FTPlayerData.getData(player).triggerShieldCooldown(e);
            }

            player.swingItem();
         }
      });
   }
}
