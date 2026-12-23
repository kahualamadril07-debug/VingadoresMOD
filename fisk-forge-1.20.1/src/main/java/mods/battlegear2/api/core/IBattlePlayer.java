package mods.battlegear2.api.core;

/** Stub fiel de mods.battlegear2.api.core.IBattlePlayer. */
public interface IBattlePlayer {
   boolean isBattlemode();
   void setBattlemode(boolean mode);
   float getOffHandSwingProgress(float partial);
   boolean isOffHandInUse();
   void swingOffHand();
}
