package com.gacfox.p4c.pmd.lang.java.rule.concurrent;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-concurrent rules.
 */
class ConcurrentRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-concurrent.xml";
        addRule(rs, "ThreadPoolCreationRule");
        addRule(rs, "AvoidUseTimerRule");
        addRule(rs, "AvoidManuallyCreateThreadRule");
        addRule(rs, "ThreadShouldSetNameRule");
        addRule(rs, "AvoidCallStaticSimpleDateFormatRule");
        addRule(rs, "ThreadLocalShouldRemoveRule");
        addRule(rs, "AvoidConcurrentCompetitionRandomRule");
        addRule(rs, "CountDownShouldInFinallyRule");
        addRule(rs, "LockShouldWithTryFinallyRule");
    }
}
