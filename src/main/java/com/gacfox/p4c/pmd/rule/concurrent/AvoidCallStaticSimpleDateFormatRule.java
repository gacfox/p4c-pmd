package com.gacfox.p4c.pmd.rule.concurrent;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Set;
import java.util.Stack;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTSynchronizedStatement;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * SimpleDateFormat is not thread-safe; calls to .format() on static/shared instances
 * must be guarded by synchronized blocks/methods or explicit Lock try-finally.
 */
public class AvoidCallStaticSimpleDateFormatRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        if (node.hasModifiers(JModifier.SYNCHRONIZED) || node.getBody() == null) {
            return super.visit(node, data);
        }
        Set<ASTVariableId> sharedFormatters = findSharedFormatters(node);
        if (sharedFormatters.isEmpty()) {
            return super.visit(node, data);
        }
        Stack<ASTExpression> heldLocks = new Stack<>();
        scanStatements(node.getBody(), heldLocks, sharedFormatters, data);
        return super.visit(node, data);
    }

    private Set<ASTVariableId> findSharedFormatters(ASTMethodDeclaration method) {
        Set<ASTVariableId> fields = new HashSet<>();
        for (ASTFieldDeclaration field : method.getEnclosingType().descendants(ASTFieldDeclaration.class).toList()) {
            if (field.hasModifiers(JModifier.STATIC)
                && JavaAstUtils.isType(field.getTypeNode(), SimpleDateFormat.class)) {
                field.descendants(ASTVariableId.class).forEach(fields::add);
            }
        }
        for (ASTVariableDeclarator decl : method.descendants(ASTVariableDeclarator.class).toList()) {
            if (JavaAstUtils.isType(decl.getVarId(), SimpleDateFormat.class)) {
                fields.remove(decl.getVarId());
            }
        }
        return fields;
    }

    private void scanStatements(ASTBlock block, Stack<ASTExpression> locks, Set<ASTVariableId> formatters, Object data) {
        for (ASTStatement stmt : block) {
            if (stmt instanceof ASTSynchronizedStatement) {
                continue;
            }
            for (ASTMethodCall call : stmt.descendants(ASTMethodCall.class).toList()) {
                if ("lock".equals(call.getMethodName()) || "lockInterruptibly".equals(call.getMethodName())) {
                    ASTExpression qualifier = JavaAstUtils.getQualifier(call);
                    if (qualifier != null) {
                        locks.push(qualifier);
                    }
                } else if ("unlock".equals(call.getMethodName())) {
                    ASTExpression qualifier = JavaAstUtils.getQualifier(call);
                    while (!locks.isEmpty()) {
                        ASTExpression popped = locks.pop();
                        if (JavaAstUtils.isSameVariable(popped, qualifier)) {
                            break;
                        }
                    }
                } else if ("format".equals(call.getMethodName()) && locks.isEmpty()) {
                    ASTVariableId target = JavaAstUtils.resolveVariable(JavaAstUtils.getQualifier(call));
                    if (target != null && formatters.contains(target)) {
                        report(data, call, "java.concurrent.AvoidCallStaticSimpleDateFormatRule.violation.msg",
                            target.getName() + "." + call.getMethodName());
                    }
                }
            }
        }
    }
}
