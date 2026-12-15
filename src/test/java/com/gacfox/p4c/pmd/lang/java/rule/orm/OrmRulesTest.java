package com.gacfox.p4c.pmd.lang.java.rule.orm;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-orm rules.
 */
class OrmRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        addRule("rulesets/java/p4c-orm.xml", "IbatisMethodQueryForListRule");
    }
}
