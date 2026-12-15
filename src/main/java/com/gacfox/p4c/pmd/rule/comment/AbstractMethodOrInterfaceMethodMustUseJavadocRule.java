package com.gacfox.p4c.pmd.rule.comment;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.CommentUtils;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import java.util.regex.Pattern;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTClassType;
import net.sourceforge.pmd.lang.java.ast.ASTFormalParameter;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.JModifier;
import net.sourceforge.pmd.lang.java.ast.JavadocComment;

/**
 * Abstract and interface methods must have Javadoc with description, @param, @return and @throws.
 */
public class AbstractMethodOrInterfaceMethodMustUseJavadocRule extends AbstractP4cJavaRule {

    private static final String KEY_PREFIX = "java.comment.AbstractMethodOrInterfaceMethodMustUseJavadocRule.violation.msg";
    private static final Pattern EMPTY_CONTENT = Pattern.compile("[/*\\n\\r\\s]+(@.*)?", Pattern.DOTALL);
    private static final Pattern RETURN_PATTERN = Pattern.compile(".*@return.*", Pattern.DOTALL);

    @Override
    public Object visit(ASTCompilationUnit node, Object data) {
        for (ASTClassDeclaration cls : node.descendants(ASTClassDeclaration.class).toList()) {
            boolean isInterface = cls.isInterface();
            if (!isInterface && !cls.isAbstract()) {
                continue;
            }
            for (ASTMethodDeclaration method : cls.getDeclarations(ASTMethodDeclaration.class).toList()) {
                if (isInterface) {
                    if (method.hasModifiers(JModifier.DEFAULT, JModifier.STATIC)) {
                        continue;
                    }
                    JavadocComment javadoc = method.getJavadocComment();
                    if (javadoc == null) {
                        report(data, method, KEY_PREFIX + ".interface", method.getName());
                    } else {
                        checkJavadoc(method, javadoc, data);
                    }
                } else if (method.isAbstract()) {
                    JavadocComment javadoc = method.getJavadocComment();
                    if (javadoc == null) {
                        report(data, method, KEY_PREFIX + ".abstract", method.getName());
                    } else {
                        checkJavadoc(method, javadoc, data);
                    }
                }
            }
        }
        return data;
    }

    private void checkJavadoc(ASTMethodDeclaration method, JavadocComment javadoc, Object data) {
        String content = javadoc.getText().toString();
        if (EMPTY_CONTENT.matcher(content).matches()) {
            report(data, method, KEY_PREFIX + ".desc", method.getName());
        }
        for (ASTFormalParameter param : method.getFormalParameters()) {
            String paramName = param.getVarId().getName();
            if (!Pattern.compile(".*@param\\s+" + Pattern.quote(paramName) + "(\\s|$).*", Pattern.DOTALL)
                .matcher(content).matches()) {
                report(data, method, KEY_PREFIX + ".parameter", method.getName(), paramName);
            }
        }
        if (!method.isVoid() && !RETURN_PATTERN.matcher(content).matches()) {
            report(data, method, KEY_PREFIX + ".return", method.getName());
        }
        if (method.getThrowsList() != null) {
            for (ASTClassType thrown : method.getThrowsList().children(ASTClassType.class).toList()) {
                String exName = thrown.getSimpleName();
                if (!Pattern.compile(".*@(throws|exception)\\s+" + Pattern.quote(exName) + "(\\s|$).*", Pattern.DOTALL)
                    .matcher(content).matches()) {
                    report(data, method, KEY_PREFIX + ".exception", method.getName(), exName);
                }
            }
        }
    }
}
