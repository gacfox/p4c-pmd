package com.gacfox.p4c.pmd.lang.java.rule.set;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-set rules.
 */
class SetRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-set.xml";
        addRule(rs, "ClassCastExceptionWithToArrayRule");
        addRule(rs, "UnsupportedExceptionWithModifyAsListRule");
        addRule(rs, "ClassCastExceptionWithSubListToArrayListRule");
        addRule(rs, "ConcurrentExceptionWithModifyOriginSubListRule");
        addRule(rs, "DontModifyInForeachCircleRule");
        addRule(rs, "CollectionInitShouldAssignCapacityRule");
    }
}
