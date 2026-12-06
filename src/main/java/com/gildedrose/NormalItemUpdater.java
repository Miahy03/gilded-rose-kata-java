package com.gildedrose;

final class NormalItemUpdater implements ItemUpdater {

    @Override
    public void update(Item item) {
        ItemQuality.decrease(item);
        item.sellIn = item.sellIn - 1;
        if (item.sellIn < 0) {
            ItemQuality.decrease(item);
        }
    }
}
