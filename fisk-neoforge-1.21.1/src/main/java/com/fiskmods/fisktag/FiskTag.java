package com.fiskmods.fisktag;

/**
 * Port fiel de FiskTag (fisktag 1.7.10): constantes do mod fisktag.
 * NOTA (1.21.1): no port o fisktag é um sub-mod do FiskHeroes (mesmo jar/mod) — o
 * `@Mod`/ciclo de vida (`preInit`/`init`/`serverStart`/`missingMappings` e os campos
 * instance/proxy) moram no `FiskHeroes`; o comando `/fisktag` é registrado via
 * `RegisterCommandsEvent` e o descarte de mapeamentos legados (`burst`, `shotgun`…)
 * não tem equivalente (ids atuais já nascem nos nomes novos).
 */
public class FiskTag {
   public static final String MODID = "fisktag";
   public static final String NAME = "FiskTag";
   public static final float CAPTURE_RANGE = 1.0F;
   public static final float CAPTURE_HEIGHT = 2.0F;
   public static final int CONTROL_POINT_EDGES = 24;
   public static final int TICKS_CAPTURE_ANIMATION = 6;
   public static final int WEAPON_SPRINT_SHOOT_DELAY = 8;
   public static final int WEAPON_SPRINT_RELAX_DELAY = 10;
   public static final float WEAPON_SCOPE_SLOWDOWN = 0.6F;
   public static final int CAPTURE_TICKS = 200;
   public static final int CAPTURE_TICKS_KOTH = 100;
   public static final int JOHNWICK_LIVES = 10;
   public static final int MAX_HEALTH = 3;
   public static final int SPAWN_PROTECTION = 80;
   public static final int KOTH_CONTROL_TICKS = 3600;
   public static final int KOTH_CONTROL_SEGMENTS = 6;
   public static final int ROUND_DURATION_S = 300;
   public static final int M_RED = 14;
   public static final int M_BLUE = 11;

   public FiskTag() {
   }
}
