package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.*;

import java.util.List;
import java.util.Random;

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
            if ("random".equals(call.getMethodName()) && isMathQualifier(call)) {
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

    private boolean isMathQualifier(ASTMethodCall call) {
        ASTExpression qualifier = JavaAstUtils.getQualifier(call);
        if (qualifier == null) {
            return false;
        }
        if (JavaAstUtils.isType(qualifier, Math.class)) {
            return true;
        }
        // Fallback for sources without a resolvable java.lang.Math symbol.
        String text = qualifier.getText().toString();
        return "Math".equals(text) || "java.lang.Math".equals(text);
    }
}
