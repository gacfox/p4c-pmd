package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTTryStatement;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

import java.util.concurrent.CountDownLatch;

/**
 * CountDownLatch.countDown() should be placed in the finally block of a try statement.
 */
public class CountDownShouldInFinallyRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTTryStatement node, Object data) {
        ASTBlock body = node.getBody();
        if (body != null) {
            for (ASTMethodCall call : body.children().filterIs(ASTMethodCall.class).toList()) {
                checkCall(call, data);
            }
            for (net.sourceforge.pmd.lang.java.ast.ASTExpressionStatement exprStmt :
                    body.children(net.sourceforge.pmd.lang.java.ast.ASTExpressionStatement.class).toList()) {
                exprStmt.children(ASTMethodCall.class).forEach(c -> checkCall(c, data));
            }
        }
        return super.visit(node, data);
    }

    private void checkCall(ASTMethodCall call, Object data) {
        if (!"countDown".equals(call.getMethodName())) {
            return;
        }
        ASTVariableId target = JavaAstUtils.resolveVariable(JavaAstUtils.getQualifier(call));
        if (target != null && JavaAstUtils.isType(target, CountDownLatch.class)) {
            report(data, call, "java.concurrent.CountDownShouldInFinallyRule.violation.msg",
                    target.getName() + "." + call.getMethodName());
        }
    }
}
