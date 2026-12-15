package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import com.gacfox.p4c.pmd.internal.util.PojoUtils;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTVariableDeclarator;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * POJO fields should not be assigned default values.
 * Java records are exempt.
 */
public class PojoNoDefaultValueRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTFieldDeclaration node, Object data) {
        ASTTypeDeclaration enclosing = node.getEnclosingType();
        if (!PojoUtils.isPojo(enclosing)) {
            return super.visit(node, data);
        }
        if (node.hasVisibility(net.sourceforge.pmd.lang.java.ast.ModifierOwner.Visibility.V_PUBLIC)
            || node.hasModifiers(JModifier.FINAL) || node.hasModifiers(JModifier.STATIC)
            || node.hasModifiers(JModifier.VOLATILE)) {
            return super.visit(node, data);
        }
        for (ASTVariableDeclarator decl : node.children(ASTVariableDeclarator.class).toList()) {
            if (decl.hasInitializer()) {
                report(data, node, "java.oop.PojoNoDefaultValueRule.violation.msg", decl.getName());
            }
        }
        return super.visit(node, data);
    }
}
