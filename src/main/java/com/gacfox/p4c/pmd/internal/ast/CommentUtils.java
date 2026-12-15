package com.gacfox.p4c.pmd.internal.ast;

import java.util.Comparator;
import java.util.List;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotation;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTTypeBody;
import net.sourceforge.pmd.lang.java.ast.Annotatable;
import net.sourceforge.pmd.lang.java.ast.JavaComment;
import net.sourceforge.pmd.lang.java.ast.JavaNode;
import net.sourceforge.pmd.lang.java.ast.JavadocComment;

/**
 * Helpers for locating leading comments on Java declarations.
 */
public final class CommentUtils {

    private CommentUtils() {
    }

    /**
     * Finds the nearest leading comment (Javadoc, block or line) immediately above the declaration,
     * allowing annotations between the comment and the declaration. Trailing comments on the same
     * line as a previous node are ignored.
     */
    public static JavaComment findLeadingComment(JavaNode node, ASTCompilationUnit unit) {
        int declLine = node.getBeginLine();
        JavaComment best = null;
        for (JavaComment comment : unit.getComments()) {
            if (comment.getReportLocation().getEndLine() >= declLine) {
                continue;
            }
            // Must be directly above (or above contiguous annotations above the declaration)
            int anchorLine = declLine;
            if (node instanceof Annotatable) {
                for (ASTAnnotation ann : ((Annotatable) node).getDeclaredAnnotations().toList()) {
                    anchorLine = Math.min(anchorLine, ann.getBeginLine());
                }
            }
            int commentEnd = comment.getReportLocation().getEndLine();
            if (commentEnd == anchorLine - 1 || (comment instanceof JavadocComment && commentEnd <= anchorLine - 1)) {
                if (best == null || commentEnd > best.getReportLocation().getEndLine()) {
                    best = comment;
                }
            }
        }
        if (best instanceof JavadocComment && ((JavadocComment) best).getOwner() != node) {
            return null;
        }
        return best;
    }

    public static List<JavaComment> sortedComments(ASTCompilationUnit unit) {
        List<JavaComment> list = unit.getComments();
        list.sort(Comparator.comparingInt(c -> c.getReportLocation().getStartLine()));
        return list;
    }

    /**
     * Returns true if there is code (an AST node) ending before this comment on the same line.
     */
    public static boolean isTrailingComment(ASTCompilationUnit unit, JavaComment comment) {
        int line = comment.getReportLocation().getStartLine();
        int col = comment.getReportLocation().getStartColumn();
        return unit.descendantsOrSelf().any(n ->
            n.getEndLine() == line && n.getEndColumn() < col);
    }

    public static boolean isInsideTypeBody(JavaNode node) {
        return JavaAstUtils.firstAncestor(node, ASTTypeBody.class) != null;
    }
}
