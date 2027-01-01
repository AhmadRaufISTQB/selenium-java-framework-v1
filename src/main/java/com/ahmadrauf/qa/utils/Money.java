package com.ahmadrauf.qa.utils;

import com.ahmadrauf.qa.data.Catalog;
import java.util.Locale;

public final class Money {

  private Money() {}

  /** 4999 to "$49.99", matching how the store displays prices. */
  public static String format(int cents) {
    return String.format(Locale.US, "$%d.%02d", cents / 100, cents % 100);
  }

  /** "$49.99" to 4999. */
  public static int parse(String text) {
    return Math.round(Float.parseFloat(text.replaceAll("[^0-9.]", "")) * 100);
  }

  /** Independent calculation of order totals, so tests never trust the system's own maths. */
  public record Totals(int subtotal, int shipping, int tax, int total) {}

  public static Totals expectedTotals(int subtotal) {
    int tax = (int) Math.round(subtotal * Catalog.TAX_RATE);
    return new Totals(subtotal, Catalog.SHIPPING_FLAT_CENTS, tax, subtotal + Catalog.SHIPPING_FLAT_CENTS + tax);
  }
}
