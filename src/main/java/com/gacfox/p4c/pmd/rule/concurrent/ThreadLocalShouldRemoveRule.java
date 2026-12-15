package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.List;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTTypeBody;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

/**
 * ThreadLocal fields must call remove() at least once (unless initialized via withInitial or initialValue override).
 */
public class ThreadLocalShouldRemoveRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTCompilationUnit node, Object data) {
        List<ASTMethodCall> allCalls = node.descendants(ASTMethodCall.class).toList();
        for (ASTFieldDeclaration field : node.descendants(ASTFieldDeclaration.class).toList()) {
            if (!JavaAstUtils.isType(field.getTypeNode(), ThreadLocal.class)
                && !"ThreadLocal".equals(field.getTypeNode().getText().toString())) {
                continue;
            }
            if (hasInitialValue(field)) {
                continue;
            }
            for (ASTVariableId id : field.descendants(ASTVariableId.class).toList()) {
                boolean removed = allCalls.stream().anyMatch(call ->
                    "remove".equals(call.getMethodName())
                        && JavaAstUtils.isSameVariable(JavaAstUtils.getQualifier(call), id));
                if (!removed) {
                    report(data, field, "java.concurrent.ThreadLocalShouldRemoveRule.violation.msg", id.getName());
                }
            }
        }
        return data;
    }

    private boolean hasInitialValue(ASTFieldDeclaration field) {
        ASTVariableDeclarator decl = field.children(ASTVariableDeclarator.class).firstOpt().orElse(null);
        if (decl == null || decl.getInitializer() == null) {
            return false;
        }
        for (ASTMethodCall call : decl.getInitializer().descendantsOrSelf().filterIs(ASTMethodCall.class).toList()) {
            if ("withInitial".equals(call.getMethodName()) || "initialValue".equals(call.getMethodName())) {
                return true;
            }
        }
        return decl.getInitializer().descendants(ASTTypeBody.class).nonEmpty()
            || decl.getInitializer().descendants(net.sourceforge.pmd.lang.java.ast.ASTAnonymousClassDeclaration.class).nonEmpty();
    }
}
