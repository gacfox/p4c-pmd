package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;

/**
 * Classes extending Throwable must end with 'Exception'.
 */
public class ExceptionClassShouldEndWithExceptionRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (!node.isInterface() && JavaAstUtils.isSubtypeOf(node, Throwable.class)) {
            String name = node.getSimpleName();
            if (name != null && !name.endsWith("Exception")) {
                report(data, node, "java.naming.ExceptionClassShouldEndWithExceptionRule.violation.msg", name);
            }
        }
        return super.visit(node, data);
    }
}
