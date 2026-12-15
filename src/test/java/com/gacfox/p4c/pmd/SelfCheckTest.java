package com.gacfox.p4c.pmd;

import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.PmdAnalysis;
import net.sourceforge.pmd.reporting.Report;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Dogfooding: loads all 10 P4C rulesets and analyzes this project's own source code.
 * Violations are reported in the log without failing the build; ruleset/loading errors do fail.
 */
class SelfCheckTest {

    @Test
    void analyzeOwnSourcesWithAllRulesets() throws Exception {
        PMDConfiguration config = new PMDConfiguration();
        config.setDefaultLanguageVersion(net.sourceforge.pmd.lang.java.JavaLanguageModule.getInstance().getDefaultVersion());
        config.setInputPathList(Arrays.asList(Paths.get("src/main/java")));
        List<String> rulesets = Arrays.asList(
                "rulesets/java/p4c-comment.xml", "rulesets/java/p4c-concurrent.xml", "rulesets/java/p4c-constant.xml",
                "rulesets/java/p4c-exception.xml", "rulesets/java/p4c-flowcontrol.xml", "rulesets/java/p4c-naming.xml",
                "rulesets/java/p4c-oop.xml", "rulesets/java/p4c-orm.xml", "rulesets/java/p4c-other.xml",
                "rulesets/java/p4c-set.xml"
        );
        config.setRuleSets(rulesets);
        try (PmdAnalysis analysis = PmdAnalysis.create(config)) {
            analysis.files().addFileOrDirectory(Paths.get("src/main/java"));
            Report report = analysis.performAnalysisAndCollectReport();
            StringBuilder errors = new StringBuilder();
            for (Report.ProcessingError err : report.getProcessingErrors()) {
                errors.append(err.getFileId()).append(" -> ").append(err.getMsg()).append('\n');
                if (err.getError() != null) {
                    java.io.StringWriter sw = new java.io.StringWriter();
                    err.getError().printStackTrace(new java.io.PrintWriter(sw));
                    errors.append(sw).append('\n');
                }
            }
            assertTrue(report.getProcessingErrors().isEmpty(), "Analysis errors:\n" + errors);
            assertTrue(report.getConfigurationErrors().isEmpty(),
                    "Configuration errors: " + report.getConfigurationErrors());
            System.out.println("[P4C Self-Check] Analyzed own sources, violations reported: "
                    + report.getViolations().size());
        }
    }
}
