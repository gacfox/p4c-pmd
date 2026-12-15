package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

/**
 * Identifiers must not start with '_' or '$'.
 */
public class AvoidStartWithDollarAndUnderLineNamingRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        checkName(node, node.getSimpleName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTVariableId node, Object data) {
        checkName(node, node.getName(), data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTMethodDeclaration node, Object data) {
        checkName(node, node.getName(), data);
        return super.visit(node, data);
    }

    private void checkName(net.sourceforge.pmd.lang.ast.Node node, String name, Object data) {
        if (name != null && (name.startsWith("$") || name.startsWith("_"))) {
            report(data, node, "java.naming.AvoidStartWithDollarAndUnderLineNamingRule.violation.msg", name);
        }
    }
}
