package com.gacfox.p4c.pmd.lang.java.rule.naming;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-naming rules.
 */
class NamingRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-naming.xml";
        addRule(rs, "ClassNamingShouldBeCamelRule");
        addRule(rs, "AbstractClassShouldStartWithAbstractNamingRule");
        addRule(rs, "ExceptionClassShouldEndWithExceptionRule");
        addRule(rs, "TestClassShouldEndWithTestNamingRule");
        addRule(rs, "LowerCamelCaseVariableNamingRule");
        addRule(rs, "AvoidStartWithDollarAndUnderLineNamingRule");
        addRule(rs, "ConstantFieldShouldBeUpperCaseRule");
        addRule(rs, "ServiceOrDaoClassShouldEndWithImplRule");
        addRule(rs, "PackageNamingRule");
        addRule(rs, "BooleanPropertyShouldNotStartWithIsRule");
        addRule(rs, "ArrayNamingShouldHaveBracketRule");
    }
}
