package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Characterisation tests: they freeze the behaviour of the legacy code,
 * whether that behaviour is correct or not. They exist to protect the
 * refactoring, not to express the desired business rules.
 */
class GildedRoseTest {

    private static final String AGED_BRIE = "Aged Brie";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String BACKSTAGE_PASS = "Backstage passes to a TAFKAL80ETC concert";
    private static final String NORMAL = "+5 Dexterity Vest";

    // --- Normal items -----------------------------------------------------

    @Test
    void normalItemLosesOneQualityPerDay() {
        assertItem(update(NORMAL, 10, 20), 9, 19);
    }

    @Test
    void normalItemLosesTwoQualityPerDayOnceSellByDateHasPassed() {
        assertItem(update(NORMAL, 0, 20), -1, 18);
    }

    @Test
    void normalItemQualityNeverDropsBelowZero() {
        assertItem(update(NORMAL, 10, 0), 9, 0);
    }

    @Test
    void normalItemQualityNeverDropsBelowZeroAfterSellByDate() {
        assertItem(update(NORMAL, 0, 1), -1, 0);
    }

    // --- Aged Brie --------------------------------------------------------

    @Test
    void agedBrieGainsOneQualityPerDay() {
        assertItem(update(AGED_BRIE, 2, 0), 1, 1);
    }

    @Test
    void agedBrieGainsTwoQualityPerDayOnceSellByDateHasPassed() {
        assertItem(update(AGED_BRIE, 0, 10), -1, 12);
    }

    @Test
    void agedBrieQualityNeverExceedsFifty() {
        assertItem(update(AGED_BRIE, 10, 50), 9, 50);
    }

    @Test
    void agedBrieQualityNeverExceedsFiftyAfterSellByDate() {
        assertItem(update(AGED_BRIE, 0, 49), -1, 50);
    }

    // --- Sulfuras ---------------------------------------------------------

    @Test
    void sulfurasNeverChanges() {
        assertItem(update(SULFURAS, 0, 80), 0, 80);
    }

    @Test
    void sulfurasSellInDateNeverDecreases() {
        assertItem(update(SULFURAS, 5, 80), 5, 80);
    }

    @Test
    void sulfurasQualityIsNotClampedToFifty() {
        assertItem(update(SULFURAS, -1, 120), -1, 120);
    }

    // --- Backstage passes -------------------------------------------------

    @Test
    void backstagePassGainsOneQualityWhenMoreThanTenDaysRemain() {
        assertItem(update(BACKSTAGE_PASS, 15, 20), 14, 21);
    }

    @Test
    void backstagePassGainsTwoQualityAtElevenDaysRemaining() {
        // The sell-in date is compared before being decremented.
        assertItem(update(BACKSTAGE_PASS, 11, 20), 10, 21);
    }

    @Test
    void backstagePassGainsTwoQualityWhenTenDaysRemain() {
        assertItem(update(BACKSTAGE_PASS, 10, 20), 9, 22);
    }

    @Test
    void backstagePassGainsTwoQualityWhenSixDaysRemain() {
        assertItem(update(BACKSTAGE_PASS, 6, 20), 5, 22);
    }

    @Test
    void backstagePassGainsThreeQualityWhenFiveDaysRemain() {
        assertItem(update(BACKSTAGE_PASS, 5, 20), 4, 23);
    }

    @Test
    void backstagePassGainsThreeQualityOnTheLastDay() {
        assertItem(update(BACKSTAGE_PASS, 1, 20), 0, 23);
    }

    @Test
    void backstagePassDropsToZeroAfterTheConcert() {
        assertItem(update(BACKSTAGE_PASS, 0, 20), -1, 0);
    }

    @Test
    void backstagePassQualityNeverExceedsFifty() {
        assertItem(update(BACKSTAGE_PASS, 5, 49), 4, 50);
    }

    // --- Unknown and Conjured items ---------------------------------------

    @Test
    void unknownItemBehavesLikeANormalItem() {
        assertItem(update("foo", 10, 20), 9, 19);
    }

    @Test
    void conjuredItemCurrentlyBehavesLikeANormalItem() {
        // "Conjured" is not implemented in the legacy code: it degrades once per day.
        assertItem(update("Conjured Mana Cake", 3, 6), 2, 5);
    }

    // --- Collection level -------------------------------------------------

    @Test
    void anEmptyItemListIsSupported() {
        GildedRose app = new GildedRose(new Item[0]);
        app.updateQuality();
        assertEquals(0, app.items.length);
    }

    @Test
    void everyItemOfTheListIsUpdated() {
        Item[] items = new Item[] {
                new Item(NORMAL, 10, 20),
                new Item(AGED_BRIE, 10, 20),
                new Item(SULFURAS, 10, 20)
        };

        new GildedRose(items).updateQuality();

        assertItem(items[0], 9, 19);
        assertItem(items[1], 9, 21);
        assertItem(items[2], 10, 20);
    }

    // --- Golden master ----------------------------------------------------

    @Test
    void thirtyDayScenarioMatchesTheLegacyOutput() throws IOException {
        Item[] items = new Item[] {
                new Item("+5 Dexterity Vest", 10, 20),
                new Item("Aged Brie", 2, 0),
                new Item("Elixir of the Mongoose", 5, 7),
                new Item("Sulfuras, Hand of Ragnaros", 0, 80),
                new Item("Sulfuras, Hand of Ragnaros", -1, 80),
                new Item("Backstage passes to a TAFKAL80ETC concert", 15, 20),
                new Item("Backstage passes to a TAFKAL80ETC concert", 10, 49),
                new Item("Backstage passes to a TAFKAL80ETC concert", 5, 49),
                new Item("Conjured Mana Cake", 3, 6)
        };

        String actual = renderThirtyDays(items).replaceAll("\n+$", "\n");
        String expected = readGoldenMaster().replaceAll("\n+$", "\n");

        assertEquals(expected, actual);
    }

    // --- Helpers ----------------------------------------------------------

    private Item update(String name, int sellIn, int quality) {
        Item item = new Item(name, sellIn, quality);
        new GildedRose(new Item[] { item }).updateQuality();
        return item;
    }

    private void assertItem(Item item, int expectedSellIn, int expectedQuality) {
        assertEquals(expectedSellIn, item.sellIn, "unexpected sellIn for " + item.name);
        assertEquals(expectedQuality, item.quality, "unexpected quality for " + item.name);
    }

    private String renderThirtyDays(Item[] items) {
        GildedRose app = new GildedRose(items);
        StringBuilder output = new StringBuilder();

        for (int day = 0; day < 30; day++) {
            output.append("-------- day ").append(day).append(" --------\n");
            output.append("name, sellIn, quality\n");
            for (Item item : items) {
                output.append(item).append('\n');
            }
            output.append('\n');
            app.updateQuality();
        }

        return output.toString();
    }

    private String readGoldenMaster() throws IOException {
        InputStream stream = GildedRoseTest.class.getResourceAsStream("/golden-master-30-days.txt");
        if (stream == null) {
            throw new IllegalStateException("golden-master-30-days.txt not found on the test classpath");
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        }

        return content.toString();
    }
}
