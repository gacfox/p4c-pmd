package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTArrayType;
import net.sourceforge.pmd.lang.java.ast.ASTCastExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTPrimitiveType;

/**
 * Casting the result of no-arg toArray() to a typed array (e.g. (String[]) list.toArray()) throws ClassCastException.
 */
public class ClassCastExceptionWithToArrayRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTCastExpression node, Object data) {
        if (!(node.getCastType() instanceof ASTArrayType)) {
            return super.visit(node, data);
        }
        ASTArrayType arrayType = (ASTArrayType) node.getCastType();
        if (arrayType.getElementType() instanceof ASTPrimitiveType) {
            return super.visit(node, data);
        }
        boolean objectArray = JavaAstUtils.isType(arrayType.getElementType(), Object.class)
                || "Object".equals(arrayType.getElementType().getText().toString());
        if (objectArray && arrayType.getDimensions().getNumChildren() == 1) {
            return super.visit(node, data);
        }
        ASTMethodCall call = node.firstChild(ASTMethodCall.class);
        if (call != null && "toArray".equals(call.getMethodName()) && call.getArguments().isEmpty()) {
            report(data, call, "java.set.ClassCastExceptionWithToArrayRule.violation.msg", call.getText());
        }
        return super.visit(node, data);
    }
}
