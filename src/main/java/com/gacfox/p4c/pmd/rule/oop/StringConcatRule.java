package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.*;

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
        // Only flag true self-concatenation such as "s = s + x + \"...\""; "s = s.substring(..) + \"...\""
        // is a single transformation, not an accumulating concatenation.
        boolean selfConcat = node.getOperator() == AssignmentOp.ADD_ASSIGN || startsWithTarget(rhs, target);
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

    private boolean startsWithTarget(ASTExpression expr, ASTVariableId target) {
        ASTExpression left = expr;
        while (left instanceof ASTInfixExpression
                && ((ASTInfixExpression) left).getOperator() == BinaryOp.ADD) {
            left = ((ASTInfixExpression) left).getLeftOperand();
        }
        return JavaAstUtils.isSameVariable(left, target);
    }

    private boolean containsStringLiteral(ASTExpression expr) {
        return JavaAstUtils.descendantsAndSelf(expr, ASTStringLiteral.class).nonEmpty();
    }
}
