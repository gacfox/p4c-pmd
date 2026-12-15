package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.QualifiableExpression;

/**
 * Modifying the origin list after calling subList() causes ConcurrentModificationException on the sublist.
 */
public class ConcurrentExceptionWithModifyOriginSubListRule extends AbstractP4cJavaRule {

    private static final Set<String> MODIFY_METHODS = new HashSet<>(Arrays.asList("add", "remove", "clear"));

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        for (ASTVariableDeclarator decl : node.descendants(ASTVariableDeclarator.class).toList()) {
            if (!(decl.getInitializer() instanceof ASTMethodCall)) {
                continue;
            }
            ASTMethodCall initCall = (ASTMethodCall) decl.getInitializer();
            if (!"subList".equals(initCall.getMethodName()) || !(initCall instanceof QualifiableExpression)) {
                continue;
            }
            net.sourceforge.pmd.lang.java.ast.ASTExpression qualifier = ((QualifiableExpression) initCall).getQualifier();
            ASTVariableId origin = JavaAstUtils.resolveVariable(qualifier);
            if (origin == null) {
                continue;
            }
            for (ASTMethodCall call : node.descendants(ASTMethodCall.class).toList()) {
                if (call.getBeginLine() > initCall.getBeginLine()
                    && MODIFY_METHODS.contains(call.getMethodName())
                    && call instanceof QualifiableExpression
                    && JavaAstUtils.isSameVariable(((QualifiableExpression) call).getQualifier(), origin)) {
                    report(data, call, "java.set.ConcurrentExceptionWithModifyOriginSubListRule.violation.msg",
                        origin.getName() + "." + call.getMethodName());
                }
            }
        }
        return super.visit(node, data);
    }
}
