# P4C-PMD

P4C-PMD is a PMD 7 port of the Java rules from the **Alibaba Java Coding Guidelines**. It migrates the rules from Alibaba's original `p3c-pmd`, which targets older PMD APIs.

The project provides **56 Java rules in 10 categories**, is compiled for Java 8, and includes compatibility tests for Java 21 language features.

## Use Cases

- Enforce Alibaba Java Coding Guidelines in local builds and CI pipelines.
- Migrate projects from the original `p3c-pmd` to PMD 7.
- Enable only the rule categories needed by a project or quality gate.

## Maven Usage

Install `com.gacfox.p4c:p4c-pmd:1.0-SNAPSHOT` into your local or internal Maven repository. For a source checkout, run:

```bash
mvn clean install
```

Then add P4C-PMD as a dependency of `maven-pmd-plugin` in your project's `pom.xml`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-pmd-plugin</artifactId>
    <version>3.28.0</version>
    <configuration>
        <!-- Set this to your project's Java source version. -->
        <targetJdk>8</targetJdk>
        <printFailingErrors>true</printFailingErrors>
        <rulesets>
            <ruleset>rulesets/java/p4c-comment.xml</ruleset>
            <ruleset>rulesets/java/p4c-concurrent.xml</ruleset>
            <ruleset>rulesets/java/p4c-constant.xml</ruleset>
            <ruleset>rulesets/java/p4c-exception.xml</ruleset>
            <ruleset>rulesets/java/p4c-flowcontrol.xml</ruleset>
            <ruleset>rulesets/java/p4c-naming.xml</ruleset>
            <ruleset>rulesets/java/p4c-oop.xml</ruleset>
            <ruleset>rulesets/java/p4c-orm.xml</ruleset>
            <ruleset>rulesets/java/p4c-other.xml</ruleset>
            <ruleset>rulesets/java/p4c-set.xml</ruleset>
        </rulesets>
    </configuration>
    <dependencies>
        <dependency>
            <groupId>com.gacfox.p4c</groupId>
            <artifactId>p4c-pmd</artifactId>
            <version>1.0-SNAPSHOT</version>
        </dependency>
    </dependencies>
    <executions>
        <execution>
            <id>p4c-check</id>
            <phase>verify</phase>
            <goals>
                <goal>check</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Remove any `<ruleset>` entries you do not need. With the execution above, `mvn verify` fails when violations are found. To generate a report without adding the execution, run:

```bash
mvn pmd:pmd
```

The XML report is written to `target/pmd.xml`. Violation messages default to Chinese; use `-Dp4c.pmd.language=en` to enable English messages.

## Build and Test

```bash
mvn clean verify
```

## Original Project

This work is based on Alibaba's original projects:

- [Alibaba Java Coding Guidelines and P3C](https://github.com/alibaba/p3c)
