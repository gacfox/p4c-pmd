package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;

/**
 * Primitive float/double values must not be compared directly with == / !=.
 */
public class AvoidDoubleOrFloatEqualCompareRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTInfixExpression node, Object data) {
        if (node.getOperator() != BinaryOp.EQ && node.getOperator() != BinaryOp.NE) {
            return super.visit(node, data);
        }
        if (isFloatingPoint(node.getLeftOperand()) && isFloatingPoint(node.getRightOperand())) {
            report(data, node, "java.other.AvoidDoubleOrFloatEqualCompareRule.rule.msg");
        }
        return super.visit(node, data);
    }

    private boolean isFloatingPoint(net.sourceforge.pmd.lang.java.ast.ASTExpression expr) {
        return JavaAstUtils.isPrimitive(expr, JPrimitiveType.PrimitiveTypeKind.FLOAT, JPrimitiveType.PrimitiveTypeKind.DOUBLE);
    }
}
