# Testing Gilded Rose domain

## Step 1: running an example mapping

We would have the following user stories:

- quality boundaries
- standard items quality management
- Aged Brie quality management
- Backstage quality management
- Sulfuras quality management

![Example mapping](img/example_mapping_1.png)

## Step 2: introducing a test DSL

Instead of comparing the contents of items array against reference values, as in *golden master*, we prefere comparing
quality and sell-in against expected values.

Moreover, we want to define our item and updating the quality in a fluent manner.

So we have tests that look like:

```java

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
```

Then we implement a DSL (Domain-Specific Language) as a Builder:

```java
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
```

The code can be found and executed in `GildedRoseBusinessTest_v1`.
We did not implement every scenario in the example mapping, it is just to illustrate the concepts.

**Limitations:**

- we compare against a nominal value, showing the increase or decrease tendency would be more meaningful

## Step 3: comparing the tendency

We modifiy the DSL to support definitions like this:

```java

@Test
void normal_item_quality_decreases_by_1() {
    givenNormalItem("Elixir of the Mongoose")
            .withQuality(7)
            .withSellIn(5)
            .whenUpdatingQuality()
            .thenTheQualityDecreasedBy(1);
}
```

The DSL builder must support *before* and *after* values in the **when** part, and computing a *delta* in the **then**
part:

```java
   static class ItemTestBuilder {
    private final String name;
    private int quality;
    private int sellIn;
    private Item before;
    private Item after;

        ...

    ItemTestBuilder whenUpdatingQuality() {
        before = new Item(name, sellIn, quality);
        // using a copy to avoid side-effects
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
```

The code can be found and executed in `GildedRoseBusinessTest_v2`.

**Limitations:**

- we need to define nominal values for quality and sell-in which combines awkwardly with the tendency assertions
- we do not test against boundaries yet
- `whenUpdatingQuality()` matches code naming but does not feel domain-oriented

### Step 4: satisfyingly domain-oriented

We set the default quality to 25 (as an average between 0 and 50) and introduce `whenNextDayPasses()`:

```java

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
```

Please note that `sellIn` has been replaced with the notion of `expiration`.

In order to test boundaries, and for the special case of Sulfuras, we set the initial quality:

```java
    // --- Quality boundaries ---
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

// --- Sulfuras ---
@Test
void sulfuras_never_changes_quality() {
    givenSulfuras()
            .withQuality(80) // exception : valeur fixe métier
            .withExpirationIn(0)
            .whenNextDayPasses()
            .thenTheQualityIsUnchanged();
}
```

For boundary testing, the sell-in doesn't matter so we have a default value at 10 days.

Changes on the item builder are obvious, you can see them on `GildedRoseBusinessTest_v3`.

## Step 5: tidying test organisation

We are getting a lot of tests so we use the `@Nested` annotation:

```java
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

```

When run, tests are displayed like this:

![Nested run display](img/run_nested.png)

## Step 6: golden master alternative with Living Documentation

When we build the golden master, we can capture values and plot them in order to obtain a plot chart:

```mermaid
xychart-beta
    title "Évolution de la qualité des items"
x-axis SellIn
    y-axis Quality
line "Standard Item" [30, 29, 28, 27, 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 13, 11, 9, 7, 5, 3, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
line "Aged Brie" [10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 27, 29, 31, 33, 35, 37, 39, 41, 43, 45, 47, 49, 50, 50, 50, 50, 50, 50, 50, 50, 50]
line "Sulfuras, Hand of Ragnaros" [80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 80]
line "Backstage passes to a TAFKAL80ETC concert" [10, 11, 12, 13, 14, 15, 17, 19, 21, 23, 25, 28, 31, 34, 37, 40, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0] 
```

It helps to understand the behavior oh the various item quality evolution in a visual way, and to grasp the math formula
behind.

The code that generates the chart can be run in `DocumentationTest`.

## Math formulas

### Notations

$$
\begin{aligned}
q_t &= \text{quality at day } t,\\
s_t &= \text{sellIn at day } t, \quad s_t = s_0 - t,\\
\operatorname{clamp}(x;a,b) &= \min\{b,\max\{a,x\}\}.
\end{aligned}
$$

### General formula

$$
q_{t+1} = \operatorname{clamp}\big(q_t + d_t;\;0,\;50\big),
$$

### Specialization by Item

#### Standard Items

$$
d_t =
\begin{cases}
-1 & \text{if } s_t \ge 0,\\[4pt]
-2 & \text{if } s_t < 0.
\end{cases}
$$

#### Aged Brie

$$
d_t =
\begin{cases}
+1 & \text{if } s_t \ge 0,\\[4pt]
+2 & \text{if } s_t < 0.
\end{cases}
$$

#### Backstage

$$
d_t =
\begin{cases}
+1 & \text{if } s_t > 10,\\[4pt]
+2 & \text{if } 6 \le s_t \le 10,\\[4pt]
+3 & \text{if } 1 \le s_t \le 5,\\[4pt]
-q_t & \text{if } s_t \le 0.
\end{cases}
$$

#### Sulfuras

$$
d_t = 0
$$

#### Conjured Items

$$
d_t =
\begin{cases}
-2 & \text{if } s_t \ge 0,\\[4pt]
-4 & \text{if } s_t < 0.
\end{cases}
$$

### $d_t$ evolution by sell-in



| Item      | $$s_t > 10$$ | $$6 <= s_t <= 10$$ | $$1 <= s_t <= 5$$ | $$s_t <= 0$$  |
|-----------|--------------|--------------------|-------------------|---------------|
| Standard  | -1           | -1                 | -1                | -2            |
| Aged Brie | +1           | +1                 | +1                | +2            |
| Backstage | +1           | +2                 | +3                | $-q_t$   (=0) |
| Sulfuras  | 0            | 0                  | 0                 | 0             |
| Conjured  | -2           | -2                 | -2                | -4            |
