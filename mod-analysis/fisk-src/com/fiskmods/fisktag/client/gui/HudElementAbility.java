package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElement;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementKeybind;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.gui.nodes.Node;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.hud.HudElementKeybinds;
import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.pack.json.BoolData;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.equipment.EquipmentType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementAbility extends HudElement {
   public static final String FUNC_ABILITIES = "fisktag:getAbilities";
   private Hero hero;
   private Hero prevHero;
   private final List<HudElementAbility.Ability> allAbilities = new ArrayList<>();
   private final List<HudElementAbility.Ability> abilities = new ArrayList<>();

   public HudElementAbility(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR || this.hero == null || !FTMapData.get(this.mc.field_71441_e).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.field_71439_g)) {
         return true;
      }

      ScoreTeam.TeamOptional team = ScoreTeam.optional(this.mc.field_71439_g);
      int w = 28;
      int x = width - 42;
      int y = height - 70;
      int c1 = team.map(FTTeam::getUIColor, -1);
      int c2 = SHRenderHelper.getHalfShadowColor(c1);
      int c3 = team.map(FTTeam::getGameColor, -1);
      int gapX = 14;
      int gapY = 2;
      this.setupAlpha();
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);

      for (HudElementAbility.Ability ability : this.abilities) {
         this.renderAbility(ability, c1, c2, c3, x, y);
         x += gapX;
         y -= 28 + gapY;
         gapX *= -1;
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      this.finishAlpha();
      return true;
   }

   private void renderAbility(HudElementAbility.Ability ability, int c1, int c2, int c3, int x, int y) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float hl = SHRenderHelper.interpolate(ability.highlight, ability.prevHighlight);
      int a1 = 220;
      int a2 = 80;
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, this.field_73735_i);
      GL11.glDisable(3553);
      Node.drawHexagon(1.6F, -2.0F, 0, 0, 0, 127);
      boolean isToggle = ability.isToggle();
      float f = 1.0F;
      int textColor;
      int color;
      if (!ability.isEnabled()) {
         color = c2;
         textColor = -1601138544;
         a1 /= 2;
         a2 /= 2;
      } else if (isToggle) {
         float f1 = 1.0F - hl;
         f1 = 1.0F - f1 * f1;
         f = 1.0F - 0.15F * f1;
         color = c1;
         textColor = -1;
         if (f1 > 0.0F) {
            GL11.glBlendFunc(770, 32772);
            Node.drawHexagon(1.4F * f1, -2.0F, c3, c3, 0, 255);
            Node.drawHexagon(1.3F * f1, -2.0F, c3, c3, 0, 255);
            GL11.glBlendFunc(770, 771);
         }
      } else {
         color = c1;
         textColor = -1;
      }

      if (ability.cooldownData != null) {
         float cooldown = ability.cooldownData.apply(this.mc.field_71439_g, this.hero);
         if (cooldown > 0.0F) {
            float w = 28.800001F * f;
            float h = 33.255375F * f;
            float scissorOffset = h * cooldown;
            float[] r = new float[]{15.242047F, 17.320507F};
            SHRenderHelper.startGlScissor(x - w / 2.0F, y - h / 2.0F + scissorOffset, w, h - scissorOffset);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBegin(7);

            for (float angle = 360.0F; angle > 0.0F; angle -= 60.0F) {
               float rad0 = (float)Math.toRadians(90.0F + angle - 60.0F);
               float rad1 = (float)Math.toRadians(90.0F + angle);
               GL11.glVertex2f(MathHelper.func_76134_b(rad1) * r[0], MathHelper.func_76126_a(rad1) * r[0]);
               GL11.glVertex2f(MathHelper.func_76134_b(rad1) * r[1], MathHelper.func_76126_a(rad1) * r[1]);
               GL11.glVertex2f(MathHelper.func_76134_b(rad0) * r[1], MathHelper.func_76126_a(rad0) * r[1]);
               GL11.glVertex2f(MathHelper.func_76134_b(rad0) * r[0], MathHelper.func_76126_a(rad0) * r[0]);
            }

            GL11.glEnd();
            SHRenderHelper.endGlScissor();
         }
      }

      Node.drawHexagon(1.1F * f, 0.0F, color, color, a1, a1);
      Node.drawHexagon(0.95F * f, 0.0F, 0, 0, a2, a2);
      if (hl > 0.0F && !isToggle) {
         f = MathHelper.func_76126_a((float) Math.PI * hl);
         float strength = 1.005F + 0.075F * f;
         GL11.glDepthMask(false);
         GL11.glBlendFunc(770, 32772);

         for (int j = 0; j < 8; j++) {
            float f1 = f + 0.2F;
            Node.drawHexagon(f1, -1.0F, c3, c3, 18, 18);
            f *= strength;
         }

         GL11.glBlendFunc(770, 771);
         GL11.glDepthMask(true);
      }

      GL11.glEnable(3553);
      GL11.glPopMatrix();
      TutorialElementKeybind.KeyType type = TutorialElementKeybind.KeyType.fromCode(ability.input.getKey().func_151463_i());
      String s = I18n.func_135052_a(ability.input.getName(this.hero), new Object[0]);
      this.func_73731_b(this.mc.field_71466_p, s, x - 20 - this.mc.field_71466_p.func_78256_a(s), y - this.mc.field_71466_p.field_78288_b / 2, textColor);
      if (type != TutorialElementKeybind.KeyType.KEY) {
         if (ability.input instanceof HudElementAbility.SuitAbilityInput) {
            type = type.flip();
         }

         this.mc.func_110434_K().func_110577_a(TutorialElement.ICONS);
         this.func_73729_b(x - 7, y - 7, 15 * type.ordinal(), 0, 15, 15);
      } else {
         s = HudElementKeybinds.getButtonName(ability.input.getKey().func_151463_i());
         int sw = this.mc.field_71466_p.func_78256_a(s);
         if (sw > 20) {
            float scale = 20.0F / sw;
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, this.field_73735_i);
            GL11.glScalef(scale, scale, scale);
            this.func_73731_b(this.mc.field_71466_p, s, -sw / 2, -this.mc.field_71466_p.field_78288_b / 2, textColor);
            GL11.glPopMatrix();
         } else {
            this.func_73731_b(this.mc.field_71466_p, s, x - sw / 2, y - this.mc.field_71466_p.field_78288_b / 2, textColor);
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         this.prevHero = this.hero;
         this.hero = HeroTracker.get(this.mc.field_71439_g);
         if (this.hero == this.prevHero) {
            if (this.hero != null) {
               this.abilities.forEach(t -> t.update(this.mc.field_71439_g, this.hero));
            }
         } else {
            this.allAbilities.clear();
            if (this.hero != null) {
               this.hero.getFuncElement(this.mc.field_71439_g, "fisktag:getAbilities").ifPresent(e -> {
                  if (e.isJsonObject()) {
                     JsonObject obj = e.getAsJsonObject();
                     JsonElement element = obj.get("abilities");
                     if (element != null && element.isJsonArray()) {
                        element.getAsJsonArray().forEach(t -> {
                           HudElementAbility.Ability abilityx;
                           if (t.isJsonObject() && (abilityx = HudElementAbility.Ability.parse(t.getAsJsonObject(), this.hero, this.mc)) != null) {
                              this.allAbilities.add(abilityx);
                           }
                        });
                     }
                  }
               });
               this.allAbilities.sort(null);
            }
         }

         if (this.hero != null) {
            this.abilities.clear();

            for (HudElementAbility.Ability ability : this.allAbilities) {
               if (ability.input.isVisible(this.mc.field_71439_g, this.hero)) {
                  this.abilities.add(ability);
               }
            }
         }
      }
   }

   private static class Ability implements Comparable<HudElementAbility.Ability> {
      private final HudElementAbility.AbilityInput input;
      private final BoolData toggleData;
      private final BoolData enabledData;
      private final BiFunction<EntityLivingBase, Hero, Float> cooldownData;
      private float highlight = 1.0F;
      private float prevHighlight = 1.0F;
      private boolean enabled;

      public Ability(HudElementAbility.AbilityInput input, BoolData toggleData, BoolData enabledData, BiFunction<EntityLivingBase, Hero, Float> cooldownData) {
         this.input = input;
         this.toggleData = toggleData;
         this.enabledData = enabledData;
         this.cooldownData = cooldownData;
      }

      public void update(EntityPlayer player, Hero hero) {
         this.prevHighlight = this.highlight;
         if (this.enabledData != null && !this.enabledData.get(player, true)) {
            this.enabled = false;
         } else if (this.cooldownData != null) {
            this.enabled = this.cooldownData.apply(player, hero) == 0.0F;
         } else {
            this.enabled = true;
         }

         if (this.isToggle()) {
            this.highlight = this.highlight + ((this.enabled && this.toggleData.get(player, false) ? 1 : 0) - this.highlight) / 3.0F;
         } else {
            this.highlight = this.highlight + ((this.enabled ? 1 : 0) - this.highlight) / 4.0F;
         }
      }

      public boolean isToggle() {
         return this.toggleData != null;
      }

      public boolean isEnabled() {
         return this.enabled;
      }

      private int getKeyValue() {
         return this.input.getKey() instanceof SHKeyBinding ? ((SHKeyBinding)this.input.getKey()).keyIndex : 0;
      }

      public int compareTo(HudElementAbility.Ability o) {
         int i = this.getKeyValue() - o.getKeyValue();
         return i != 0 ? i : this.input.getKey().func_151464_g().compareTo(o.input.getKey().func_151464_g());
      }

      public static HudElementAbility.Ability parse(JsonObject obj, Hero hero, Minecraft mc) {
         JsonElement inputTag = obj.get("input");
         HudElementAbility.AbilityInput input;
         if (inputTag != null && (input = HudElementAbility.AbilityInput.parse(inputTag, hero, mc)) != null) {
            JsonElement toggleData = obj.get("toggleData");
            JsonElement enabledData = obj.get("enabledData");
            JsonElement cooldownData = obj.get("cooldownData");
            BoolData toggle = null;
            BoolData enabled = null;
            BiFunction<EntityLivingBase, Hero, Float> cooldown = null;
            if (toggleData != null && toggleData.isJsonPrimitive()) {
               toggle = BoolData.read(toggleData.getAsString());
            }

            if (enabledData != null && enabledData.isJsonPrimitive()) {
               enabled = BoolData.read(enabledData.getAsString());
            }

            if (cooldownData != null) {
               if (cooldownData.isJsonPrimitive()) {
                  JsonPrimitive n = cooldownData.getAsJsonPrimitive();
                  FloatData data;
                  if (n.isNumber()) {
                     data = FloatData.create(n.getAsFloat());
                  } else {
                     data = FloatData.read(n.getAsString());
                  }

                  cooldown = (ex, h) -> data.get(ex, 0.0F);
               } else if (cooldownData.isJsonObject()) {
                  obj = cooldownData.getAsJsonObject();
                  Iterator var16 = obj.entrySet().iterator();
                  if (var16.hasNext()) {
                     Entry<String, JsonElement> e = (Entry<String, JsonElement>)var16.next();
                     if (e.getKey().equals("equipment") && e.getValue().isJsonPrimitive()) {
                        EquipmentType type = EquipmentType.getEquipmentFromName(e.getValue().getAsString());
                        if (type != null) {
                           cooldown = (entity, h) -> createEquipmentCooldown(entity, h, type);
                        }
                     } else if (e.getKey().equals("cooldown") && e.getValue().isJsonPrimitive()) {
                        String s = e.getValue().getAsString();
                        if (s.equals("FISKTAG_SHIELD")) {
                           cooldown = (entity, h) -> FTPlayerData.getShieldCooldownProgress(entity);
                        } else {
                           CooldownContainer.Cooldown type = CooldownContainer.Cooldown.find(s);
                           if (type != null) {
                              cooldown = (entity, h) -> type.getProgress(entity);
                           }
                        }
                     }
                  }
               }
            }

            return new HudElementAbility.Ability(input, toggle, enabled, cooldown);
         } else {
            return null;
         }
      }

      private static float createEquipmentCooldown(EntityLivingBase entity, Hero hero, EquipmentType type) {
         EquipmentSet set = EquipmentSet.get(entity, hero);
         if (set == null) {
            return 0.0F;
         }

         for (Equipment equipment : set) {
            if (equipment.equipmentType == type) {
               return equipment.getRenderCooldown();
            }
         }

         return 0.0F;
      }
   }

   private interface AbilityInput {
      KeyBinding getKey();

      String getName(Hero var1);

      boolean isVisible(EntityPlayer var1, Hero var2);

      static HudElementAbility.AbilityInput parse(JsonElement e, Hero hero, Minecraft mc) {
         if (!e.isJsonObject()) {
            KeyBinding key;
            return (key = hero.getKey(e.getAsString())) == null ? null : new HudElementAbility.SuitAbilityInput(e.getAsString(), key);
         }

         JsonObject obj = e.getAsJsonObject();
         JsonElement keyTag = obj.get("key");
         if (keyTag != null && keyTag.isJsonPrimitive()) {
            String s = keyTag.getAsString();

            for (KeyBinding k : mc.field_71474_y.field_74324_K) {
               if (k.func_151464_g().equals(s)) {
                  KeyBinding key = k;
                  JsonElement nameTag = obj.get("name");
                  String name;
                  if (nameTag != null && nameTag.isJsonPrimitive()) {
                     name = nameTag.getAsString();
                  } else {
                     name = "Unknown";
                  }

                  JsonElement isVisible = obj.get("isVisible");
                  BoolData visible = null;
                  if (isVisible != null && isVisible.isJsonPrimitive()) {
                     visible = BoolData.read(isVisible.getAsString());
                  }

                  return new HudElementAbility.KeyAbilityInput(name, key, visible);
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }

   private static class KeyAbilityInput implements HudElementAbility.AbilityInput {
      private final String name;
      private final KeyBinding key;
      private final BoolData predicate;

      public KeyAbilityInput(String name, KeyBinding key, BoolData predicate) {
         this.name = name;
         this.key = key;
         this.predicate = predicate;
      }

      @Override
      public KeyBinding getKey() {
         return this.key;
      }

      @Override
      public String getName(Hero hero) {
         return this.name;
      }

      @Override
      public boolean isVisible(EntityPlayer player, Hero hero) {
         return this.predicate == null || this.predicate.get(player, true);
      }
   }

   private static class SuitAbilityInput implements HudElementAbility.AbilityInput {
      private final String keyId;
      private final KeyBinding key;

      public SuitAbilityInput(String keyId, KeyBinding key) {
         this.keyId = keyId;
         this.key = key;
      }

      @Override
      public KeyBinding getKey() {
         return this.key;
      }

      @Override
      public String getName(Hero hero) {
         return hero.getKeyName(this.keyId);
      }

      @Override
      public boolean isVisible(EntityPlayer player, Hero hero) {
         return hero.isKeyBindEnabled(player, this.keyId);
      }
   }
}
