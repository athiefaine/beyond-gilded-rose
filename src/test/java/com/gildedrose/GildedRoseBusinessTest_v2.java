package com.gildedrose;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GildedRoseBusinessTest_v2 {

    @Test
    void aged_brie_quality_increases_by_1() {
        givenAgedBrie()
                .withQuality(25)
                .withSellIn(10)
                .whenUpdatingQuality()
                .thenTheQualityIncreasedBy(1);
    }

    @Test
    void normal_item_quality_decreases_by_1() {
        givenNormalItem("Elixir of the Mongoose")
                .withQuality(7)
                .withSellIn(5)
                .whenUpdatingQuality()
                .thenTheQualityDecreasedBy(1);
    }

    @Test
    void backstage_pass_drops_to_zero_after_concert() {
        givenBackstagePass()
                .withQuality(30)
                .withSellIn(0)
                .whenUpdatingQuality()
                .thenTheQualityDroppedToZero();
    }

    // ---------------- DSL ----------------

    private static ItemTestBuilder givenAgedBrie() {
        return new ItemTestBuilder("Aged Brie");
    }

    private static ItemTestBuilder givenBackstagePass() {
        return new ItemTestBuilder("Backstage passes to a TAFKAL80ETC concert");
    }

    private static ItemTestBuilder givenNormalItem(String name) {
        return new ItemTestBuilder(name);
    }

    static class ItemTestBuilder {
        private final String name;
        private int quality;
        private int sellIn;
        private Item before;
        private Item after;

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
            before = new Item(name, sellIn, quality);
            // on passe une copie pour éviter les effets de bord
            GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
            app.updateQuality();
            after = app.items[0];
            return this;
        }

        void thenTheQualityIncreasedBy(int delta) {
            assertThat(after.quality - before.quality)
                    .as("Expected quality to increase by %s but was %s",
                            delta, after.quality - before.quality)
                    .isEqualTo(delta);
        }

        void thenTheQualityDecreasedBy(int delta) {
            assertThat(before.quality - after.quality)
                    .as("Expected quality to decrease by %s but was %s",
                            delta, before.quality - after.quality)
                    .isEqualTo(delta);
        }

        void thenTheQualityDroppedToZero() {
            assertThat(after.quality).isZero();
        }

        void thenTheQualityIsUnchanged() {
            assertThat(after.quality).isEqualTo(before.quality);
        }

        void thenTheSellInDecreasedBy(int delta) {
            assertThat(before.sellIn - after.sellIn)
                    .as("Expected sellIn to decrease by %s but was %s",
                            delta, before.sellIn - after.sellIn)
                    .isEqualTo(delta);
        }

        void thenTheSellInIsUnchanged() {
            assertThat(after.sellIn).isEqualTo(before.sellIn);
        }
    }
}
