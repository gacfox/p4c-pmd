package com.gacfox.p4c.pmd.lang.java.rule.oop;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-oop rules.
 */
class OopRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-oop.xml";
        addRule(rs, "EqualsAvoidNullRule");
        addRule(rs, "WrapperTypeEqualityRule");
        addRule(rs, "PojoMustUsePrimitiveFieldRule");
        addRule(rs, "PojoNoDefaultValueRule");
        addRule(rs, "PojoMustOverrideToStringRule");
        addRule(rs, "StringConcatRule");
        addRule(rs, "BigDecimalAvoidDoubleConstructorRule");
    }
}
