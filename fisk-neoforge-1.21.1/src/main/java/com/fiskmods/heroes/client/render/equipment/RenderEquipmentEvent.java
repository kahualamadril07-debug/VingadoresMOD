// Port fiel do original 1.7.10 (Fase 6o) - evento cancelavel de render de equipamento.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class RenderEquipmentEvent extends Event implements ICancellableEvent {
   public final Player player;
   public final HeroIteration iter;
   public final EquipmentRenderer renderer;
   public float xOffset;
   public float yOffset;
   public float zOffset;

   public RenderEquipmentEvent(Player player, HeroIteration iter, EquipmentRenderer renderer, float xOffset, float yOffset, float zOffset) {
      this.player = player;
      this.iter = iter;
      this.renderer = renderer;
      this.xOffset = xOffset;
      this.yOffset = yOffset;
      this.zOffset = zOffset;
   }

   public RenderEquipmentEvent(Player player, HeroIteration iter, EquipmentRenderer renderer, float[] offset) {
      this(player, iter, renderer, offset[0], offset[1], offset[2]);
   }

}
