package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTTypeExpression;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;

/**
 * Thread pools should be created via ThreadPoolExecutor instead of Executors factory methods.
 */
public class ThreadPoolCreationRule extends AbstractP4cJavaRule {

    private static final Set<String> ALLOWED_METHODS = new HashSet<>(Arrays.asList(
            "newScheduledThreadPool", "newSingleThreadScheduledExecutor"
    ));

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        String name = node.getMethodName();
        if (!name.startsWith("new") || ALLOWED_METHODS.contains(name)) {
            return super.visit(node, data);
        }
        if (!isExecutorsCall(node)) {
            return super.visit(node, data);
        }
        report(data, node, "java.concurrent.ThreadPoolCreationRule.violation.msg");
        return super.visit(node, data);
    }

    private boolean isExecutorsCall(ASTMethodCall call) {
        if (call instanceof net.sourceforge.pmd.lang.java.ast.QualifiableExpression) {
            ASTExpression qualifier = ((net.sourceforge.pmd.lang.java.ast.QualifiableExpression) call).getQualifier();
            if (qualifier instanceof ASTTypeExpression) {
                String typeName = qualifier.getText().toString();
                if (Executors.class.getCanonicalName().equals(JavaAstUtils.canonicalName(JavaAstUtils.typeOf(qualifier)))
                        || Executors.class.getSimpleName().equals(typeName)
                        || Executors.class.getCanonicalName().equals(typeName)) {
                    return true;
                }
            }
        }
        if (call.getMethodType() != null && call.getMethodType().getSymbol() != null
                && !call.getMethodType().getSymbol().isUnresolved()) {
            String owner = JavaAstUtils.canonicalName(call.getMethodType().getDeclaringType());
            if (Executors.class.getCanonicalName().equals(owner)) {
                return true;
            }
        }
        String text = call.getText().toString();
        if (text.startsWith("Executors.") || text.startsWith("java.util.concurrent.Executors.")) {
            return true;
        }
        // Static import fallback
        return call.getQualifier() == null && call.getRoot().children(ASTImportDeclaration.class)
                .any(i -> i.isStatic() && ("java.util.concurrent.Executors." + call.getMethodName()).equals(i.getImportedName()));
    }
}
