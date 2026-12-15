package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.CommentUtils;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTAnonymousClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTEnumDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFormalParameter;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTRecordDeclaration;
import net.sourceforge.pmd.lang.java.ast.JavaComment;
import net.sourceforge.pmd.lang.java.ast.JavaNode;

/**
 * Comments on classes, fields, constructors and methods must use Javadoc format.
 */
public class CommentsMustBeJavadocFormatRule extends AbstractP4cJavaRule {

    private static final String KEY_PREFIX = "java.comment.CommentsMustBeJavadocFormatRule.violation.msg";

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        checkNonJavadoc(node, "class", node.getSimpleName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTRecordDeclaration node, Object data) {
        checkNonJavadoc(node, "class", node.getSimpleName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTEnumDeclaration node, Object data) {
        checkNonJavadoc(node, "enum", node.getSimpleName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTFieldDeclaration node, Object data) {
        checkNonJavadoc(node, "field", node.getVariableName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        checkNonJavadoc(node, "method", node.getName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTConstructorDeclaration node, Object data) {
        String params = node.getFormalParameters().isEmpty()
            ? ""
            : String.join(", ", node.getFormalParameters().toList().stream()
                .map(ASTFormalParameter::getText).toArray(String[]::new));
        // Use parameter type + name pairs for clarity
        StringBuilder sb = new StringBuilder();
        for (ASTFormalParameter p : node.getFormalParameters()) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(p.getTypeNode().getText()).append(" ").append(p.getVarId().getName());
        }
        if (node.getFormalParameters().isEmpty()) {
            checkNonJavadoc(node, "constructor.default", new Object[] {node.getName()}, data);
        } else {
            checkNonJavadoc(node, "constructor.parameter", new Object[] {node.getName(), sb.toString()}, data);
        }
        return super.visit(node, data);
    }

    private void checkNonJavadoc(JavaNode node, String kind, String name, Object data) {
        checkNonJavadoc(node, kind, new Object[] {name}, data);
    }

    private void checkNonJavadoc(JavaNode node, String kind, Object[] args, Object data) {
        if (JavaAstUtils.firstAncestor(node, ASTAnonymousClassDeclaration.class) != null) {
            return;
        }
        ASTCompilationUnit unit = node.getRoot();
        JavaComment comment = CommentUtils.findLeadingComment(node, unit);
        if (comment != null && !(comment instanceof net.sourceforge.pmd.lang.java.ast.JavadocComment)
            && !CommentUtils.isTrailingComment(unit, comment)) {
            reportAt(data, node, comment.getReportLocation(), KEY_PREFIX + "." + kind, args);
        }
    }
}
