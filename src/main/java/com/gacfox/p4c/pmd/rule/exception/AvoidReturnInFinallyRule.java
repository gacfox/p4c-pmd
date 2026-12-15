package com.gacfox.p4c.pmd.rule.exception;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTFinallyClause;
import net.sourceforge.pmd.lang.java.ast.ASTReturnStatement;

/**
 * Never use return within a finally block.
 */
public class AvoidReturnInFinallyRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTReturnStatement node, Object data) {
        if (node.ancestors(ASTFinallyClause.class).nonEmpty()) {
            report(data, node, "java.exception.AvoidReturnInFinallyRule.violation.msg");
        }
        return super.visit(node, data);
    }
}
