package com.ahmadrauf.qa.data;

/** Stable product ids and names from the store catalog, for readable tests. */
public final class Catalog {

  private Catalog() {}

  public static final String DESK_LAMP = "p-100";
  public static final String THROW_BLANKET = "p-101";
  public static final String POUR_OVER_SET = "p-102";
  public static final String SKILLET = "p-103";
  public static final String CUTTING_BOARD = "p-104";
  public static final String HIKING_SOCKS = "p-105";
  public static final String WATER_BOTTLE = "p-106";
  /** Only 3 in stock: used for stock-limit tests. */
  public static final String HEADLAMP = "p-107";

  public static final int SHIPPING_FLAT_CENTS = 599;
  public static final double TAX_RATE = 0.08;
}
