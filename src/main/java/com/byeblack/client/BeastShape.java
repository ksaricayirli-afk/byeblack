package com.byeblack.client;

/** Insansi yaratik govdesinin olculeri (piksel). Doku: 64x64. */
public record BeastShape(String name,
                         int headW, int headH, int headD,
                         int bodyW, int bodyH, int bodyD,
                         int armW, int armLen,
                         int legW, int legLen,
                         int neck, boolean armsForward, float swing) {

    public static final BeastShape STALKER = new BeastShape("void_stalker", 5, 7, 5, 6, 16, 3, 2, 28, 2, 22, 2, false, 0.8f);
    public static final BeastShape PALE_WALKER = new BeastShape("pale_walker", 6, 6, 6, 6, 12, 4, 2, 22, 2, 12, 0, false, 1.0f);
    public static final BeastShape CRAWLER = new BeastShape("crawler", 8, 6, 7, 9, 8, 5, 2, 22, 2, 8, 0, true, 1.4f);
    public static final BeastShape HOLLOW_GIANT = new BeastShape("hollow_giant", 5, 6, 5, 8, 20, 4, 2, 34, 2, 30, 1, false, 0.6f);
}
