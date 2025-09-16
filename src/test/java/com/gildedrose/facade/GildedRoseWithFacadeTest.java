package com.gildedrose.facade;

import com.gildedrose.GildedRoseFacade;
import org.junit.jupiter.api.Test;

public class GildedRoseWithFacadeTest {

        @Test
        void goldenMaster() {
            GildedRoseFacade gildedRose = new GildedRoseFacade.GildedRoceFacadeBuilder()
                    .withItem("Aged Brie", 10, 25)
                    .withItem("Backstage passes to a TAFKAL80ETC concert", 15, 25)
                    .withItem("Sulfuras, Hand of Ragnaros", -10, 25)
                    .withItem("Ring of Cannot-Reproduce", 10, 25)
                    .build();


            for (int day=0; day<20;day++) {
                gildedRose.updateQuality();
            }
        }

}
