package com.gildedrose;

final class ItemQuality {

    static final int MINIMUM = 0;
    static final int MAXIMUM = 50;

    private ItemQuality() {
    }

    static void increase(Item item) {
        if (item.quality < MAXIMUM) {
            item.quality = item.quality + 1;
        }
    }

    static void decrease(Item item) {
        if (item.quality > MINIMUM) {
            item.quality = item.quality - 1;
        }
    }
}
