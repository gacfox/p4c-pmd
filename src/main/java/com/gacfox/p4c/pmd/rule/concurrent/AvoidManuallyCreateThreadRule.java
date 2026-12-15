package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.concurrent.ThreadFactory;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTInitializer;
import net.sourceforge.pmd.lang.java.ast.ASTLambdaExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * Threads should be provided by thread pools rather than created explicitly via new Thread().
 * Exemptions: ThreadFactory.newThread, ThreadFactory lambdas, shutdown hooks, static initializers.
 * Note: Java 21 virtual threads (Thread.ofVirtual().start()) are not explicit Thread allocations.
 */
public class AvoidManuallyCreateThreadRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        if (!JavaAstUtils.isType(node, Thread.class) && !"Thread".equals(node.getTypeNode().getSimpleName())) {
            return super.visit(node, data);
        }
        if (isAllowedContext(node)) {
            return super.visit(node, data);
        }
        report(data, node, "java.concurrent.AvoidManuallyCreateThreadRule.violation.msg");
        return super.visit(node, data);
    }

    private boolean isAllowedContext(ASTConstructorCall node) {
        if (JavaAstUtils.firstAncestor(node, ASTLambdaExpression.class) != null) {
            return true;
        }
        ASTInitializer initializer = JavaAstUtils.firstAncestor(node, ASTInitializer.class);
        if (initializer != null && initializer.isStatic()) {
            return true;
        }
        for (ASTMethodCall call : node.ancestors(ASTMethodCall.class).toList()) {
            if ("addShutdownHook".equals(call.getMethodName())
                && call.getText().toString().startsWith("Runtime.getRuntime()")) {
                return true;
            }
        }
        ASTMethodDeclaration method = JavaAstUtils.firstAncestor(node, ASTMethodDeclaration.class);
        if (method != null && isThreadFactoryMethod(method)) {
            return true;
        }
        // Inside an anonymous ThreadFactory.newThread() implementation
        for (ASTMethodDeclaration m : node.ancestors(ASTMethodDeclaration.class).toList()) {
            if ("newThread".equals(m.getName()) && m.getArity() == 1
                && JavaAstUtils.isType(m.getFormalParameters().get(0).getTypeNode(), Runnable.class)) {
                return true;
            }
        }
        return false;
    }

    private boolean isThreadFactoryMethod(ASTMethodDeclaration method) {
        if ("newThread".equals(method.getName()) && method.getArity() == 1
            && JavaAstUtils.isType(method.getResultTypeNode(), Thread.class)
            && JavaAstUtils.isType(method.getFormalParameters().get(0).getTypeNode(), Runnable.class)) {
            return true;
        }
        net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration enclosing = method.getEnclosingType();
        if (enclosing != null && (method.hasModifiers(JModifier.PRIVATE) || method.hasModifiers(JModifier.PROTECTED))) {
            for (net.sourceforge.pmd.lang.java.ast.ASTClassType itf : enclosing.getSuperInterfaceTypeNodes().toList()) {
                if (JavaAstUtils.isType(itf, ThreadFactory.class) || "ThreadFactory".equals(itf.getSimpleName())) {
                    return true;
                }
            }
        }
        return false;
    }
}
