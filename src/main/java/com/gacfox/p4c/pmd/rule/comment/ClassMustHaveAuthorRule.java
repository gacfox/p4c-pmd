package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.*;

import java.util.regex.Pattern;

/**
 * Public top-level classes, enums and annotations must include an @author tag.
 */
public class ClassMustHaveAuthorRule extends AbstractP4cJavaRule {

    private static final Pattern AUTHOR_PATTERN = Pattern.compile(".*@author.*",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final String KEY_PREFIX = "java.comment.ClassMustHaveAuthorRule.violation.msg";

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (node.isTopLevel() && node.hasVisibility(net.sourceforge.pmd.lang.java.ast.ModifierOwner.Visibility.V_PUBLIC)) {
            checkAuthor(node, data);
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTEnumDeclaration node, Object data) {
        if (node.isTopLevel() && node.hasVisibility(net.sourceforge.pmd.lang.java.ast.ModifierOwner.Visibility.V_PUBLIC)) {
            checkAuthor(node, data);
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTAnnotationTypeDeclaration node, Object data) {
        if (node.isTopLevel()) {
            checkAuthor(node, data);
        }
        return super.visit(node, data);
    }

    private void checkAuthor(ASTTypeDeclaration node, Object data) {
        JavadocComment javadoc = node.getJavadocComment();
        if (javadoc == null) {
            report(data, node, KEY_PREFIX + ".comment", node.getSimpleName());
        } else if (!AUTHOR_PATTERN.matcher(javadoc.getText().toString()).matches()) {
            report(data, node, KEY_PREFIX + ".author", node.getSimpleName());
        }
    }
}
