package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTStatement;
import net.sourceforge.pmd.lang.java.ast.ASTTypeBody;
import net.sourceforge.pmd.lang.java.ast.JavaComment;
import net.sourceforge.pmd.lang.java.ast.JavaNode;

/**
 * Obsolete commented-out code (imports, fields, methods, statements) should be removed.
 */
public class RemoveCommentedCodeRule extends AbstractP4cJavaRule {

    private static final Pattern SUPPRESS_PATTERN = Pattern.compile("\\s*///.*", Pattern.DOTALL);
    private static final Pattern PRE_TAG_PATTERN = Pattern.compile(".*<pre>.*", Pattern.DOTALL);
    private static final Pattern IMPORT_PATTERN = Pattern.compile(".*import\\s+(static\\s+)?(\\w+\\.)*\\w+;.*", Pattern.DOTALL);
    private static final Pattern FIELD_PATTERN = Pattern.compile(".*private\\s+\\w+\\s+\\w+\\s*;.*", Pattern.DOTALL);
    private static final Pattern METHOD_PATTERN = Pattern.compile(
        ".*(public|protected|private)\\s+\\w+\\s+\\w+\\s*\\(.*\\)\\s*\\{.*", Pattern.DOTALL);
    private static final Pattern STATEMENT_PATTERN = Pattern.compile(".*\\.\\w+\\s*\\(.*\\);\\s*", Pattern.DOTALL);

    @Override
    public Object visit(ASTCompilationUnit node, Object data) {
        List<JavaNode> declarations = collectDeclarations(node);
        List<JavaComment> comments = node.getComments();
        boolean suppressNext = false;

        for (JavaComment comment : comments) {
            String text = comment.getText().toString();
            boolean isTripleSlash = SUPPRESS_PATTERN.matcher(text).matches();
            if (isTripleSlash) {
                suppressNext = true;
                continue;
            }
            if (PRE_TAG_PATTERN.matcher(text).matches()) {
                suppressNext = false;
                continue;
            }
            CommentKind kind = classify(text);
            if (kind == CommentKind.NONE) {
                suppressNext = false;
                continue;
            }
            JavaNode next = findNextDeclaration(declarations, comment, kind);
            if (next != null) {
                if (suppressNext) {
                    suppressNext = false;
                    continue;
                }
                reportAt(data, next, comment.getReportLocation(), "java.comment.RemoveCommentedCodeRule.rule.msg");
            }
        }
        return super.visit(node, data);
    }

    private CommentKind classify(String text) {
        if (IMPORT_PATTERN.matcher(text).matches()) {
            return CommentKind.IMPORT;
        }
        if (FIELD_PATTERN.matcher(text).matches()) {
            return CommentKind.FIELD;
        }
        if (METHOD_PATTERN.matcher(text).matches()) {
            return CommentKind.METHOD;
        }
        if (STATEMENT_PATTERN.matcher(text).matches()) {
            return CommentKind.STATEMENT;
        }
        return CommentKind.NONE;
    }

    private JavaNode findNextDeclaration(List<JavaNode> declarations, JavaComment comment, CommentKind kind) {
        int commentEnd = comment.getReportLocation().getEndLine();
        JavaNode best = null;
        for (JavaNode candidate : declarations) {
            if (candidate.getBeginLine() >= commentEnd) {
                if (kind == CommentKind.STATEMENT && candidate instanceof ASTStatement
                    && JavaAstUtils.firstAncestor(candidate, ASTTypeBody.class) != null
                    && candidate.getBeginLine() == commentEnd) {
                    continue;
                }
                if (best == null || candidate.compareLocation(best) < 0) {
                    best = candidate;
                }
            }
        }
        return best;
    }

    private List<JavaNode> collectDeclarations(ASTCompilationUnit unit) {
        List<JavaNode> nodes = new ArrayList<>();
        nodes.addAll(unit.children(ASTImportDeclaration.class).toList());
        nodes.addAll(unit.descendants(ASTClassDeclaration.class).toList());
        nodes.addAll(unit.descendants(ASTFieldDeclaration.class).toList());
        nodes.addAll(unit.descendants(ASTMethodDeclaration.class).toList());
        nodes.addAll(unit.descendants(ASTConstructorDeclaration.class).toList());
        nodes.addAll(unit.descendants(ASTStatement.class).toList());
        return nodes;
    }

    private enum CommentKind {
        IMPORT, FIELD, METHOD, STATEMENT, NONE
    }
}
