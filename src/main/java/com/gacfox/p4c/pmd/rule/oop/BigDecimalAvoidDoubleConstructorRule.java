package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;

import java.math.BigDecimal;

/**
 * Avoid new BigDecimal(double) / new BigDecimal(float) due to precision loss.
 */
public class BigDecimalAvoidDoubleConstructorRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        if (!isBigDecimal(node) || node.getArguments().getNumChildren() != 1) {
            return super.visit(node, data);
        }
        ASTExpression arg = node.getArguments().get(0);
        if (JavaAstUtils.isPrimitive(arg, JPrimitiveType.PrimitiveTypeKind.DOUBLE, JPrimitiveType.PrimitiveTypeKind.FLOAT)
                || JavaAstUtils.isType(arg, Double.class) || JavaAstUtils.isType(arg, Float.class)) {
            report(data, node, "java.oop.BigDecimalAvoidDoubleConstructorRule.violation.msg");
        }
        return super.visit(node, data);
    }

    private boolean isBigDecimal(ASTConstructorCall node) {
        return JavaAstUtils.isType(node, BigDecimal.class)
                || "BigDecimal".equals(node.getTypeNode().getSimpleName());
    }
}
