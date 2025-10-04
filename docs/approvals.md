# Golden master with approval testing

Add the following dependency to `pom.xml`:

```xml
        <!-- Approvals -->
        <dependency>
            <groupId>com.approvaltests</groupId>
            <artifactId>approvaltests</artifactId>
            <version>25.4.3</version>
            <scope>test</scope>
        </dependency>
```

You then need to capture the execution of GildedRose for many days in a text:

```java
       StringBuilder output = new StringBuilder();

        for (int day = 0; day < 20; day++) {
            output.append("-------- day ").append(day).append(" --------\n");
            for (Item item : items) {
                output.append(item).append("\n");
            }
            output.append("\n");
            gildedRose.updateQuality();
        }
```

Then you use the below instruction that will:
- write a golden master to an `.received.txt` file
- compare its contents against an `.approved.txt` file
- open a diff tool if the contents differ

```java
        Approvals.verify(output.toString(), options);
```

You need to check the contents of the `.received.txt` file. Once it is satisfying, you can rename it to `.approved.txt` that defines the *golden master* (then you will need to cmmit/push it).

The fact that the text files are generated in the source code directory may be an issue. to circumvent this you can add the following line before running `verify()`:


```java
        Options options = new Options()
                .forFile()
                .withBaseName("../../../resources/com/gildedrose/goldenMaster");

        Approvals.verify(output.toString(), options);
```

For more details see `GildedRoseApprovalTest`.