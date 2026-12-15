package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;

/**
 * Date format patterns should use lowercase 'y' for year instead of week-based 'Y'.
 */
public class UseRightCaseForDateFormatRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        if ((JavaAstUtils.isType(node, SimpleDateFormat.class) || "SimpleDateFormat".equals(node.getTypeNode().getSimpleName()))
                && node.getArguments().getNumChildren() >= 1 && node.getArguments().get(0) instanceof ASTStringLiteral) {
            checkPattern(node, (ASTStringLiteral) node.getArguments().get(0), data);
        }
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if ("ofPattern".equals(node.getMethodName())
                && isDateTimeFormatter(JavaAstUtils.getQualifier(node))
                && node.getArguments().getNumChildren() >= 1 && node.getArguments().get(0) instanceof ASTStringLiteral) {
            checkPattern(node, (ASTStringLiteral) node.getArguments().get(0), data);
        }
        return super.visit(node, data);
    }

    private boolean isDateTimeFormatter(net.sourceforge.pmd.lang.java.ast.ASTExpression qualifier) {
        if (JavaAstUtils.isType(qualifier, DateTimeFormatter.class)) {
            return true;
        }
        if (qualifier == null) {
            return false;
        }
        String text = qualifier.getText().toString();
        return "DateTimeFormatter".equals(text) || "java.time.format.DateTimeFormatter".equals(text);
    }

    private void checkPattern(net.sourceforge.pmd.lang.ast.Node node, ASTStringLiteral literal, Object data) {
        String raw = literal.getImage();
        if (raw == null || raw.length() < 2) {
            return;
        }
        String pattern = raw.substring(1, raw.length() - 1);
        String lower = pattern.toLowerCase(java.util.Locale.ROOT);
        if (!pattern.startsWith("yyyy") && lower.startsWith("yyyy")) {
            report(data, node, "java.other.UseRightCaseForDateFormatRule.rule.msg", pattern);
        } else if (!pattern.startsWith("yy") && lower.startsWith("yy")) {
            report(data, node, "java.other.UseRightCaseForDateFormatRule.rule.msg", pattern);
        }
    }
}
