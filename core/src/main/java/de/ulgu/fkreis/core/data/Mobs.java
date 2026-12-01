package de.ulgu.fkreis.core.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Alle Mobs mit Spawn-Ei (Stand Minecraft 1.21.11 / 26.x), alphabetisch nach Minecraft-ID wie im Original. */
public final class Mobs {

  public static final Mob NONE = new Mob("none");

  private static final List<Mob> ALL = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(
      NONE,
      new Mob("allay"),
      new Mob("armadillo"),
      new Mob("axolotl"),
      new Mob("bat"),
      new Mob("bee"),
      new Mob("blaze"),
      new Mob("bogged"),
      new Mob("breeze"),
      new Mob("camel"),
      new Mob("camel_husk"),
      new Mob("cat"),
      new Mob("cave_spider"),
      new Mob("chicken"),
      new Mob("cod"),
      new Mob("copper_golem"),
      new Mob("cow"),
      new Mob("creaking"),
      new Mob("creeper"),
      new Mob("dolphin"),
      new Mob("donkey"),
      new Mob("drowned"),
      new Mob("elder_guardian"),
      new Mob("ender_dragon"),
      new Mob("enderman"),
      new Mob("endermite"),
      new Mob("evoker"),
      new Mob("fox"),
      new Mob("frog"),
      new Mob("ghast"),
      new Mob("glow_squid"),
      new Mob("goat"),
      new Mob("guardian"),
      new Mob("happy_ghast"),
      new Mob("hoglin"),
      new Mob("horse"),
      new Mob("husk"),
      new Mob("iron_golem"),
      new Mob("llama"),
      new Mob("magma_cube"),
      new Mob("mooshroom"),
      new Mob("mule"),
      new Mob("nautilus"),
      new Mob("ocelot"),
      new Mob("panda"),
      new Mob("parched"),
      new Mob("parrot"),
      new Mob("phantom"),
      new Mob("pig"),
      new Mob("piglin"),
      new Mob("piglin_brute"),
      new Mob("pillager"),
      new Mob("polar_bear"),
      new Mob("pufferfish"),
      new Mob("rabbit"),
      new Mob("ravager"),
      new Mob("salmon"),
      new Mob("sheep"),
      new Mob("shulker"),
      new Mob("silverfish"),
      new Mob("skeleton"),
      new Mob("skeleton_horse"),
      new Mob("slime"),
      new Mob("sniffer"),
      new Mob("snow_golem"),
      new Mob("spider"),
      new Mob("squid"),
      new Mob("stray"),
      new Mob("strider"),
      new Mob("tadpole"),
      new Mob("trader_llama"),
      new Mob("tropical_fish"),
      new Mob("turtle"),
      new Mob("vex"),
      new Mob("villager"),
      new Mob("vindicator"),
      new Mob("wandering_trader"),
      new Mob("warden"),
      new Mob("witch"),
      new Mob("wither"),
      new Mob("wither_skeleton"),
      new Mob("wolf"),
      new Mob("zoglin"),
      new Mob("zombie"),
      new Mob("zombie_horse"),
      new Mob("zombie_nautilus"),
      new Mob("zombie_villager"),
      new Mob("zombified_piglin")
  )));

  private Mobs() {
  }

  public static List<Mob> all() {
    return ALL;
  }

  public static Mob byId(String id) {
    for (Mob mob : ALL) {
      if (mob.id().equals(id)) {
        return mob;
      }
    }
    return NONE;
  }
}
