package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTCastExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTNumericLiteral;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;

/**
 * Do not scale Math.random() by 10^n and cast to int/long; use Random.nextInt/nextLong instead.
 */
public class AvoidMissUseOfMathRandomRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTCastExpression node, Object data) {
        if (!JavaAstUtils.isPrimitive(node.getCastType(), JPrimitiveType.PrimitiveTypeKind.INT, JPrimitiveType.PrimitiveTypeKind.LONG)) {
            return super.visit(node, data);
        }
        if (JavaAstUtils.descendantsAndSelf(node.getOperand(), ASTInfixExpression.class).any(infix -> {
            if (infix.getOperator() != BinaryOp.MUL) {
                return false;
            }
            boolean hasRandom = JavaAstUtils.descendantsAndSelf(infix, ASTMethodCall.class).any(call ->
                "random".equals(call.getMethodName()) && JavaAstUtils.getQualifier(call) != null
                    && "Math".equals(JavaAstUtils.getQualifier(call).getText().toString()));
            boolean hasNumber = JavaAstUtils.descendantsAndSelf(infix, ASTNumericLiteral.class).nonEmpty();
            return hasRandom && hasNumber;
        })) {
            report(data, node, "java.other.AvoidMissUseOfMathRandomRule.rule.msg");
        }
        return super.visit(node, data);
    }
}
