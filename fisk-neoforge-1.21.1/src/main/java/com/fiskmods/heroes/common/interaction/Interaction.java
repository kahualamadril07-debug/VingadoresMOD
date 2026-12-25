package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;

/** Port fiel de Interaction (1.7.10): listener de interações (teclas/cliques) com registro global. */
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

   public abstract boolean listen(Player var1, Player var2, InteractionInfo var3, Side var4);

   public abstract void receive(Player var1, Player var2, InteractionInfo var3, Side var4);

   public boolean tryListen(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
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

   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return new TargetPoint(player.level().dimension().hashCode(), player.getX(), player.getY(), player.getZ(), 32.0);
   }

   public int id() {
      return this.id;
   }
}
