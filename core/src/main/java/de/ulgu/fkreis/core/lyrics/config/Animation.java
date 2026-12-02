package de.ulgu.fkreis.core.lyrics.config;

/** Wie eine neue Zeile erscheint (gilt fuer HUD, 3D und Cinematic). */
public enum Animation {
  EINBLENDEN,
  VON_UNTEN,
  VON_OBEN,
  AUFPOPPEN,
  ZOOM,
  SCHREIBMASCHINE,
  WELLE,
  REGEN,
  ZUFALL,
  HUEPFEN,
  KEINE;

  /** Wie weit eine Zeile eingeblendet ist (0..1), ms = Zeit seit Zeilenbeginn. */
  public float alpha(long ms) {
    return switch (this) {
      case KEINE, SCHREIBMASCHINE, WELLE, REGEN, ZUFALL, HUEPFEN -> 1F;
      default -> clamp(ms / 260F);
    };
  }

  /** Versatz der ganzen Zeile (in Zeilenhoehen, positiv = nach unten). */
  public float offsetY(long ms) {
    float t = easeOut(clamp(ms / 320F));
    return switch (this) {
      case VON_UNTEN -> (1F - t) * 0.9F;
      case VON_OBEN -> (1F - t) * -0.9F;
      default -> 0F;
    };
  }

  /** Groesse der Zeile (1 = normal). */
  public float scale(long ms) {
    float t = clamp(ms / 300F);
    return switch (this) {
      case AUFPOPPEN -> 0.55F + 0.45F * backOut(t);  // kurz ueber das Ziel hinaus und zurueck
      case ZOOM -> 1.7F - 0.7F * easeOut(t);          // kommt gross auf dich zu und wird normal
      default -> 1F;
    };
  }

  /** Wie viele Zeichen sichtbar sind (Schreibmaschine). */
  public int visibleChars(long ms, int length) {
    if (this != SCHREIBMASCHINE) {
      return length;
    }
    return Math.min(length, (int) (ms / 28L) + 1);
  }

  /** Versatz eines einzelnen Buchstabens (in Zeilenhoehen). */
  public float charOffsetY(long ms, int index) {
    return switch (this) {
      case WELLE -> (1F - easeOut(clamp((ms - index * 22L) / 260F))) * -0.8F;
      case REGEN -> (1F - bounce(clamp((ms - index * 30L) / 420F))) * -2.2F;   // Buchstaben fallen rein
      case HUEPFEN -> -Math.abs((float) Math.sin(ms / 160.0 + index * 0.55)) * 0.12F
          * (1F - clamp(ms / 2500F)) - (1F - easeOut(clamp(ms / 200F))) * 0.4F;
      default -> 0F;
    };
  }

  /** Sichtbarkeit eines einzelnen Buchstabens. */
  public float charAlpha(long ms, int index) {
    return switch (this) {
      case WELLE -> clamp((ms - index * 22L) / 200F);
      case REGEN -> clamp((ms - index * 30L) / 120F);
      case ZUFALL -> clamp((ms - scramble(index) * 380F) / 160F); // Buchstaben tauchen kreuz und quer auf
      default -> 1F;
    };
  }

  private static float scramble(int i) {
    int h = i * 0x9E3779B1;
    h ^= h >>> 15;
    return (h & 1023) / 1023F;
  }

  private static float clamp(float v) {
    return Math.max(0F, Math.min(1F, v));
  }

  private static float easeOut(float t) {
    return 1F - (1F - t) * (1F - t) * (1F - t);
  }

  private static float backOut(float t) {
    float c = 1.7F;
    float x = t - 1F;
    return 1F + (c + 1F) * x * x * x + c * x * x;
  }

  private static float bounce(float t) {
    if (t < 1 / 2.75F) {
      return 7.5625F * t * t;
    } else if (t < 2 / 2.75F) {
      t -= 1.5F / 2.75F;
      return 7.5625F * t * t + 0.75F;
    } else if (t < 2.5 / 2.75) {
      t -= 2.25F / 2.75F;
      return 7.5625F * t * t + 0.9375F;
    }
    t -= 2.625F / 2.75F;
    return 7.5625F * t * t + 0.984375F;
  }
}
