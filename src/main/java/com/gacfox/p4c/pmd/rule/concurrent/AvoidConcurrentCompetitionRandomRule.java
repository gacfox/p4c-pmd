package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.List;
import java.util.Random;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * Avoid sharing Random instances across threads in Thread subclasses, and avoid Math.random() in Thread methods.
 */
public class AvoidConcurrentCompetitionRandomRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (!JavaAstUtils.isSubtypeOf(node, Thread.class)) {
            return super.visit(node, data);
        }
        List<ASTMethodCall> calls = node.descendants(ASTMethodCall.class).toList();
        for (ASTMethodCall call : calls) {
            if (JavaAstUtils.firstAncestor(call, ASTFieldDeclaration.class) != null) {
                continue;
            }
            if ("random".equals(call.getMethodName()) && JavaAstUtils.getQualifier(call) != null
                && "Math".equals(JavaAstUtils.getQualifier(call).getText().toString())) {
                report(data, call, "java.concurrent.AvoidConcurrentCompetitionRandomRule.violation.msg.math.random");
            }
        }
        for (ASTFieldDeclaration field : node.getDeclarations(ASTFieldDeclaration.class).toList()) {
            if (!field.hasModifiers(JModifier.STATIC) || !JavaAstUtils.isType(field.getTypeNode(), Random.class)) {
                continue;
            }
            for (ASTVariableId id : field.descendants(ASTVariableId.class).toList()) {
                for (ASTMethodCall call : calls) {
                    if (JavaAstUtils.firstAncestor(call, ASTFieldDeclaration.class) == null
                        && JavaAstUtils.isSameVariable(JavaAstUtils.getQualifier(call), id)) {
                        report(data, call, "java.concurrent.AvoidConcurrentCompetitionRandomRule.violation.msg.random",
                            id.getName() + "." + call.getMethodName());
                    }
                }
            }
        }
        return super.visit(node, data);
    }
}
