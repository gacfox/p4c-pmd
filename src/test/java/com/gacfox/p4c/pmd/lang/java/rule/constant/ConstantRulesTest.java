package com.gacfox.p4c.pmd.lang.java.rule.constant;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-constant rules.
 */
class ConstantRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        addRule("rulesets/java/p4c-constant.xml", "UpperEllRule");
        addRule("rulesets/java/p4c-constant.xml", "UndefineMagicConstantRule");
    }
}
