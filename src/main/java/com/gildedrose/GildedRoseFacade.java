package com.gildedrose;

import java.util.ArrayList;
import java.util.List;

public class GildedRoseFacade {

    private final GildedRose gildedRose;

    private GildedRoseFacade(GildedRose gildedRose) {
        this.gildedRose = gildedRose;
    }

    public void updateQuality() {
        gildedRose.updateQuality();
    }

    public static class GildedRoceFacadeBuilder {

        private final List<Item> items = new ArrayList<>();

        public GildedRoceFacadeBuilder withItem(String name, int sellIn, int quality) {
            items.add(new Item(name, sellIn, quality));
            return this;
        }

        public GildedRoseFacade build() {
            return new GildedRoseFacade(new GildedRose(items.toArray(new Item[0])));
        }
    }

}
