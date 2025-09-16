# About softening production code

It may be tempting to modify production code before testing it in order to make testing easier.

With Gilded Rose, the following constraints force the tests to be in the same package than production code:
- the visibility of classes `GildedRose` and `Item` is package-protected
- class `Item` has no public accessors

## Package-protected visibility

The *seam* is easy to introduce: just add `public` to the classes visibility.

**Impacts:** You make `GildedRose` and `Item` classes accessible to the rest of the code, which may be a design flaw.


## Missing accessors

Adding public getters and setters to the class `Item` is easy, but making `GildedRose` use them can be tedious.

But it can be made easier following the following steps:

- first, replace the loop with an enhanced `for`
- next select any `item.name` expression and perform an **Extract Method**, applied to all occurrences
- next, select the extraxted `getName()` method and move it to class `Item`, elevating its visibility to public in the process

**Impacts**: this approach brings many modifications to the production code source

## Using a Facade class

Define the following facade class (in the same package as `GildedRose`):

```java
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
```

The Builder forces to add all the items before being able to perform `updateQuality()`, it helps to protect the invariant that all items must be added before.

Please note that `Item` class is not visible outside the facade.

The test code to use the facade is as follows (and can be located in any package):

```java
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
```

**Note:** If needed, the facade class can be located in test scope, in order to prevent any pollution of the production code.