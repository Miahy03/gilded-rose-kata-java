package com.gildedrose;

final class ItemUpdaterFactory {

    private static final ItemUpdater NORMAL = new NormalItemUpdater();
    private static final ItemUpdater AGED_BRIE = new AgedBrieUpdater();
    private static final ItemUpdater BACKSTAGE_PASS = new BackstagePassUpdater();
    private static final ItemUpdater SULFURAS = new SulfurasUpdater();

    private ItemUpdaterFactory() {
    }

    static ItemUpdater forItem(Item item) {
        switch (item.name) {
            case ItemNames.AGED_BRIE:
                return AGED_BRIE;
            case ItemNames.BACKSTAGE_PASS:
                return BACKSTAGE_PASS;
            case ItemNames.SULFURAS:
                return SULFURAS;
            default:
                return NORMAL;
        }
    }
}
