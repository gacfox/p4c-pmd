# P4C-PMD 代码规约规则集（PMD7）

`p4c-pmd` 是阿里巴巴 Java 开发手册（原 `p3c-pmd`）在 **PMD 7** 上的纯 Java 重实现版本。

- **基线版本**：Java 8（`--release 8`），兼容在 Java 8 与 Java 21 项目中运行。
- **PMD 版本**：PMD `7.30.0`（基于全新的 AST、符号表与 `JTypeMirror` 类型解析，无需任何魔改 TypeResolver）。
- **规则覆盖**：移植原版全部 **10 大类 56 条 Java 规则**（已剔除过时的 Velocity 规则），并对 Java 16/21 新特性（`record`、switch 表达式与模式匹配、虚拟线程、模式变量等）做了防误报适配。

## 快速接入

### 1. Maven 依赖

```xml
<dependency>
    <groupId>com.gacfox.p4c</groupId>
    <artifactId>p4c-pmd</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置规则集（Rulesets）

规则集位于 `rulesets/java/` 目录下，可按需引入：

| 规则集路径 | 说明 | 规则数 |
| :--- | :--- | :--- |
| `rulesets/java/p4c-comment.xml` | 注释规范 | 6 |
| `rulesets/java/p4c-concurrent.xml` | 并发与线程池 | 9 |
| `rulesets/java/p4c-constant.xml` | 常量与魔法值 | 2 |
| `rulesets/java/p4c-exception.xml` | 异常与事务 | 3 |
| `rulesets/java/p4c-flowcontrol.xml` | 流程控制 | 4 |
| `rulesets/java/p4c-naming.xml` | 命名风格 | 11 |
| `rulesets/java/p4c-oop.xml` | 面向对象与 POJO | 7 |
| `rulesets/java/p4c-orm.xml` | ORM / iBATIS | 1 |
| `rulesets/java/p4c-other.xml` | 其他通用规约 | 7 |
| `rulesets/java/p4c-set.xml` | 集合操作 | 6 |

### 3. 在 Maven PMD 插件中使用

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-pmd-plugin</artifactId>
    <version>3.28.0</version>
    <configuration>
        <targetJdk>8</targetJdk>
        <rulesets>
            <ruleset>rulesets/java/p4c-oop.xml</ruleset>
            <ruleset>rulesets/java/p4c-set.xml</ruleset>
            <ruleset>rulesets/java/p4c-concurrent.xml</ruleset>
        </rulesets>
    </configuration>
    <dependencies>
        <dependency>
            <groupId>com.gacfox.p4c</groupId>
            <artifactId>p4c-pmd</artifactId>
            <version>1.0-SNAPSHOT</version>
        </dependency>
    </dependencies>
</plugin>
```

### 4. 在 PMD CLI 中使用

```bash
pmd check -d /path/to/src -R rulesets/java/p4c-oop.xml,rulesets/java/p4c-naming.xml -f text
```

## 国际化（i18n）

默认输出中文违规信息（读取 `messages.xml`），可通过系统属性切换为英文（`messages_en.xml`）：

```bash
-Dp4c.pmd.language=en
```

## Java 21 适配说明

- **`record` 类型**：豁免 POJO 默认值、包装类型字段、`toString()` 检查；类名仍受 UpperCamelCase 约束。
- **`switch` 表达式与箭头分支**：不强制要求 `default` 或 `break`（编译器已保证穷尽性与无穿透）。
- **虚拟线程**：`Thread.ofVirtual().start()` / `Thread.startVirtualThread()` 不视为违规的手动创建线程。
- **模式匹配**：`!(obj instanceof String s)` 等模式变量取反不视为多余取反运算符。
- **包装类比较**：仅当 `==` / `!=` 两侧均为包装类型（无自动拆箱）时告警；与 `null` 或基本类型比较不告警。
- **生成代码**：自动跳过标注 `@javax.annotation.Generated`、`@javax.annotation.processing.Generated` 或 `@lombok.Generated` 的类。
- **日期格式化**：同时支持检查 `SimpleDateFormat` 与 `DateTimeFormatter.ofPattern(...)` 中的大写 `YYYY` 误用。

## 构建与测试

```bash
mvn clean verify
```

测试框架基于 PMD 7 `SimpleAggregatorTst`（JUnit 5 动态测试），覆盖了原版的全部测试用例及 Java 21 语法边界用例。
