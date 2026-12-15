package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTNullLiteral;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;

/**
 * Wrapper class instances must be compared using equals() instead of == / !=.
 * Comparisons involving null or a primitive operand (auto-unboxing) are safe.
 */
public class WrapperTypeEqualityRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTInfixExpression node, Object data) {
        BinaryOp op = node.getOperator();
        if (op != BinaryOp.EQ && op != BinaryOp.NE) {
            return super.visit(node, data);
        }
        ASTExpression left = node.getLeftOperand();
        ASTExpression right = node.getRightOperand();
        if (left instanceof ASTNullLiteral || right instanceof ASTNullLiteral) {
            return super.visit(node, data);
        }
        if (JavaAstUtils.isBoxedPrimitive(left) && JavaAstUtils.isBoxedPrimitive(right)) {
            report(data, node, "java.oop.WrapperTypeEqualityRule.violation.msg");
        }
        return super.visit(node, data);
    }
}
