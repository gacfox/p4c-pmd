package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import com.gacfox.p4c.pmd.internal.util.PojoUtils;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * Fields of POJO classes (DO/BO/DTO/VO/DAO) must use wrapper types instead of primitives.
 * Java records are immutable value carriers and are exempt.
 */
public class PojoMustUsePrimitiveFieldRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTFieldDeclaration node, Object data) {
        ASTTypeDeclaration enclosing = node.getEnclosingType();
        if (!PojoUtils.isPojo(enclosing)) {
            return super.visit(node, data);
        }
        if (node.hasVisibility(net.sourceforge.pmd.lang.java.ast.ModifierOwner.Visibility.V_PUBLIC)
                || node.hasModifiers(JModifier.STATIC) || node.hasModifiers(JModifier.TRANSIENT)) {
            return super.visit(node, data);
        }
        net.sourceforge.pmd.lang.java.types.JTypeMirror fieldType = JavaAstUtils.typeOf(node.getTypeNode());
        boolean isPrimitiveOrPrimitiveArray = JavaAstUtils.isPrimitive(node.getTypeNode())
                || (fieldType instanceof net.sourceforge.pmd.lang.java.types.JArrayType
                && ((net.sourceforge.pmd.lang.java.types.JArrayType) fieldType).getComponentType().isPrimitive());
        if (isPrimitiveOrPrimitiveArray) {
            report(data, node.getTypeNode(), "java.oop.PojoMustUsePrimitiveFieldRule.violation.msg",
                    JavaAstUtils.variableNameOf(node));
        }
        return super.visit(node, data);
    }
}
