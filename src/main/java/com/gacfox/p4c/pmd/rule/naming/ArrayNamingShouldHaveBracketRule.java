package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTArrayType;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;

/**
 * Array brackets belong to the type (String[] args), not the variable name (String args[]).
 */
public class ArrayNamingShouldHaveBracketRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTVariableId node, Object data) {
        if (node.getExtraDimensions() != null && node.getExtraDimensions().getNumChildren() > 0
                && !(node.getTypeNode() instanceof ASTArrayType)) {
            report(data, node, "java.naming.ArrayNamingShouldHaveBracketRule.violation.msg", node.getName());
        }
        return super.visit(node, data);
    }
}
