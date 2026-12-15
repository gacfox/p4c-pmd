package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.CommentUtils;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTModifierList;
import net.sourceforge.pmd.lang.java.ast.ASTTypeBody;
import net.sourceforge.pmd.lang.java.ast.JavaComment;

import java.util.HashSet;
import java.util.Set;

/**
 * A method should not exceed 80 lines, excluding comments and annotations.
 */
public class MethodTooLongRule extends AbstractP4cJavaRule {

    private static final int MAX_LINE_COUNT = 80;
    private static final Set<String> MODIFIER_TOKENS = java.util.Arrays.stream(net.sourceforge.pmd.lang.java.ast.JModifier.values())
            .map(net.sourceforge.pmd.lang.java.ast.JModifier::getToken)
            .collect(java.util.stream.Collectors.toSet());

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        ASTTypeBody body = node.getParent() instanceof ASTTypeBody ? (ASTTypeBody) node.getParent() : null;
        if (body == null || node.getBody() == null) {
            return super.visit(node, data);
        }
        int startLine = node.getReportLocation().getStartLine();
        ASTModifierList modifiers = node.getModifiers();
        if (modifiers != null) {
            for (Object token : modifiers.tokens()) {
                net.sourceforge.pmd.lang.ast.impl.javacc.JavaccToken t =
                        (net.sourceforge.pmd.lang.ast.impl.javacc.JavaccToken) token;
                if (MODIFIER_TOKENS.contains(t.getImage())) {
                    startLine = Math.min(startLine, t.getReportLocation().getStartLine());
                    break;
                }
            }
        }
        int endLine = node.getBody().getEndLine();

        Set<Integer> commentLines = new HashSet<>();
        for (JavaComment comment : node.getRoot().getComments()) {
            if (comment.getReportLocation().getEndLine() > startLine
                    && comment.getReportLocation().getStartLine() <= endLine) {
                for (int line = Math.max(startLine + 1, comment.getReportLocation().getStartLine());
                     line <= Math.min(endLine - 1, comment.getReportLocation().getEndLine()); line++) {
                    if (!CommentUtils.isTrailingComment(node.getRoot(), comment)
                            || comment.getReportLocation().getStartLine() != comment.getReportLocation().getEndLine()) {
                        commentLines.add(line);
                    }
                }
            }
        }
        int totalLines = endLine - startLine + 1 - commentLines.size();
        if (totalLines > MAX_LINE_COUNT) {
            report(data, node, "java.other.MethodTooLongRule.violation.msg", node.getName());
        }
        return super.visit(node, data);
    }
}
