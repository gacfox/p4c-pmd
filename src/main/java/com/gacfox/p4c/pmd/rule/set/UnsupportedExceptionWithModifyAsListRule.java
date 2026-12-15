package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Lists created via Arrays.asList() / List.of() are fixed-size; calling add/remove/clear throws UnsupportedOperationException.
 */
public class UnsupportedExceptionWithModifyAsListRule extends AbstractP4cJavaRule {

    private static final Set<String> MODIFY_METHODS = new HashSet<>(Arrays.asList("add", "remove", "clear"));

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        for (ASTVariableDeclarator decl : node.descendants(ASTVariableDeclarator.class).toList()) {
            ASTVariableId var = decl.getVarId();
            if (!(decl.getInitializer() instanceof ASTMethodCall)) {
                continue;
            }
            ASTMethodCall initCall = (ASTMethodCall) decl.getInitializer();
            if (!isFixedSizeListFactory(initCall)) {
                continue;
            }
            for (ASTMethodCall call : node.descendants(ASTMethodCall.class).toList()) {
                if (call.getBeginLine() >= initCall.getBeginLine()
                        && MODIFY_METHODS.contains(call.getMethodName())
                        && call instanceof QualifiableExpression
                        && JavaAstUtils.isSameVariable(((QualifiableExpression) call).getQualifier(), var)) {
                    report(data, call, "java.set.UnsupportedExceptionWithModifyAsListRule.violation.msg",
                            var.getName() + "." + call.getMethodName());
                }
            }
        }
        return super.visit(node, data);
    }

    private boolean isFixedSizeListFactory(ASTMethodCall call) {
        if (!(call instanceof QualifiableExpression)) {
            return false;
        }
        String method = call.getMethodName();
        net.sourceforge.pmd.lang.java.ast.ASTExpression qualifier = ((QualifiableExpression) call).getQualifier();
        String canonical = qualifier == null ? null
                : JavaAstUtils.canonicalName(JavaAstUtils.typeOf(qualifier));
        if ("asList".equals(method)) {
            if (qualifier != null && ("Arrays".equals(qualifier.getText().toString())
                    || "java.util.Arrays".equals(canonical))) {
                return true;
            }
            // Static import: Arrays.asList(...)
            String owner = call.getMethodType() == null ? null
                    : JavaAstUtils.canonicalName(call.getMethodType().getDeclaringType());
            return "java.util.Arrays".equals(owner);
        }
        if ("java.util.List".equals(canonical) && "of".equals(method)) {
            return true;
        }
        return "java.util.Collections".equals(canonical)
                && ("singletonList".equals(method) || "unmodifiableList".equals(method));
    }
}
