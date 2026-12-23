package com.fiskmods.heroes.common.config;

import com.fiskmods.heroes.client.keybinds.KeyBindingHero;
import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.fiskmods.heroes.common.config.Configuration;
import com.fiskmods.heroes.common.config.Property;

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
   public static Property databaseBranchPruning;
   public static Property serverPrompt;
   public static Property marketplacePrompt;

   public SHClientConfig() {
   }

   public static void load(Configuration config, Side side) {
      databaseBranchPruning = config.get(
         "Client",
         "Prune Suit Database Branches",
         true,
         "Whether or not branches of duplicate nodes should be hidden and displayed as a single \"branch node\" in the Suit Database."
      );
      serverPrompt = config.get("Internal", "Official Server Prompt", 0);
      marketplacePrompt = config.get("Internal", "HeroPack Marketplace Prompt", 0);
      heroRendererTimeout = config.getInt(
         "HeroRenderer Timeout",
         "Client",
         10000,
         0,
         60000,
         "Returns in milliseconds how long loading a HeroRenderer model is allowed to take before throwing an error."
      );
      useMiles = config.getBoolean("Use Miles", "Client", false, "If enabled, speed will be displayed using miles per hour rather than kilometers per hour.");
      showKeys = config.getBoolean("Show Keys", "Client", true, "If enabled, the keys used for the worn suit will be displayed in the top-left of the screen.");
      gameboiiAnimations = config.getBoolean(
         "Gameboii Animations", "Client", true, "If enabled, the buttons on the Gameboii console will animate when you press the corresponding keys."
      );
      hudAlign = SHClientConfig.ScreenCorner.get(
         config.getString(
            "HUD Align",
            "Client",
            SHClientConfig.ScreenCorner.TOP_RIGHT.name(),
            "The corner of the screen with which the heads up display will be aligned.",
            SHClientConfig.ScreenCorner.KEYS
         )
      );
      quiverHotbarAlign = SHClientConfig.ScreenSide.get(
         config.getString(
            "Quiver Hotbar Align",
            "Client",
            SHClientConfig.ScreenSide.RIGHT.name(),
            "The side of the screen with which the quiver hotbar will be aligned.",
            SHClientConfig.ScreenSide.KEYS
         )
      );
      oldLightning = SHClientConfig.PerspectivePredicate.get(
         config.getString(
            "Old Lightning Rendering",
            "Client",
            SHClientConfig.PerspectivePredicate.NEVER.name(),
            "The circumstances under which the old rendering for speedster lightning will be used instead.",
            SHClientConfig.PerspectivePredicate.KEYS
         )
      );
      screenTilt = SHClientConfig.PerspectivePredicate.get(
         config.getString(
            "Controlled Flight Screen Tilting",
            "Client",
            SHClientConfig.PerspectivePredicate.ALWAYS.name(),
            "Should the screen tilt when boosting and turning with Controlled Flight?",
            SHClientConfig.PerspectivePredicate.KEYS
         )
      );
      SHClientConfig.KeySetup setup = SHClientConfig.KeySetup.get(
         config.getString(
            "Key Setup", "Client", SHClientConfig.KeySetup.CVBFG.name(), "The default keybind scheme to be used for suits.", SHClientConfig.KeySetup.KEYS
         )
      );

      for (SHKeyBinding key : SHKeyBinds.KEY_MAPPINGS) {
         if (key instanceof KeyBindingHero) {
            ((KeyBindingHero)key).load(setup);
         }
      }

      keySetup = setup;
      KeyBinding.resetKeyBindingArrayAndHash();
   }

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
               return Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;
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
