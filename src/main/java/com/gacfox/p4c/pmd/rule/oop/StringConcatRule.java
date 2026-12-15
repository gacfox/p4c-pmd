package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTAssignmentExpression;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTLoopStatement;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.AssignmentOp;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;

/**
 * Inside a loop, string concatenation against a variable declared outside the loop
 * (e.g. s = s + x or s += x) should use StringBuilder instead.
 */
public class StringConcatRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTAssignmentExpression node, Object data) {
        if (node.getOperator() != AssignmentOp.ASSIGN && node.getOperator() != AssignmentOp.ADD_ASSIGN) {
            return super.visit(node, data);
        }
        ASTVariableId target = JavaAstUtils.resolveVariable(node.getLeftOperand());
        if (target == null || !JavaAstUtils.isType(target, String.class)) {
            return super.visit(node, data);
        }
        ASTExpression rhs = node.getRightOperand();
        if (!(rhs instanceof ASTInfixExpression) || ((ASTInfixExpression) rhs).getOperator() != BinaryOp.ADD) {
            return super.visit(node, data);
        }
        boolean selfConcat = node.getOperator() == AssignmentOp.ADD_ASSIGN || containsVariable(rhs, target);
        if (selfConcat && containsStringLiteral(rhs)) {
            ASTLoopStatement loop = JavaAstUtils.firstAncestor(node, ASTLoopStatement.class);
            if (loop != null && !isDefinedInsideLoop(target, loop)) {
                report(data, rhs, "java.oop.StringConcatRule.rule.msg");
            }
        }
        return super.visit(node, data);
    }

    private boolean isDefinedInsideLoop(ASTVariableId var, ASTLoopStatement loop) {
        if (var.isForeachVariable() || var.isForLoopVariable() || var.isLocalVariable()) {
            ASTLoopStatement declLoop = JavaAstUtils.firstAncestor(var, ASTLoopStatement.class);
            return declLoop == loop;
        }
        return false;
    }

    private boolean containsVariable(ASTExpression expr, ASTVariableId target) {
        return JavaAstUtils.descendantsAndSelf(expr, net.sourceforge.pmd.lang.java.ast.ASTAssignableExpr.ASTNamedReferenceExpr.class)
            .any(n -> JavaAstUtils.isSameVariable(n, target));
    }

    private boolean containsStringLiteral(ASTExpression expr) {
        return JavaAstUtils.descendantsAndSelf(expr, ASTStringLiteral.class).nonEmpty();
    }
}
