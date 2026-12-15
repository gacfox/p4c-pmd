package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTLambdaExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;

import java.util.concurrent.*;

/**
 * Thread pools should be constructed with a custom ThreadFactory to name threads meaningfully.
 */
public class ThreadShouldSetNameRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        int arity = node.getArguments().getNumChildren();
        String simpleName = node.getTypeNode().getSimpleName();
        if (!"ThreadPoolExecutor".equals(simpleName) && !"ScheduledThreadPoolExecutor".equals(simpleName)
                && !JavaAstUtils.isSubtypeOf(node, ExecutorService.class)) {
            return super.visit(node, data);
        }
        if ("ThreadPoolExecutor".equals(simpleName) || JavaAstUtils.isType(node, ThreadPoolExecutor.class)) {
            if (arity >= 7) {
                return super.visit(node, data);
            }
            if (arity < 6 || !isValidThreadFactory(node.getArguments().get(5))) {
                report(data, node, "java.concurrent.ThreadShouldSetNameRule.violation.msg.ThreadPoolExecutor");
            }
        } else if ("ScheduledThreadPoolExecutor".equals(simpleName)
                || JavaAstUtils.isType(node, ScheduledThreadPoolExecutor.class)) {
            if (arity < 2 || !isValidThreadFactory(node.getArguments().get(1))) {
                report(data, node, "java.concurrent.ThreadShouldSetNameRule.violation.msg.ScheduledThreadPoolExecutor");
            }
        }
        return super.visit(node, data);
    }

    private boolean isValidThreadFactory(ASTExpression arg) {
        if (arg instanceof ASTLambdaExpression) {
            return ((ASTLambdaExpression) arg).getArity() == 1;
        }
        String text = arg.getText().toString();
        // Executors-provided factories (defaultThreadFactory, privilegedThreadFactory, ...)
        // do not produce meaningfully named threads.
        if (text.contains("Executors.") || text.contains("defaultThreadFactory")) {
            return false;
        }
        if (JavaAstUtils.isSubtypeOf(arg, RejectedExecutionHandler.class)) {
            return false;
        }
        if (JavaAstUtils.isSubtypeOf(arg, ThreadFactory.class)) {
            return true;
        }
        return !text.contains("Executors.new");
    }
}
