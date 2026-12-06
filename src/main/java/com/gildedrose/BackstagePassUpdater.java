package com.gildedrose;

final class BackstagePassUpdater implements ItemUpdater {

    @Override
    public void update(Item item) {
        ItemQuality.increase(item);
        if (item.sellIn < 11) {
            ItemQuality.increase(item);
        }
        if (item.sellIn < 6) {
            ItemQuality.increase(item);
        }

        item.sellIn = item.sellIn - 1;

        if (item.sellIn < 0) {
            item.quality = 0;
        }
    }
}
