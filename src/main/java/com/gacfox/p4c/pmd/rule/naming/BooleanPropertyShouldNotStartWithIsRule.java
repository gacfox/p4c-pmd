package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;

/**
 * Boolean properties in POJOs must not start with 'is'.
 */
public class BooleanPropertyShouldNotStartWithIsRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTVariableId node, Object data) {
        ASTFieldDeclaration field = JavaAstUtils.firstAncestor(node, ASTFieldDeclaration.class);
        if (field == null || !JavaAstUtils.isPrimitive(field.getTypeNode(), JPrimitiveType.PrimitiveTypeKind.BOOLEAN)) {
            return super.visit(node, data);
        }
        ASTTypeDeclaration type = field.getEnclosingType();
        if (type instanceof ASTClassDeclaration && !((ASTClassDeclaration) type).isInterface()) {
            String className = type.getSimpleName();
            if (className.endsWith("DO") || className.endsWith("DTO")
                    || className.endsWith("VO") || className.endsWith("DAO")) {
                if (node.getName().startsWith("is")) {
                    report(data, node, "java.naming.BooleanPropertyShouldNotStartWithIsRule.violation.msg", node.getName());
                }
            }
        }
        return super.visit(node, data);
    }
}
