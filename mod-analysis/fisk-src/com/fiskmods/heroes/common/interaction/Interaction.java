package com.fiskmods.heroes.common.interaction;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;

public abstract class Interaction {
   public static final List<Interaction> REGISTRY = new ArrayList<>();
   public static final TargetPoint TARGET_NONE = new TargetPoint(0, 0.0, 0.0, 0.0, 0.0);
   public static final TargetPoint TARGET_ALL = null;
   private int id;

   public Interaction() {
   }

   public static void register(Interaction interaction) {
      interaction.id = REGISTRY.size();
      REGISTRY.add(interaction);
   }

   public static Interaction getInteraction(int id) {
      return REGISTRY.get(id);
   }

   public abstract boolean listen(EntityPlayer var1, EntityPlayer var2, InteractionInfo var3, Side var4);

   public abstract void receive(EntityPlayer var1, EntityPlayer var2, InteractionInfo var3, Side var4);

   public boolean tryListen(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (this.listen(sender, clientPlayer, info, side)) {
         this.receive(sender, clientPlayer, info, side);
         return true;
      } else {
         return false;
      }
   }

   public boolean syncWithServer() {
      return true;
   }

   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo info) {
      return new TargetPoint(player.field_71093_bK, player.field_70165_t, player.field_70163_u, player.field_70161_v, 32.0);
   }

   public int id() {
      return this.id;
   }
}
