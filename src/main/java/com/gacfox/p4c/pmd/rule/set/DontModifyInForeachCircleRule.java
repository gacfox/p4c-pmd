package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTForeachStatement;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.QualifiableExpression;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Do not add/remove/clear a collection while iterating over it with foreach.
 */
public class DontModifyInForeachCircleRule extends AbstractP4cJavaRule {

    private static final Set<String> MODIFY_METHODS = new HashSet<>(Arrays.asList("add", "remove", "clear"));

    @Override
    public Object visit(ASTForeachStatement node, Object data) {
        ASTVariableId iterable = JavaAstUtils.resolveVariable(node.getIterableExpr());
        if (iterable == null) {
            return super.visit(node, data);
        }
        for (ASTMethodCall call : node.descendants(ASTMethodCall.class).toList()) {
            if (MODIFY_METHODS.contains(call.getMethodName())
                    && call instanceof QualifiableExpression
                    && JavaAstUtils.isSameVariable(((QualifiableExpression) call).getQualifier(), iterable)) {
                report(data, call, "java.set.DontModifyInForeachCircleRule.violation.msg",
                        iterable.getName() + "." + call.getMethodName());
            }
        }
        return super.visit(node, data);
    }
}
