package com.gacfox.p4c.pmd.rule.flowcontrol;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTBlock;
import net.sourceforge.pmd.lang.java.ast.ASTDoStatement;
import net.sourceforge.pmd.lang.java.ast.ASTForStatement;
import net.sourceforge.pmd.lang.java.ast.ASTForeachStatement;
import net.sourceforge.pmd.lang.java.ast.ASTIfStatement;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTWhileStatement;

/**
 * Braces are required for if/else/for/foreach/while/do statements.
 */
public class NeedBraceRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTIfStatement node, Object data) {
        if (!(node.getThenBranch() instanceof ASTBlock)) {
            report(data, node, "java.flowcontrol.NeedBraceRule.violation.msg", "if");
        }
        ASTStatement elseBranch = node.getElseBranch();
        if (node.hasElse() && !(elseBranch instanceof ASTBlock) && !(elseBranch instanceof ASTIfStatement)) {
            // Report on the else branch statement, or on the 'else' keyword position if available
            report(data, elseBranch, "java.flowcontrol.NeedBraceRule.violation.msg", "else");
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTForStatement node, Object data) {
        if (!(node.getBody() instanceof ASTBlock)) {
            report(data, node, "java.flowcontrol.NeedBraceRule.violation.msg", "for");
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTForeachStatement node, Object data) {
        if (!(node.getBody() instanceof ASTBlock)) {
            report(data, node, "java.flowcontrol.NeedBraceRule.violation.msg", "for");
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTWhileStatement node, Object data) {
        if (!(node.getBody() instanceof ASTBlock)) {
            report(data, node, "java.flowcontrol.NeedBraceRule.violation.msg", "while");
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTDoStatement node, Object data) {
        if (!(node.getBody() instanceof ASTBlock)) {
            report(data, node, "java.flowcontrol.NeedBraceRule.violation.msg", "do");
        }
        return super.visit(node, data);
    }
}
