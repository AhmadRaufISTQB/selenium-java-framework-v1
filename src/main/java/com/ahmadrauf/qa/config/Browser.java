package com.ahmadrauf.qa.config;

import java.util.Locale;

public enum Browser {
  CHROME,
  FIREFOX,
  EDGE;

  public static Browser from(String value) {
    try {
      return valueOf(value.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Unsupported browser '" + value + "'. Use chrome, firefox or edge.", e);
    }
  }
}
