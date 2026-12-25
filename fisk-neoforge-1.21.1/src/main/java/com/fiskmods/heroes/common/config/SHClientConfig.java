package com.fiskmods.heroes.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Port fiel de SHClientConfig (1.7.10) para NeoForge 1.21.1.
 * TODAS as opcoes, comentarios, defaults e enums originais preservados integralmente
 * (KeySetup CVBFG/CVBNM/NMJKH/XCVBN com os codigos de tecla originais, PerspectivePredicate,
 * ScreenCorner, ScreenSide). Aplicacao de keybinds na fase 4 (cliente).
 */
public class SHClientConfig {
   public static int heroRendererTimeout;
   public static boolean useMiles;
   public static boolean showKeys;
   public static boolean gameboiiAnimations;
   public static boolean serverButton = true;
   public static SHClientConfig.KeySetup keySetup = SHClientConfig.KeySetup.CVBFG;
   public static SHClientConfig.ScreenCorner hudAlign = SHClientConfig.ScreenCorner.TOP_RIGHT;
   public static SHClientConfig.ScreenSide quiverHotbarAlign = SHClientConfig.ScreenSide.RIGHT;
   public static SHClientConfig.PerspectivePredicate oldLightning = SHClientConfig.PerspectivePredicate.NEVER;
   public static SHClientConfig.PerspectivePredicate screenTilt = SHClientConfig.PerspectivePredicate.ALWAYS;

   public static ModConfigSpec.BooleanValue databaseBranchPruning;
   public static ModConfigSpec.IntValue serverPrompt;
   public static ModConfigSpec.IntValue marketplacePrompt;
   public static ModConfigSpec.IntValue heroRendererTimeoutValue;
   public static ModConfigSpec.BooleanValue useMilesValue;
   public static ModConfigSpec.BooleanValue showKeysValue;
   public static ModConfigSpec.BooleanValue gameboiiAnimationsValue;
   public static ModConfigSpec.ConfigValue<String> hudAlignValue;
   public static ModConfigSpec.ConfigValue<String> quiverHotbarAlignValue;
   public static ModConfigSpec.ConfigValue<String> oldLightningValue;
   public static ModConfigSpec.ConfigValue<String> screenTiltValue;
   public static ModConfigSpec.ConfigValue<String> keySetupValue;

   public SHClientConfig() {
   }

   public static void load(ModConfigSpec.Builder builder) {
      builder.push("Client");
      databaseBranchPruning = builder
         .comment("Whether or not branches of duplicate nodes should be hidden and displayed as a single \"branch node\" in the Suit Database.")
         .define("Prune Suit Database Branches", true);
      heroRendererTimeoutValue = builder
         .comment("Returns in milliseconds how long loading a HeroRenderer model is allowed to take before throwing an error.")
         .defineInRange("HeroRenderer Timeout", 10000, 0, 60000);
      useMilesValue = builder
         .comment("If enabled, speed will be displayed using miles per hour rather than kilometers per hour.")
         .define("Use Miles", false);
      showKeysValue = builder
         .comment("If enabled, the keys used for the worn suit will be displayed in the top-left of the screen.")
         .define("Show Keys", true);
      gameboiiAnimationsValue = builder
         .comment("If enabled, the buttons on the Gameboii console will animate when you press the corresponding keys.")
         .define("Gameboii Animations", true);
      hudAlignValue = builder
         .comment("The corner of the screen with which the heads up display will be aligned.")
         .define("HUD Align", SHClientConfig.ScreenCorner.TOP_RIGHT.name());
      quiverHotbarAlignValue = builder
         .comment("The side of the screen with which the quiver hotbar will be aligned.")
         .define("Quiver Hotbar Align", SHClientConfig.ScreenSide.RIGHT.name());
      oldLightningValue = builder
         .comment("The circumstances under which the old rendering for speedster lightning will be used instead.")
         .define("Old Lightning Rendering", SHClientConfig.PerspectivePredicate.NEVER.name());
      screenTiltValue = builder
         .comment("Should the screen tilt when boosting and turning with Controlled Flight?")
         .define("Controlled Flight Screen Tilting", SHClientConfig.PerspectivePredicate.ALWAYS.name());
      keySetupValue = builder
         .comment("The default keybind scheme to be used for suits.")
         .define("Key Setup", SHClientConfig.KeySetup.CVBFG.name());
      builder.pop();
      builder.push("Internal");
      serverPrompt = builder.defineInRange("Official Server Prompt", 0, 0, 2);
      marketplacePrompt = builder.defineInRange("HeroPack Marketplace Prompt", 0, 0, 2);
      builder.pop();
   }

   public static void bake() {
      heroRendererTimeout = heroRendererTimeoutValue.get();
      useMiles = useMilesValue.get();
      showKeys = showKeysValue.get();
      gameboiiAnimations = gameboiiAnimationsValue.get();
      hudAlign = SHClientConfig.ScreenCorner.get(hudAlignValue.get());
      quiverHotbarAlign = SHClientConfig.ScreenSide.get(quiverHotbarAlignValue.get());
      oldLightning = SHClientConfig.PerspectivePredicate.get(oldLightningValue.get());
      screenTilt = SHClientConfig.PerspectivePredicate.get(screenTiltValue.get());
      keySetup = SHClientConfig.KeySetup.get(keySetupValue.get());
   }

   // fiel: enum KeySetup com os codigos de tecla originais (46,47,48,33,34 etc.)
   public enum KeySetup {
      CVBFG(46, 47, 48, 33, 34),
      CVBNM(46, 47, 48, 49, 50),
      NMJKH(49, 50, 36, 37, 35),
      XCVBN(45, 46, 47, 48, 49);

      private static final String[] KEYS = new String[values().length];
      public final int[] keys;

      KeySetup(int... keys) {
         this.keys = keys;
      }

      public static SHClientConfig.KeySetup get(String key) {
         try {
            return valueOf(key);
         } catch (IllegalArgumentException e) {
            return CVBFG;
         }
      }

      static {
         for (SHClientConfig.KeySetup e : values()) {
            KEYS[e.ordinal()] = e.name();
         }
      }
   }

   public enum PerspectivePredicate {
      NEVER,
      THIRD_PERSON_ONLY,
      FIRST_PERSON_ONLY,
      ALWAYS;

      private static final String[] KEYS = new String[values().length];

      PerspectivePredicate() {
      }

      public boolean test() {
         switch (this) {
            case FIRST_PERSON_ONLY:
               return net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson();
            case THIRD_PERSON_ONLY:
               return !FIRST_PERSON_ONLY.test();
            case ALWAYS:
               return true;
            default:
               return false;
         }
      }

      public static SHClientConfig.PerspectivePredicate get(String key) {
         try {
            return valueOf(key);
         } catch (IllegalArgumentException e) {
            return NEVER;
         }
      }

      static {
         for (SHClientConfig.PerspectivePredicate e : values()) {
            KEYS[e.ordinal()] = e.name();
         }
      }
   }

   public enum ScreenCorner {
      TOP_RIGHT(true, false),
      TOP_LEFT(true, true),
      BOTTOM_RIGHT(false, false),
      BOTTOM_LEFT(false, true);

      private static final String[] KEYS = new String[values().length];
      public final boolean top;
      public final boolean left;

      ScreenCorner(boolean top, boolean left) {
         this.top = top;
         this.left = left;
      }

      public static SHClientConfig.ScreenCorner get(String key) {
         try {
            return valueOf(key);
         } catch (IllegalArgumentException e) {
            return TOP_RIGHT;
         }
      }

      static {
         for (SHClientConfig.ScreenCorner e : values()) {
            KEYS[e.ordinal()] = e.name();
         }
      }
   }

   public enum ScreenSide {
      RIGHT,
      LEFT;

      private static final String[] KEYS = new String[]{"RIGHT", "LEFT"};

      ScreenSide() {
      }

      public boolean left() {
         return this == LEFT;
      }

      public static SHClientConfig.ScreenSide get(String key) {
         return "LEFT".equals(key) ? LEFT : RIGHT;
      }
   }
}
