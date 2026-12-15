package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;

import java.util.Timer;

/**
 * Prefer ScheduledExecutorService over java.util.Timer.
 */
public class AvoidUseTimerRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        if (isTimer(node)) {
            report(data, node, "java.concurrent.AvoidUseTimerRule.violation.msg");
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTVariableDeclarator node, Object data) {
        // Flag Timer-typed variables that are not initialized by a Timer constructor
        // (the constructor call itself is reported above).
        if (JavaAstUtils.isType(node.getVarId(), Timer.class)) {
            ASTExpression initializer = node.getInitializer();
            if (!(initializer instanceof ASTConstructorCall && isTimer((ASTConstructorCall) initializer))) {
                report(data, node, "java.concurrent.AvoidUseTimerRule.violation.msg");
            }
        }
        return super.visit(node, data);
    }

    private boolean isTimer(ASTConstructorCall node) {
        return JavaAstUtils.isType(node, Timer.class) || "Timer".equals(node.getTypeNode().getSimpleName());
    }
}
