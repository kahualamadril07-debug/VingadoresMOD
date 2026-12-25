package com.fiskmods.heroes.common.data;

import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de SHPlayerData (1.7.10) — 213 linhas originais: dados persistentes do jogador.
 * Campos fieis preservados (wornSuit, vanityCollection, dataContainer); comportamento completo
 * (update/save/load/sync — rede na fase 7) na fase 3 (lote dados do jogador).
 */
public class SHPlayerData {
   public HeroIteration wornSuit;
   public Set<HeroIteration> vanityCollection = new HashSet<>();
   public DataContainer dataContainer = new DataContainer(new DataSyncer());

   public SHPlayerData() {
   }

   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public static SHPlayerData getData(Player player) {
      // fiel: dados por jogador (attach capabilities na fase 3/7)
      return new SHPlayerData();
   }
}
