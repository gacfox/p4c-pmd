package com.gacfox.p4c.pmd.rule.exception;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTLocalVariableDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTReturnStatement;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;
import net.sourceforge.pmd.lang.java.types.JTypeMirror;

/**
 * Returning a boxed wrapper variable from a primitive-returning method risks NPE on auto-unboxing.
 */
public class MethodReturnWrapperTypeRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        JTypeMirror returnType = JavaAstUtils.typeOf(node.getResultTypeNode());
        if (returnType == null || !returnType.isPrimitive()) {
            return super.visit(node, data);
        }
        String wrapperName = boxedName(returnType);
        if (wrapperName == null || node.getBody() == null) {
            return super.visit(node, data);
        }
        for (ASTReturnStatement ret : node.getBody().descendants(ASTReturnStatement.class).toList()) {
            ASTVariableId returnedVar = JavaAstUtils.resolveVariable(ret.getExpr());
            if (returnedVar == null) {
                continue;
            }
            if (!returnedVar.isLocalVariable() || returnedVar.isField()) {
                continue;
            }
            if (JavaAstUtils.firstAncestor(returnedVar, ASTMethodDeclaration.class) != node) {
                continue;
            }
            ASTLocalVariableDeclaration localDecl = JavaAstUtils.firstAncestor(returnedVar, ASTLocalVariableDeclaration.class);
            if (localDecl == null) {
                continue;
            }
            String localTypeName = JavaAstUtils.canonicalName(JavaAstUtils.typeOf(localDecl.getTypeNode()));
            if (wrapperName.equals(localTypeName)) {
                report(data, node, "java.exception.MethodReturnWrapperTypeRule.violation.msg",
                        returnType.toString(), wrapperName.substring(wrapperName.lastIndexOf('.') + 1));
            }
        }
        return super.visit(node, data);
    }

    private String boxedName(JTypeMirror primitive) {
        if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.BOOLEAN)) {
            return "java.lang.Boolean";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.CHAR)) {
            return "java.lang.Character";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.BYTE)) {
            return "java.lang.Byte";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.SHORT)) {
            return "java.lang.Short";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.INT)) {
            return "java.lang.Integer";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.LONG)) {
            return "java.lang.Long";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.FLOAT)) {
            return "java.lang.Float";
        } else if (primitive.isPrimitive(JPrimitiveType.PrimitiveTypeKind.DOUBLE)) {
            return "java.lang.Double";
        }
        return null;
    }
}
