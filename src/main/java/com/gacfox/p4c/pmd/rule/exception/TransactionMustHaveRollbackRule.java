package com.gacfox.p4c.pmd.rule.exception;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotation;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMemberValuePair;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;

/**
 * Methods/classes annotated with @Transactional should specify rollbackFor (or readOnly / NOT_SUPPORTED),
 * or explicitly invoke rollback in the method body.
 */
public class TransactionMustHaveRollbackRule extends AbstractP4cJavaRule {

    private static final String KEY_PREFIX = "java.exception.TransactionMustHaveRollbackRule.violation.msg";
    private static final Set<String> SAFE_ATTRIBUTES = new HashSet<>(Arrays.asList(
        "rollbackFor", "rollbackForClassName", "noRollbackFor", "noRollbackForClassName", "readOnly", "propagation"
    ));

    @Override
    public Object visit(ASTAnnotation node, Object data) {
        if (!isTransactional(node)) {
            return super.visit(node, data);
        }
        if (hasSafeAttribute(node)) {
            return super.visit(node, data);
        }
        net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration type = node.getEnclosingType();
        if (type instanceof ASTClassDeclaration && node.getParent().getParent() == type) {
            report(data, node, KEY_PREFIX + ".simple");
            return super.visit(node, data);
        }
        ASTMethodDeclaration method = JavaAstUtils.firstAncestor(node, ASTMethodDeclaration.class);
        if (method != null && node.getParent().getParent() == method) {
            boolean manualRollback = method.getBody() != null
                && method.getBody().descendants(ASTMethodCall.class).any(c -> "rollback".equals(c.getMethodName()));
            if (!manualRollback) {
                report(data, method, KEY_PREFIX, method.getName());
            }
        }
        return super.visit(node, data);
    }

    private boolean isTransactional(ASTAnnotation node) {
        String canonical = JavaAstUtils.canonicalName(JavaAstUtils.typeOf(node));
        if ("org.springframework.transaction.annotation.Transactional".equals(canonical)
            || "jakarta.transaction.Transactional".equals(canonical)) {
            return true;
        }
        return "Transactional".equals(node.getSimpleName())
            && node.getRoot().children(net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration.class)
                .any(i -> "org.springframework.transaction.annotation.Transactional".equals(i.getImportedName())
                    || "org.springframework.transaction.annotation.*".equals(i.getImportedName()));
    }

    private boolean hasSafeAttribute(ASTAnnotation node) {
        for (ASTMemberValuePair pair : node.getMembers()) {
            if (SAFE_ATTRIBUTES.contains(pair.getName())) {
                if ("noRollbackFor".equals(pair.getName()) || "noRollbackForClassName".equals(pair.getName())) {
                    continue;
                }
                return true;
            }
        }
        return false;
    }
}
