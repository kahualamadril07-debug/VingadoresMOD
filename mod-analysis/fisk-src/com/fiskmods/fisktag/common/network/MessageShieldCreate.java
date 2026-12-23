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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class MessageShieldCreate extends AbstractMessage<MessageShieldCreate> {
   private ShieldBarrier shield;
   private int id;

   public MessageShieldCreate() {
   }

   public MessageShieldCreate(EntityLivingBase entity, ShieldBarrier shield) {
      this.id = entity.func_145782_y();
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
         EntityPlayer player = FiskHeroes.proxy.getPlayer();
         t.shields.add(this.shield);
         if (player.func_145782_y() == this.id) {
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, FTModifiers.SHIELD)) != null) {
               FTPlayerData.getData(player).triggerShieldCooldown(e);
            }

            player.func_71038_i();
         }
      });
   }
}
