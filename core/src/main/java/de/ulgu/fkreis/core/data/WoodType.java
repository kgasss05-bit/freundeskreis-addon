package de.ulgu.fkreis.core.data;

import de.ulgu.fkreis.core.L;

/** Die 12 Holzarten fuers Regal (Farben nach den Minecraft-Bretter-Texturen). */
public enum WoodType {
  OAK(0xFFB8945F, 0xFF3E2E1C),
  SPRUCE(0xFF6E5232, 0xFF2E2112),
  BIRCH(0xFFD7C98C, 0xFF4A4130),
  JUNGLE(0xFFA97452, 0xFF3E2A1D),
  ACACIA(0xFFAD5D32, 0xFF3F2414),
  DARK_OAK(0xFF4A3119, 0xFF22160A),
  MANGROVE(0xFF75352F, 0xFF2E1715),
  CHERRY(0xFFE2B4AE, 0xFF4A3537),
  PALE_OAK(0xFFE8E2DE, 0xFF4D4744),
  BAMBOO(0xFFD4BE5A, 0xFF4A4220),
  CRIMSON(0xFF6B2F49, 0xFF2A121D),
  WARPED(0xFF2B6A63, 0xFF10292A);

  public final int plank;
  public final int back;

  WoodType(int plank, int back) {
    this.plank = plank;
    this.back = back;
  }

  public String display() {
    return L.raw("fkreis.ui.wood." + this.name().toLowerCase());
  }

  public static WoodType parse(String name) {
    try {
      return WoodType.valueOf(name);
    } catch (Exception e) {
      return SPRUCE;
    }
  }
}
