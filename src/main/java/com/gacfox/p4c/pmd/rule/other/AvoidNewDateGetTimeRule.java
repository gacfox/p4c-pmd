package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;

import java.util.Date;

/**
 * Use System.currentTimeMillis() instead of new Date().getTime().
 */
public class AvoidNewDateGetTimeRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if ("getTime".equals(node.getMethodName()) && node.getArguments().isEmpty()
                && JavaAstUtils.getQualifier(node) instanceof ASTConstructorCall) {
            ASTConstructorCall ctor = (ASTConstructorCall) JavaAstUtils.getQualifier(node);
            if ((JavaAstUtils.isType(ctor, Date.class) || "Date".equals(ctor.getTypeNode().getSimpleName()))
                    && ctor.getArguments().isEmpty()) {
                report(data, node, "java.other.AvoidNewDateGetTimeRule.violation.msg");
            }
        }
        return super.visit(node, data);
    }
}
