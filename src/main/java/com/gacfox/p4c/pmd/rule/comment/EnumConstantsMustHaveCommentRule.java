package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.*;

import java.util.List;

/**
 * Enum declarations should have comments explaining their constants.
 */
public class EnumConstantsMustHaveCommentRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTEnumDeclaration node, Object data) {
        ASTEnumBody body = node.firstChild(ASTEnumBody.class);
        if (body == null) {
            return super.visit(node, data);
        }
        ASTEnumConstant firstConstant = body.children(ASTEnumConstant.class).firstOpt().orElse(null);
        if (firstConstant == null) {
            return super.visit(node, data);
        }
        ASTCompilationUnit unit = node.getRoot();
        List<JavaComment> comments = unit.getComments();
        boolean hasComment = comments.stream().anyMatch(c ->
                c.getReportLocation().getStartLine() > node.getBeginLine()
                        && c.getReportLocation().getEndLine() <= firstConstant.getBeginLine());
        if (!hasComment) {
            report(data, body, "java.comment.EnumConstantsMustHaveCommentRule.violation.msg", node.getSimpleName());
        }
        return super.visit(node, data);
    }
}
