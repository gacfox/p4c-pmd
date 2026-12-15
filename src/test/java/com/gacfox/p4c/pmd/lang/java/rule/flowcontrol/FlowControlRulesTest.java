package com.gacfox.p4c.pmd.lang.java.rule.flowcontrol;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-flowcontrol rules.
 */
class FlowControlRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        addRule("rulesets/java/p4c-flowcontrol.xml", "SwitchStatementRule");
        addRule("rulesets/java/p4c-flowcontrol.xml", "NeedBraceRule");
        addRule("rulesets/java/p4c-flowcontrol.xml", "AvoidComplexConditionRule");
        addRule("rulesets/java/p4c-flowcontrol.xml", "AvoidNegationOperatorRule");
    }
}
