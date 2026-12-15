package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTLocalVariableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;

import java.util.regex.Pattern;

/**
 * Regex Pattern.compile() with a string literal should be extracted as a constant or field.
 */
public class AvoidPatternCompileInMethodRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if (!"compile".equals(node.getMethodName())
                || JavaAstUtils.firstAncestor(node, ASTMethodDeclaration.class) == null) {
            return super.visit(node, data);
        }
        if (!JavaAstUtils.isType(JavaAstUtils.getQualifier(node), Pattern.class)) {
            String qualifierText = JavaAstUtils.getQualifier(node) == null ? null
                    : JavaAstUtils.getQualifier(node).getText().toString();
            if (!"Pattern".equals(qualifierText) && !"java.util.regex.Pattern".equals(qualifierText)) {
                return super.visit(node, data);
            }
        }
        if (node.getArguments().getNumChildren() == 1 && node.getArguments().get(0) instanceof ASTStringLiteral) {
            ASTLocalVariableDeclaration localDecl = JavaAstUtils.firstAncestor(node, ASTLocalVariableDeclaration.class);
            if (localDecl != null) {
                String varName = localDecl.descendants(net.sourceforge.pmd.lang.java.ast.ASTVariableId.class)
                        .firstOpt().map(net.sourceforge.pmd.lang.java.ast.ASTVariableId::getName).orElse("Pattern");
                report(data, node, "java.other.AvoidPatternCompileInMethodRule.violation.msg", varName);
            } else {
                report(data, node, "java.other.AvoidPatternCompileInMethodRule.violation.msg", "Pattern");
            }
        }
        return super.visit(node, data);
    }
}
