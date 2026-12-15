package com.gacfox.p4c.pmd.rule.flowcontrol;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import java.util.List;
import net.sourceforge.pmd.lang.java.ast.ASTBreakStatement;
import net.sourceforge.pmd.lang.java.ast.ASTContinueStatement;
import net.sourceforge.pmd.lang.java.ast.ASTIfStatement;
import net.sourceforge.pmd.lang.java.ast.ASTReturnStatement;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTSwitchBranch;
import net.sourceforge.pmd.lang.java.ast.ASTSwitchFallthroughBranch;
import net.sourceforge.pmd.lang.java.ast.ASTSwitchStatement;
import net.sourceforge.pmd.lang.java.ast.ASTThrowStatement;

/**
 * Each case in a traditional switch statement must terminate (break/return/throw/continue)
 * and a default branch must exist. Arrow branches and switch expressions are exempt.
 */
public class SwitchStatementRule extends AbstractP4cJavaRule {

    private static final String KEY_PREFIX = "java.flowcontrol.SwitchStatementRule.violation";

    @Override
    public Object visit(ASTSwitchStatement node, Object data) {
        if (!node.hasDefaultCase()) {
            report(data, node, KEY_PREFIX + ".nodefault");
        }
        for (ASTSwitchBranch branch : node.getBranches()) {
            if (!branch.isDefault() && isFallThrough(branch)) {
                report(data, node, KEY_PREFIX + ".notermination");
                break;
            }
        }
        return super.visit(node, data);
    }

    private boolean isFallThrough(ASTSwitchBranch branch) {
        if (!(branch instanceof ASTSwitchFallthroughBranch)) {
            return false;
        }
        ASTSwitchFallthroughBranch fallthrough = (ASTSwitchFallthroughBranch) branch;
        List<ASTStatement> statements = fallthrough.getStatements().toList();
        if (statements.isEmpty()) {
            return false;
        }
        return !terminates(statements.get(statements.size() - 1));
    }

    private boolean terminates(ASTStatement stmt) {
        if (stmt instanceof ASTBreakStatement || stmt instanceof ASTReturnStatement
            || stmt instanceof ASTContinueStatement || stmt instanceof ASTThrowStatement) {
            return true;
        }
        if (stmt instanceof ASTIfStatement) {
            ASTIfStatement ifStmt = (ASTIfStatement) stmt;
            ASTStatement elseBranch = ifStmt.getElseBranch();
            return ifStmt.hasElse()
                && terminates(ifStmt.getThenBranch())
                && elseBranch != null
                && terminates(elseBranch);
        }
        if (stmt instanceof net.sourceforge.pmd.lang.java.ast.ASTBlock) {
            List<ASTStatement> statements = ((net.sourceforge.pmd.lang.java.ast.ASTBlock) stmt).toList();
            return !statements.isEmpty() && terminates(statements.get(statements.size() - 1));
        }
        return false;
    }
}
