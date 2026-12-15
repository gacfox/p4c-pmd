package com.gacfox.p4c.pmd.lang.java.rule.other;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-other rules.
 */
class OtherRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-other.xml";
        addRule(rs, "AvoidPatternCompileInMethodRule");
        addRule(rs, "AvoidApacheBeanUtilsCopyRule");
        addRule(rs, "AvoidNewDateGetTimeRule");
        addRule(rs, "AvoidMissUseOfMathRandomRule");
        addRule(rs, "MethodTooLongRule");
        addRule(rs, "UseRightCaseForDateFormatRule");
        addRule(rs, "AvoidDoubleOrFloatEqualCompareRule");
    }
}
