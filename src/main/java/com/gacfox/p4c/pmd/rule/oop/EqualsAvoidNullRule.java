package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTInfixExpression;
import net.sourceforge.pmd.lang.java.ast.ASTLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTNullLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.BinaryOp;
import net.sourceforge.pmd.lang.java.ast.QualifiableExpression;

/**
 * equals() should be called on constants or non-null objects, not on variables that may be null.
 */
public class EqualsAvoidNullRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if (!"equals".equals(node.getMethodName()) || !(node instanceof QualifiableExpression)) {
            return super.visit(node, data);
        }
        ASTExpression caller = ((QualifiableExpression) node).getQualifier();
        if (caller == null || caller instanceof ASTLiteral) {
            return super.visit(node, data);
        }
        if (JavaAstUtils.isConstantReference(caller)) {
            return super.visit(node, data);
        }
        if (node.getArguments().getNumChildren() != 1) {
            return super.visit(node, data);
        }
        ASTExpression arg = node.getArguments().get(0);
        boolean argIsSafe = arg instanceof ASTStringLiteral || JavaAstUtils.isConstantReference(arg);
        if (argIsSafe && !isNullChecked(node, caller)) {
            String callerText = caller.getText().toString().replaceAll("\\s+", "");
            report(data, node, "java.oop.EqualsAvoidNullRule.violation.msg", callerText + ".equals");
        }
        return super.visit(node, data);
    }

    private boolean isNullChecked(ASTMethodCall call, ASTExpression caller) {
        ASTVariableId var = JavaAstUtils.resolveVariable(caller);
        for (ASTInfixExpression parent : call.ancestors(ASTInfixExpression.class).toList()) {
            if (parent.getOperator() == BinaryOp.CONDITIONAL_AND && hasNullComparison(parent, var, caller, BinaryOp.NE)) {
                return true;
            }
            if (parent.getOperator() == BinaryOp.CONDITIONAL_OR && hasNullComparison(parent, var, caller, BinaryOp.EQ)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasNullComparison(ASTInfixExpression expr, ASTVariableId var, ASTExpression caller, BinaryOp op) {
        return JavaAstUtils.descendantsAndSelf(expr, ASTInfixExpression.class).any(infix -> {
            if (infix.getOperator() != op) {
                return false;
            }
            ASTExpression left = infix.getLeftOperand();
            ASTExpression right = infix.getRightOperand();
            boolean same = JavaAstUtils.isSameVariable(left, caller) || JavaAstUtils.isSameVariable(right, caller);
            return same && (left instanceof ASTNullLiteral || right instanceof ASTNullLiteral);
        });
    }
}
