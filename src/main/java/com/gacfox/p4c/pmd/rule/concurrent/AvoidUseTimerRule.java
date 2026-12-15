package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;

import java.util.Timer;

/**
 * Prefer ScheduledExecutorService over java.util.Timer.
 */
public class AvoidUseTimerRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        if (JavaAstUtils.isType(node, Timer.class) || "Timer".equals(node.getTypeNode().getSimpleName())) {
            report(data, node, "java.concurrent.AvoidUseTimerRule.violation.msg");
        }
        return super.visit(node, data);
    }
}
