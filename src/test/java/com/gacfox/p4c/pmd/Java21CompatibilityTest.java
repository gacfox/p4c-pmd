package com.gacfox.p4c.pmd;

import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.PmdAnalysis;
import net.sourceforge.pmd.lang.document.FileId;
import net.sourceforge.pmd.lang.document.TextFile;
import net.sourceforge.pmd.lang.java.JavaLanguageModule;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies that P4C rules handle Java 21 language features without false positives.
 */
class Java21CompatibilityTest {

    private int runRule(String ruleset, String ruleName, String source) {
        PMDConfiguration config = new PMDConfiguration();
        config.setDefaultLanguageVersion(JavaLanguageModule.getInstance().getVersion("21"));
        config.setRuleSets(Collections.singletonList(ruleset));
        try (PmdAnalysis analysis = PmdAnalysis.create(config)) {
            TextFile file = TextFile.forCharSeq(source, FileId.fromPathLikeString("Sample.java"),
                    JavaLanguageModule.getInstance().getVersion("21"));
            analysis.files().addFile(file);
            return (int) analysis.performAnalysisAndCollectReport().getViolations().stream()
                    .filter(v -> ruleName.equals(v.getRule().getName())).count();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void switchExpressionsAndPatternMatchingNotFlagged() {
        String code = "public class SwitchDemo {\n"
                + "    public int eval(Object obj) {\n"
                + "        int x = switch (obj) {\n"
                + "            case Integer i when i > 0 -> 1;\n"
                + "            case String s -> 2;\n"
                + "            default -> 0;\n"
                + "        };\n"
                + "        switch (x) {\n"
                + "            case 1 -> System.out.println(\"one\");\n"
                + "            default -> System.out.println(\"other\");\n"
                + "        }\n"
                + "        return x;\n"
                + "    }\n"
                + "}\n";
        assertEquals(0, runRule("rulesets/java/p4c-flowcontrol.xml", "SwitchStatementRule", code));
    }

    @Test
    void recordsAreExemptFromPojoRules() {
        String code = "public record UserDTO(String name, int age) {\n}\n";
        String rs = "rulesets/java/p4c-oop.xml";
        assertEquals(0, runRule(rs, "PojoMustUsePrimitiveFieldRule", code));
        assertEquals(0, runRule(rs, "PojoNoDefaultValueRule", code));
        assertEquals(0, runRule(rs, "PojoMustOverrideToStringRule", code));
        assertEquals(0, runRule("rulesets/java/p4c-naming.xml", "ClassNamingShouldBeCamelRule", code));
    }

    @Test
    void wrapperComparisonWithPrimitiveOrNullIsSafe() {
        String code = "public class BoxDemo {\n"
                + "    public boolean check(Integer a, Integer b, int prim) {\n"
                + "        if (a == null) return true;\n"
                + "        if (a == prim) return true;\n"
                + "        return a == b;\n"
                + "    }\n"
                + "}\n";
        assertEquals(1, runRule("rulesets/java/p4c-oop.xml", "WrapperTypeEqualityRule", code));
    }

    @Test
    void negatedPatternMatchingNotFlagged() {
        String code = "public class PatternDemo {\n"
                + "    public String format(Object obj) {\n"
                + "        if (!(obj instanceof String s)) {\n"
                + "            return \"not string\";\n"
                + "        }\n"
                + "        return s;\n"
                + "    }\n"
                + "}\n";
        assertEquals(0, runRule("rulesets/java/p4c-flowcontrol.xml", "AvoidNegationOperatorRule", code));
    }

    @Test
    void virtualThreadsNotFlaggedAsManualThreadCreation() {
        String code = "public class VirtualThreadDemo {\n"
                + "    public void start() {\n"
                + "        Thread.ofVirtual().name(\"worker-1\").start(() -> System.out.println(\"hello\"));\n"
                + "        Thread.startVirtualThread(() -> System.out.println(\"world\"));\n"
                + "    }\n"
                + "}\n";
        String rs = "rulesets/java/p4c-concurrent.xml";
        assertEquals(0, runRule(rs, "AvoidManuallyCreateThreadRule", code));
        assertEquals(0, runRule(rs, "ThreadShouldSetNameRule", code));
    }

    @Test
    void dateTimeFormatterYearCaseChecked() {
        String code = "import java.time.format.DateTimeFormatter;\n"
                + "public class FormatterDemo {\n"
                + "    public void check() {\n"
                + "        DateTimeFormatter bad = DateTimeFormatter.ofPattern(\"YYYY-MM-dd\");\n"
                + "        DateTimeFormatter good = DateTimeFormatter.ofPattern(\"yyyy-MM-dd\");\n"
                + "    }\n"
                + "}\n";
        assertEquals(1, runRule("rulesets/java/p4c-other.xml", "UseRightCaseForDateFormatRule", code));
    }

    @Test
    void immutableListOfModificationFlagged() {
        String code = "import java.util.List;\n"
                + "public class ListDemo {\n"
                + "    public void check() {\n"
                + "        List<String> list = List.of(\"a\", \"b\");\n"
                + "        list.add(\"c\");\n"
                + "    }\n"
                + "}\n";
        assertEquals(1, runRule("rulesets/java/p4c-set.xml", "UnsupportedExceptionWithModifyAsListRule", code));
    }

    @Test
    void jakartaGeneratedCodeSkipped() {
        String code = "import javax.annotation.processing.Generated;\n"
                + "@Generated(\"mapstruct\")\n"
                + "public class UserMapperImpl {\n"
                + "    public String bad_name() { return null; }\n"
                + "}\n";
        assertEquals(0, runRule("rulesets/java/p4c-naming.xml", "LowerCamelCaseVariableNamingRule", code));
    }

    @Test
    void textBlockConcatenationHandled() {
        String code = "public class TextBlockDemo {\n"
                + "    public String build(String[] tags) {\n"
                + "        String result = \"\";\n"
                + "        for (String tag : tags) {\n"
                + "            result = result + \"\"\"\n"
                + "                <item>\"\"\" + tag;\n"
                + "        }\n"
                + "        return result;\n"
                + "    }\n"
                + "}\n";
        assertEquals(1, runRule("rulesets/java/p4c-oop.xml", "StringConcatRule", code));
    }
}
