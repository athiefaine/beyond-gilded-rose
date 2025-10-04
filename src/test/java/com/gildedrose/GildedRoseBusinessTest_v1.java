package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GildedRoseBusinessTest_v1 {

    @Test
    void sulfuras_quality_is_unchanged() {
        givenSulfuras()
                .withQuality(80)
                .withSellIn(0)
                .whenUpdatingQuality()
                .thenTheQualityIs(80);
    }

    @Test
    void aged_brie_quality_increases_in_quality() {
        givenAgedBrie()
                .withQuality(10)
                .withSellIn(5)
                .whenUpdatingQuality()
                .thenTheQualityIs(11);
    }

    @Test
    void aged_brie_quality_increases_twice_faster_in_quality_after_expiration() {
        givenAgedBrie()
                .withQuality(10)
                .withSellIn(-2)
                .whenUpdatingQuality()
                .thenTheQualityIs(12);
    }

    // ---------------- DSL ----------------

    private static ItemTestBuilder givenSulfuras() {
        return new ItemTestBuilder("Sulfuras, Hand of Ragnaros");
    }

    private static ItemTestBuilder givenAgedBrie() {
        return new ItemTestBuilder("Aged Brie");
    }

    static class ItemTestBuilder {
        private final String name;
        private int quality;
        private int sellIn;
        private Item initial;
        private Item updated;

        ItemTestBuilder(String name) {
            this.name = name;
        }

        ItemTestBuilder withQuality(int quality) {
            this.quality = quality;
            return this;
        }

        ItemTestBuilder withSellIn(int sellIn) {
            this.sellIn = sellIn;
            return this;
        }

        ItemTestBuilder whenUpdatingQuality() {
            initial = new Item(name, sellIn, quality);
            GildedRose app = new GildedRose(new Item[]{initial});
            app.updateQuality();
            updated = app.items[0];
            return this;
        }

        void thenTheQualityIs(int expectedQuality) {
            assertThat(updated.quality).isEqualTo(expectedQuality);
        }

    }
}
