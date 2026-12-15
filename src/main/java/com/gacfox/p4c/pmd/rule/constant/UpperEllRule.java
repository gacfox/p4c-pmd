package com.gacfox.p4c.pmd.rule.constant;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTNumericLiteral;

/**
 * Long or Long variables should be initialized with an uppercase 'L' suffix.
 */
public class UpperEllRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTNumericLiteral node, Object data) {
        if (node.isLongLiteral() && node.getImage().endsWith("l")) {
            report(data, node, "java.constant.UpperEllRule.violation.msg", node.getImage());
        }
        return super.visit(node, data);
    }
}
