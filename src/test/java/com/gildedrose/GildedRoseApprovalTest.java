package com.gildedrose;

import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.Test;

public class GildedRoseApprovalTest {


    Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25),
            new Item("Backstage passes to a TAFKAL80ETC concert", 15, 25),
            new Item("Sulfuras, Hand of Ragnaros", -10, 25),
            new Item("Ring of Cannot-Repfroduce", 10, 25),
    };


    @Test
    void goldenMaster() {
        GildedRose gildedRose = new GildedRose(items);

        StringBuilder output = new StringBuilder();

        for (int day = 0; day < 20; day++) {
            output.append("-------- day ").append(day).append(" --------\n");
            for (Item item : items) {
                output.append(item).append("\n");
            }
            output.append("\n");
            gildedRose.updateQuality();
        }

        Options options = new Options()
                .forFile()
                .withBaseName("../../../resources/com/gildedrose/goldenMaster");

        Approvals.verify(output.toString(), options);
    }
}
