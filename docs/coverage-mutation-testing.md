# Confidence in tests

Once the dataset has been created through a test:
- Ask the audience what the limit is
    - Answer: the absence of assertions; demonstrate this by introducing an obvious regression

## Adding assertions at the end

Approach:
- Write an assertion with dummy values
- Run the test and let it fail
- Copy the actual returned values into the assertion to make the test pass

Challenge the audience: why do we do it this way?
- Because the legacy code is “right” — it runs the business
- The actual returned values matter little; what matters is that it still works at the end
    - in the same way, production-equivalent
    - but also bug-equivalent (the bugs are part of the business, users have adapted, fixing them risks introducing breaking changes)
- This is the essence of the golden master approach: **capture what it does to be able to check and replay it**, without necessarily understanding it
    - At this stage, it’s useless and counter-productive to spend mental and cognitive effort on understanding
        - Anecdote: people who spend hours in a dojo trying to model the code on paper before starting, in vain (except for getting a good headache)

Limits of this approach:
- See Mutation Testing

## Enter mutation testing

Let’s run mutation testing to show that, although coverage is complete, the code still contains mutations.

This illustrates the limit of the “assertions only at the end” approach:
- We only test the state at the end of the 20 days
- If during refactoring we introduce regressions that cancel out in the end across all days, we won’t see them
- Can we test the state at each day?
    - In theory, yes, but it would be time-consuming and extremely tedious

Here, mutation testing modified the code in a way that still gives the desired final result.

---

Mutation testing is based on the idea that

> Good tests shall fail

With it, there’s no escaping with tests that have high coverage but weak (or worse, missing) assertions.

### Principle of mutation testing
- Modify lines in the production code
- In such cases, at least one test should fail
- If all tests still pass, we say the *mutant survived*, which may indicate:
    - a weakness in the assertions
    - production code whose usefulness can be questioned

You can add the following configuration to specify:
- which class or classes should be covered
- which tests should be checked for adequate coverage

```xml
            <plugin>
                <groupId>org.pitest</groupId>
                <artifactId>pitest-maven</artifactId>
                <version>${pitest.plugin.version}</version>
                <configuration>
                    <targetClasses>
                        <param>com.gildedrose.GildedRose</param>
                    </targetClasses>
                    <targetTests>
                        <param>com.gildedrose.GildedRoseApprovalTest</param>
                    </targetTests>
                </configuration>
                <dependencies>
                    <dependency>
                        <groupId>org.pitest</groupId>
                        <artifactId>pitest-junit5-plugin</artifactId>
                        <version>${pitest.plugin.junit5.version}</version>
                    </dependency>
                </dependencies>
            </plugin>
```

The `<dependencies>` section allows you to tell Pitest that the test engine in use is JUnit 5.

### Example of a surviving mutation

In the configuration, you can enable export mode:


```xml
                <configuration>
                    ...
                    <features>
                        <feature>+export</feature>
                    </features>
                </configuration>
```

Running `pitest:mutationCoverage` generates a `target/pit-reports/export` directory.

It contains the bytecode of the generated mutant classes.

For example, if you choose mutant 24, you will see that the condition on line 43 has been inverted.
