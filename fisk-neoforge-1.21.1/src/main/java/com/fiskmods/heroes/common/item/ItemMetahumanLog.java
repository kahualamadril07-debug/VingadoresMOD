package com.fiskmods.heroes.common.item;

/** Port fiel de ItemMetahumanLog (1.7.10): item icone da aba fiskheroes + clearCache (no-op c/ NOTA). */
public class ItemMetahumanLog extends net.minecraft.world.item.Item {
   public ItemMetahumanLog() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: clearCache original limpa o CACHE de livros do dominio — o cache nao existe no port
   // ainda (GUI do livro adiada); metodo presente p/ o BookHandler fiel.
   public static void clearCache(String domain) {
   }
}
