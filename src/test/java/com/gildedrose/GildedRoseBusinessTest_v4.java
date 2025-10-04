package com.gildedrose;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class GildedRoseBusinessTest_v4 {

    // --- Quality boundaries ---
    @Nested
    @Order(10)
    class QualityBoundaries {

        @Test
        void quality_never_drops_below_zero() {
            givenStandardItem()
                    .withQuality(0) // borne spécifique
                    .whenNextDayPasses()
                    .thenTheQualityIs(0);
        }

        @Test
        void quality_never_exceeds_fifty() {
            givenAgedBrie()
                    .withQuality(50) // borne spécifique
                    .whenNextDayPasses()
                    .thenTheQualityIs(50);
        }

    }


    @Nested
    @Order(30)
    class AgedBrie {

        @Test
        void aged_brie_increases_in_quality_before_expiration() {
            givenAgedBrie()
                    .withExpirationIn(10)
                    .whenNextDayPasses()
                    .thenTheQualityIncreasedBy(1);
        }

        @Test
        void aged_brie_increases_in_quality_twice_as_fast_after_expiration() {
            givenAgedBrie()
                    .withExpirationIn(0)
                    .whenNextDayPasses()
                    .thenTheQualityIncreasedBy(2);
        }

    }

    @Nested
    @Order(50)
    class Sulfuras {

        @Test
        void sulfuras_never_changes_quality() {
            givenSulfuras()
                    .withQuality(80) // exception : valeur fixe métier
                    .withExpirationIn(0)
                    .whenNextDayPasses()
                    .thenTheQualityIsUnchanged();
        }
    }

    @Nested
    @Order(40)
    class Backstage {

        @Test
        void backstage_pass_increases_by_one_when_more_than_ten_days_left() {
            givenBackstagePass()
                    .withExpirationIn(15)
                    .whenNextDayPasses()
                    .thenTheQualityIncreasedBy(1);
        }

        @Test
        void backstage_pass_increases_by_two_when_ten_days_or_less_left() {
            givenBackstagePass()
                    .withExpirationIn(10)
                    .whenNextDayPasses()
                    .thenTheQualityIncreasedBy(2);
        }

        @Test
        void backstage_pass_increases_by_three_when_five_days_or_less_left() {
            givenBackstagePass()
                    .withExpirationIn(5)
                    .whenNextDayPasses()
                    .thenTheQualityIncreasedBy(3);
        }

        @Test
        void backstage_pass_drops_to_zero_after_expiration() {
            givenBackstagePass()
                    .withExpirationIn(0)
                    .whenNextDayPasses()
                    .thenTheQualityIs(0);
        }

    }

    @Nested
    @Order(20)
    class StandardItems {

        @Test
        void standard_item_decreases_by_one_before_expiration() {
            givenStandardItem()
                    .withExpirationIn(5)
                    .whenNextDayPasses()
                    .thenTheQualityDecreasedBy(1);
        }

        @Test
        void standard_item_decreases_by_two_after_expiration() {
            givenStandardItem()
                    .withExpirationIn(0)
                    .whenNextDayPasses()
                    .thenTheQualityDecreasedBy(2);
        }

    }

    // --- DSL Entry Points ---
    private ItemTestBuilder givenAgedBrie() {
        return new ItemTestBuilder("Aged Brie");
    }

    private ItemTestBuilder givenSulfuras() {
        return new ItemTestBuilder("Sulfuras, Hand of Ragnaros");
    }

    private ItemTestBuilder givenBackstagePass() {
        return new ItemTestBuilder("Backstage passes to a TAFKAL80ETC concert");
    }

    private ItemTestBuilder givenStandardItem() {
        return new ItemTestBuilder("Standard Item");
    }

    static class ItemTestBuilder {
        private final String name;
        private int sellIn = 10;     // valeur métier par défaut
        private int quality = 25;    // valeur métier par défaut

        private Item before;
        private Item after;

        ItemTestBuilder(String name) {
            this.name = name;
        }

        ItemTestBuilder withQuality(int quality) {
            this.quality = quality;
            return this;
        }

        ItemTestBuilder withExpirationIn(int days) {
            this.sellIn = days;
            return this;
        }

        ItemTestBuilder whenNextDayPasses() {
            before = new Item(name, sellIn, quality);
            // on passe une copie pour éviter les effets de bord
            GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
            app.updateQuality();
            after = app.items[0];
            return this;
        }

        void thenTheQualityIs(int expected) {
            assertThat(after.quality).isEqualTo(expected);
        }

        void thenTheQualityIsUnchanged() {
            assertThat(after.quality).isEqualTo(before.quality);
        }

        void thenTheQualityIncreasedBy(int increment) {
            assertThat(after.quality).isEqualTo(before.quality + increment);
        }

        void thenTheQualityDecreasedBy(int decrement) {
            assertThat(after.quality).isEqualTo(before.quality - decrement);
        }
    }

}

