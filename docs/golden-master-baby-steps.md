# Building Golden Master with baby steps


## Goals

- How do we start when initial items list is not provided ?
- We want to define a list of items that will lead to an optimal code coverage


## Steps

### Getting started

- create an empty items list and update quality once
```java
Item[] items = new Item[] {};

    @Test
    void goldenMaster() {
        GildedRose gildedRose = new GildedRose(items);
        gildedRose.updateQuality();
    }
```
> **Important note**
> 
> We didn't add assertions yet, because what currently matters is getting an optimal code coverage.
> The code coverage will be the same whatever the result of assertions (pass or fail), so we don't bother
> with the assertions yet.

=> only the `for`loop is partially covered

### First item

Heuristics: start with constant values found in code
- name: `"Aged Brie"`, `"Backstage.."`
- quality: 0, 50
- sellIn: 11, 6

We can start with :
```java
Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25)
    };
```

Coverage is slightly improved.

### More items

Let's add the Backstage:

```java
Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25),
            new Item("Backstage passes to a TAFKAL80ETC concert", 10, 25)
    };
```

Yes, coverage improved!

The last one should be Sulfuras:

```java
Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25),
            new Item("Backstage passes to a TAFKAL80ETC concert", 10, 25),
            new Item("Sulfuras, Hand of Ragnaros", 10, 25)
    };
```
We are nearing about 50% coverage with these cases.

### Enter the sellIn

The bottom block of code is not covered:![](img/coverage_10.png)

This is due to the `sellIn` that never goes below 0.

What we may do:
- add more items with `sellIn` below 0 (but that can be time-consuming and increase the complexity of the test dataset)
- iterate on `updateQuality()`, as in line 40 `sellIn`is decreased, there is a possibility that soon we will have a negative sell-in
  - let's try this

```java
    @Test
    void goldenMaster() {
        GildedRose gildedRose = new GildedRose(items);

        for (int day=0; day<15;day++) {
            gildedRose.updateQuality();
        }
    }
```

That partially solves the bottom block coverage issue.

But we missed a point.

### What about standard items

What if an item is not Aged Brie, Backstage or Sulfuras ? Let's add a new item type:

```java
Item[] items = new Item[] {
            new Item("Aged Brie", 10, 25),
            new Item("Backstage passes to a TAFKAL80ETC concert", 10, 25),
            new Item("Sulfuras, Hand of Ragnaros", 10, 25),
            new Item("Ring of Cannot-Reproduce", 10, 25),
    };
```

### Last improvements

Code coverage is far better. But some elements are missing:

#### Conditions on item quality

Here quality is never evaluated below 0:
![](img/coverage_20.png)

If we iterate on more days (for instance 20 instead of 15) that fixes the issue.

#### Conditions on sellIn
Next one is the condition on `sellIn<11` for backstage pass. It is because our Backstage item starts at `sellIn=10`.
We can fix this by changing the item definition with a `sellIn` at 15.

#### Last condition to cover

The last one is incredibly touchy:
![](img/coverage_30.png)

The condition on line 47 never evaluates with an item that is Sulfuras. The cause is not obvious:
- going into this block needs having a negative sell-in (on line 43)
- but if we look 4 lines above, Sulfuras sell-in is never decreased
```java
if (!items[i].name.equals("Sulfuras, Hand of Ragnaros")) {
    items[i].sellIn = items[i].sellIn - 1;
}
```
- our Sulfuras starts will a sell-in of 10
- => let's change this with a negative sell-in

So this testing code gives a code coverage of 100%:

```java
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
    }
```