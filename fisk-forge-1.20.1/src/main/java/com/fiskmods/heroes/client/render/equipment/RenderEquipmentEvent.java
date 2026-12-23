package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraft.world.level.entity.player.Player;

@Cancelable
public class RenderEquipmentEvent extends Event {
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
