package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotationTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

import java.util.regex.Pattern;

/**
 * Method, parameter, member and local variable names should be lowerCamelCase.
 */
public class LowerCamelCaseVariableNamingRule extends AbstractP4cJavaRule {

    private static final Pattern PATTERN = Pattern.compile(
            "^[a-z][a-z0-9]*([A-Z][a-z0-9]+)*(DO|DTO|VO|DAO|BO|DOList|DTOList|VOList|DAOList|BOList|X|Y|Z|UDF|UDAF|[A-Z])?$");

    @Override
    public Object visit(ASTVariableId node, Object data) {
        ASTAnnotationTypeDeclaration annotation = JavaAstUtils.firstAncestor(node, ASTAnnotationTypeDeclaration.class);
        // Enum constants are constants (UPPER_CASE), not lowerCamelCase variables.
        if (annotation != null || node.isRecordComponent() || node.isEnumConstant()) {
            return super.visit(node, data);
        }
        ASTFieldDeclaration field = JavaAstUtils.firstAncestor(node, ASTFieldDeclaration.class);
        if (field != null && (field.hasModifiers(net.sourceforge.pmd.lang.java.ast.JModifier.FINAL)
                || field.hasModifiers(net.sourceforge.pmd.lang.java.ast.JModifier.STATIC))) {
            return super.visit(node, data);
        }
        checkName(node, node.getName(), "variable", data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        if (JavaAstUtils.firstAncestor(node, ASTAnnotationTypeDeclaration.class) != null) {
            return super.visit(node, data);
        }
        checkName(node, node.getName(), "method", data);
        return super.visit(node, data);
    }

    private void checkName(net.sourceforge.pmd.lang.ast.Node node, String name, String kind, Object data) {
        if (name == null || name.startsWith("$") || name.startsWith("_")) {
            return;
        }
        if (!PATTERN.matcher(name).matches()) {
            report(data, node, "java.naming.LowerCamelCaseVariableNamingRule.violation.msg." + kind, name);
        }
    }
}
