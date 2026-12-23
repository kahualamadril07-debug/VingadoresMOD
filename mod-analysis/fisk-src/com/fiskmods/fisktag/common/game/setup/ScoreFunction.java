package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.heroes.util.function.TriFunction;
import java.util.Comparator;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public interface ScoreFunction {
   int get(EntityPlayer var1, ServerFiskTagMatch var2);

   int get(ScoreTeam var1, World var2, ServerFiskTagMatch var3);

   Comparator<FTScoreboard.Entry> comparator();

   static ScoreFunction create(final ToIntBiFunction<EntityPlayer, ServerFiskTagMatch> func, final Comparator<FTScoreboard.Entry> comparator) {
      return new ScoreFunction() {
         @Override
         public int get(EntityPlayer player, ServerFiskTagMatch match) {
            return func.applyAsInt(player, match);
         }

         @Override
         public int get(ScoreTeam team, World world, ServerFiskTagMatch match) {
            return team.sum(world, t -> func.applyAsInt(t, match));
         }

         @Override
         public Comparator<FTScoreboard.Entry> comparator() {
            return comparator;
         }
      };
   }

   static ScoreFunction create(ToIntFunction<EntityPlayer> func, Comparator<FTScoreboard.Entry> comparator) {
      return create((t, u) -> func.applyAsInt(t), comparator);
   }

   static ScoreFunction teamOnly(final TriFunction<ScoreTeam, World, ServerFiskTagMatch, Integer> func) {
      return new ScoreFunction() {
         @Override
         public int get(EntityPlayer player, ServerFiskTagMatch match) {
            return 0;
         }

         @Override
         public int get(ScoreTeam team, World world, ServerFiskTagMatch match) {
            return func.apply(team, world, match);
         }

         @Override
         public Comparator<FTScoreboard.Entry> comparator() {
            return (o1, o2) -> 0;
         }
      };
   }
}
