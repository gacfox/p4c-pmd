package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.List;
import java.util.concurrent.locks.Lock;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTExpressionStatement;
import net.sourceforge.pmd.lang.java.ast.ASTFinallyClause;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTTryStatement;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

/**
 * lock() / lockInterruptibly() must be immediately followed by try { ... } finally { lock.unlock(); }.
 */
public class LockShouldWithTryFinallyRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTBlock node, Object data) {
        List<ASTStatement> statements = node.toList();
        for (int i = 0; i < statements.size(); i++) {
            ASTMethodCall lockCall = extractCall(statements.get(i));
            if (!isLockCall(lockCall)) {
                continue;
            }
            ASTVariableId lockVar = JavaAstUtils.resolveVariable(JavaAstUtils.getQualifier(lockCall));
            ASTTryStatement tryStmt = i + 1 < statements.size()
                && statements.get(i + 1) instanceof ASTTryStatement
                ? (ASTTryStatement) statements.get(i + 1) : null;
            if (!hasUnlockInFinally(tryStmt, lockVar)) {
                report(data, lockCall, "java.concurrent.LockShouldWithTryFinallyRule.violation.msg",
                    lockVar == null ? "lock" : lockVar.getName() + "." + lockCall.getMethodName());
            }
        }
        return super.visit(node, data);
    }

    private ASTMethodCall extractCall(ASTStatement stmt) {
        if (stmt instanceof ASTExpressionStatement) {
            ASTExpressionStatement exprStmt = (ASTExpressionStatement) stmt;
            if (exprStmt.getNumChildren() == 1 && exprStmt.getChild(0) instanceof ASTMethodCall) {
                return (ASTMethodCall) exprStmt.getChild(0);
            }
        }
        return null;
    }

    private boolean isLockCall(ASTMethodCall call) {
        if (call == null || !("lock".equals(call.getMethodName()) || "lockInterruptibly".equals(call.getMethodName()))) {
            return false;
        }
        return JavaAstUtils.isSubtypeOf(JavaAstUtils.getQualifier(call), Lock.class)
            || JavaAstUtils.isType(call.getEnclosingType(), Object.class);
    }

    private boolean hasUnlockInFinally(ASTTryStatement tryStmt, ASTVariableId lockVar) {
        if (tryStmt == null || tryStmt.getFinallyClause() == null) {
            return false;
        }
        ASTFinallyClause finallyClause = tryStmt.getFinallyClause();
        for (ASTBlock block : finallyClause.children(ASTBlock.class).toList()) {
            for (ASTMethodCall call : block.descendants(ASTMethodCall.class).toList()) {
                if ("unlock".equals(call.getMethodName())
                    && JavaAstUtils.isSameVariable(JavaAstUtils.getQualifier(call), lockVar)) {
                    return true;
                }
            }
        }
        return false;
    }
}
