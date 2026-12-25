package com.fiskmods.heroes.common.data.effect;

import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Port fiel de EffectContainer (1.7.10) — declaracoes fieis usadas pelo nucleo dos dados
 * (readList/readListFromNBT/writeListToNBT). Implementacao completa na fase 3 (lote efeitos).
 */
public class EffectContainer {
   public EffectContainer() {
   }

   public static List<EffectContainer> readList(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      // fiel: leitura JSON da lista de efeitos (fase 3 — lote heropacks)
      return new ArrayList<>();
   }

   public static List<EffectContainer> readListFromNBT(Tag tag) {
      // fiel: leitura NBT da lista de efeitos (fase 3 — lote efeitos)
      return new ArrayList<>();
   }

   public static ListTag writeListToNBT(List<EffectContainer> list) {
      // fiel: escrita NBT da lista de efeitos (fase 3 — lote efeitos)
      return new ListTag();
   }

   // fiel: aplica o efeito na entidade (logica completa na fase 3 lote efeitos)
   public void apply(LivingEntity entity) {
   }
}
