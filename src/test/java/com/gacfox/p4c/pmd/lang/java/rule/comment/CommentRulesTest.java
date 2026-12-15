package com.gacfox.p4c.pmd.lang.java.rule.comment;

import net.sourceforge.pmd.test.SimpleAggregatorTst;

/**
 * Tests for p4c-comment rules.
 */
class CommentRulesTest extends SimpleAggregatorTst {

    @Override
    protected void setUp() {
        String rs = "rulesets/java/p4c-comment.xml";
        addRule(rs, "CommentsMustBeJavadocFormatRule");
        addRule(rs, "AbstractMethodOrInterfaceMethodMustUseJavadocRule");
        addRule(rs, "ClassMustHaveAuthorRule");
        addRule(rs, "EnumConstantsMustHaveCommentRule");
        addRule(rs, "AvoidCommentBehindStatementRule");
        addRule(rs, "RemoveCommentedCodeRule");
    }
}
