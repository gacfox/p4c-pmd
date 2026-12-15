package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTEnumConstant;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.JavaComment;

/**
 * Trailing comments on the same line after code are discouraged.
 */
public class AvoidCommentBehindStatementRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTCompilationUnit node, Object data) {
        List<net.sourceforge.pmd.lang.ast.Node> codeNodes = new ArrayList<>();
        node.descendants(ASTStatement.class).forEach(codeNodes::add);
        node.descendants(ASTFieldDeclaration.class).forEach(codeNodes::add);
        node.descendants(ASTEnumConstant.class).forEach(codeNodes::add);
        node.descendants(ASTVariableDeclarator.class).forEach(codeNodes::add);
        codeNodes.sort(Comparator.comparingInt(n -> n.getBeginLine() * 10000 + n.getBeginColumn()));

        List<JavaComment> comments = node.getComments();
        for (JavaComment comment : comments) {
            int line = comment.getReportLocation().getStartLine();
            net.sourceforge.pmd.lang.ast.Node last = null;
            for (net.sourceforge.pmd.lang.ast.Node candidate : codeNodes) {
                if (candidate.getBeginLine() <= line && candidate.getEndLine() <= line) {
                    if (last == null || candidate.compareLocation(last) > 0) {
                        last = candidate;
                    }
                }
            }
            if (last != null && last.getEndLine() == line
                && last.getEndColumn() < comment.getReportLocation().getStartColumn()) {
                report(data, last, "java.comment.AvoidCommentBehindStatementRule.violation.msg");
            }
        }
        return data;
    }
}
