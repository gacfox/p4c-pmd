package com.gacfox.p4c.pmd.rule.orm;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

/**
 * iBATIS SqlMapClient.queryForList(String, int, int) loads all rows into memory before sublisting.
 */
public class IbatisMethodQueryForListRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if (!"queryForList".equals(node.getMethodName()) || node.getArguments().getNumChildren() != 3) {
            return super.visit(node, data);
        }
        if (!(node.getArguments().get(0) instanceof ASTStringLiteral)
                || !JavaAstUtils.isPrimitive(node.getArguments().get(1),
                net.sourceforge.pmd.lang.java.types.JPrimitiveType.PrimitiveTypeKind.INT)
                || !JavaAstUtils.isPrimitive(node.getArguments().get(2),
                net.sourceforge.pmd.lang.java.types.JPrimitiveType.PrimitiveTypeKind.INT)) {
            return super.visit(node, data);
        }
        ASTVariableId target = JavaAstUtils.resolveVariable(JavaAstUtils.getQualifier(node));
        if (target != null && target.isField()
                && JavaAstUtils.firstAncestor(target, ASTFieldDeclaration.class) != null) {
            String fieldType = target.getTypeNode().getText().toString();
            if ("SqlMapClient".equals(fieldType) || "com.ibatis.sqlmap.client.SqlMapClient".equals(fieldType)) {
                report(data, node, "java.naming.IbatisMethodQueryForListRule.violation.msg");
            }
        }
        return super.visit(node, data);
    }
}
