package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;

/**
 * Abstract class names must start with Abstract or Base.
 */
public class AbstractClassShouldStartWithAbstractNamingRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (!node.isInterface() && node.isAbstract()) {
            String name = node.getSimpleName();
            if (name != null && !name.startsWith("Abstract") && !name.startsWith("Base")) {
                report(data, node, "java.naming.AbstractClassShouldStartWithAbstractNamingRule.violation.msg", name);
            }
        }
        return super.visit(node, data);
    }
}
