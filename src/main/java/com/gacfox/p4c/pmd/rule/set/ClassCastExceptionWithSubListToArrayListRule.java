package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTCastExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;

import java.util.ArrayList;

/**
 * The result of subList() must not be cast to ArrayList (it is a RandomAccessSubList).
 */
public class ClassCastExceptionWithSubListToArrayListRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTCastExpression node, Object data) {
        boolean isArrayList = JavaAstUtils.isType(node.getCastType(), ArrayList.class)
                || (node.getCastType() instanceof net.sourceforge.pmd.lang.java.ast.ASTClassType
                && "ArrayList".equals(((net.sourceforge.pmd.lang.java.ast.ASTClassType) node.getCastType()).getSimpleName()));
        if (!isArrayList) {
            return super.visit(node, data);
        }
        ASTMethodCall call = node.firstChild(ASTMethodCall.class);
        if (call != null && "subList".equals(call.getMethodName())) {
            report(data, call, "java.set.ClassCastExceptionWithSubListToArrayListRule.violation.msg", call.getText());
        }
        return super.visit(node, data);
    }
}
