package com.gildedrose;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

public class GildedRoseWithDataBabyStepsTest {


    Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25),
            new Item("Backstage passes to a TAFKAL80ETC concert", 15, 25),
            new Item("Sulfuras, Hand of Ragnaros", -10, 25),
            new Item("Ring of Cannot-Reproduce", 10, 25),
    };

    @Test
    void goldenMaster() {
        GildedRose gildedRose = new GildedRose(items);

        for (int day=0; day<20;day++) {
            gildedRose.updateQuality();
        }

        Assertions.assertThat(items).extracting("quality")
                .containsExactly(50, 0, 25, 0);
    }
}
