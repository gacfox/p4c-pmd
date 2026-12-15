package com.gacfox.p4c.pmd.rule.flowcontrol;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConditionalExpression;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTIfStatement;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;

/**
 * Avoid complex boolean expressions in if conditions and ternary conditions.
 */
public class AvoidComplexConditionRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTIfStatement node, Object data) {
        checkCondition(node.getCondition(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTConditionalExpression node, Object data) {
        checkCondition(node.getCondition(), data);
        return super.visit(node, data);
    }

    private void checkCondition(ASTExpression condition, Object data) {
        if (condition == null) {
            return;
        }
        // Flag mixed logical expressions (&& combined with ||), matching the original p3c semantics
        // where chained same-precedence operators (a && b && c) are not flagged.
        boolean hasAnd = false;
        boolean hasOr = false;
        for (ASTInfixExpression expr : JavaAstUtils.descendantsAndSelf(condition, ASTInfixExpression.class)) {
            if (expr.getOperator() == BinaryOp.CONDITIONAL_AND) {
                hasAnd = true;
            } else if (expr.getOperator() == BinaryOp.CONDITIONAL_OR) {
                hasOr = true;
            }
        }
        if (hasAnd && hasOr) {
            report(data, condition, "java.flowcontrol.AvoidComplexConditionRule.violation.msg");
        }
    }
}
