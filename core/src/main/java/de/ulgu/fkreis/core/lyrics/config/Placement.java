package de.ulgu.fkreis.core.lyrics.config;

/** Wo der 3D-Text in der Welt erscheint. */
public enum Placement {
  /** Die aktuelle Zeile schwebt vor dir und gleitet sanft mit. */
  VOR_DIR,
  /** Die Zeile liegt flach auf dem Boden vor dir. */
  FLACH_AM_BODEN,
  /** Die Woerter der Zeile erscheinen nacheinander, sobald sie gesungen werden. */
  WORT_FUER_WORT,
  /** Jedes gesungene Wort taucht an einer anderen Stelle um dich herum auf. */
  VERTEILT,
  /** Die Zeile schwebt ueber deinem Kopf, wie eine Sprechblase. */
  UEBER_DEM_KOPF,
  /** Die Woerter der Zeile kreisen langsam um dich herum. */
  IM_KREIS
}
