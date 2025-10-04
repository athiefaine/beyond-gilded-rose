package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class DocumentationTest {

    @Test
    void generateGildedRoseCurves() throws IOException {
        // Plage de sellIn pour la simulation
        List<Integer> sellIns = IntStream.rangeClosed(0, 35)
                .boxed()
                .sorted(Comparator.reverseOrder()) // 15,14,...,-1
                .toList();

        // Jeux d’items avec qualité initiale par défaut
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Standard Item", 30);
        items.put("Aged Brie", 10);
        items.put("Sulfuras, Hand of Ragnaros", 80);
        items.put("Backstage passes to a TAFKAL80ETC concert", 10);
    //    items.put("Conjured Mana Cake", 48);


        StringBuilder mermaid = new StringBuilder();
        mermaid.append("```mermaid\n");
        mermaid.append("xychart-beta\n");
        mermaid.append("    title \"Évolution de la qualité des items\"\n");
        mermaid.append("    x-axis SellIn\n");
        mermaid.append("    y-axis Quality\n");

        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String name = entry.getKey();
            int initialQuality = entry.getValue();

            // Collecte des qualités simulées
            List<Integer> qualities = new ArrayList<>();
            qualities.add(initialQuality);
            Item item = new Item(name, 15, initialQuality);
            GildedRose app = new GildedRose(new Item[]{item});
            sellIns.forEach(sellIn -> {
                app.updateQuality();
                qualities.add(item.quality);
            });



            String values = qualities.stream().map(Object::toString).collect(Collectors.joining(", "));
            mermaid.append("    line \"").append(escape(name)).append("\" [").append(values).append("] ").append("\n");

        }

        mermaid.append("```\n");

        // Sauvegarde dans un .md
        Path output = Paths.get("target/docs/gilded-rose.md");
        Files.createDirectories(output.getParent());
        Files.writeString(output, "# Gilded Rose — courbes qualité\n\n" + mermaid,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        System.out.println("Documentation générée : " + output.toAbsolutePath());
    }

    private String escape(String s) {
        return s.replace("\"", "\\\"");
    }
}


