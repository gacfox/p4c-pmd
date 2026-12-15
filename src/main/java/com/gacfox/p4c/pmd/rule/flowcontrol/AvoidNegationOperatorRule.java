package com.gacfox.p4c.pmd.rule.flowcontrol;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTPatternExpression;
import net.sourceforge.pmd.lang.java.ast.ASTUnaryExpression;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;
import net.sourceforge.pmd.lang.java.ast.UnaryOp;

/**
 * Avoid negating relational or equality expressions where a positive form exists.
 * Negating instanceof / pattern expressions is a legitimate branch and is not flagged.
 */
public class AvoidNegationOperatorRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTUnaryExpression node, Object data) {
        if (node.getOperator() == UnaryOp.NEGATION) {
            ASTExpression operand = unwrapParentheses(node.getOperand());
            if (isComparisonOrEquality(operand) && !isInstanceOfCheck(operand)) {
                report(data, node, "java.flowcontrol.AvoidNegationOperatorRule.violation.msg");
            }
        }
        return super.visit(node, data);
    }

    private ASTExpression unwrapParentheses(ASTExpression expr) {
        ASTExpression current = expr;
        while (current.getParenthesisDepth() > 0 && current.getNumChildren() == 1) {
            current = (ASTExpression) current.getChild(0);
        }
        return current;
    }

    private boolean isComparisonOrEquality(ASTExpression expr) {
        if (!(expr instanceof ASTInfixExpression)) {
            return false;
        }
        BinaryOp op = ((ASTInfixExpression) expr).getOperator();
        return BinaryOp.EQUALITY_OPS.contains(op) || BinaryOp.COMPARISON_OPS.contains(op);
    }

    private boolean isInstanceOfCheck(ASTExpression expr) {
        if (expr instanceof ASTInfixExpression
            && ((ASTInfixExpression) expr).getOperator() == BinaryOp.INSTANCEOF) {
            return true;
        }
        return expr instanceof ASTPatternExpression
            || JavaAstUtils.descendantsAndSelf(expr, ASTPatternExpression.class).nonEmpty();
    }
}
