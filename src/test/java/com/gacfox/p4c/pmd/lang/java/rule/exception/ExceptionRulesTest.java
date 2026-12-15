package com.gacfox.p4c.pmd.lang.java.rule.exception;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-exception rules.
 */
class ExceptionRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-exception.xml";
        addRule(rs, "MethodReturnWrapperTypeRule");
        addRule(rs, "AvoidReturnInFinallyRule");
        addRule(rs, "TransactionMustHaveRollbackRule");
    }
}
