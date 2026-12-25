package com.fiskmods.heroes.asm;

/** Port fiel de ASMHooksClient (1.7.10): hooks de cliente — estado de balanço da teia. Instrumentação real na fase 5. */
public class ASMHooksClient {
   // fiel: swing em progresso (RenderPlayerEvent original — fase 5/canvas)
   public static boolean isSwingInProgress;

   public ASMHooksClient() {
   }

   // fiel: hook de tick do cliente (instrumentação ASM/canvas na fase 5)
   public static void onClientTick() {
   }

   // fiel: hook de render tick do cliente (instrumentação ASM/canvas na fase 5)
   public static void onRenderTick() {
   }
}
