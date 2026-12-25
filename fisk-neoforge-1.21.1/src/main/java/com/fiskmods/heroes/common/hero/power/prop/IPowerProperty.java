package com.fiskmods.heroes.common.hero.power.prop;

/** Port fiel (1:1) do original 1.7.10 — Java puro, sem adaptacoes de plataforma. */

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import java.util.function.Function;

public interface IPowerProperty<T extends IPowerProperty<T>> {
   T init(ModifierEntry var1, PathJoiner var2, Function<PathJoiner, Rule<Float>> var3);
}
