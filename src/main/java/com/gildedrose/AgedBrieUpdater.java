package com.gildedrose;

final class AgedBrieUpdater implements ItemUpdater {

    @Override
    public void update(Item item) {
        ItemQuality.increase(item);
        item.sellIn = item.sellIn - 1;
        if (item.sellIn < 0) {
            ItemQuality.increase(item);
        }
    }
}
