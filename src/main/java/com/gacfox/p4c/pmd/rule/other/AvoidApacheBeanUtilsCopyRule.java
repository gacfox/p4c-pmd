package com.gacfox.p4c.pmd.rule.other;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;

/**
 * Avoid Apache Commons BeanUtils.copyProperties due to poor performance.
 */
public class AvoidApacheBeanUtilsCopyRule extends AbstractP4cJavaRule {

    private static final String APACHE_BEAN_UTILS = "org.apache.commons.beanutils.BeanUtils";

    @Override
    public Object visit(ASTMethodCall node, Object data) {
        if (!"copyProperties".equals(node.getMethodName()) || node.getArguments().getNumChildren() != 2) {
            return super.visit(node, data);
        }
        String canonical = JavaAstUtils.canonicalName(JavaAstUtils.typeOf(JavaAstUtils.getQualifier(node)));
        boolean apache = APACHE_BEAN_UTILS.equals(canonical)
                || (JavaAstUtils.getQualifier(node) != null
                && "BeanUtils".equals(JavaAstUtils.getQualifier(node).getText().toString())
                && node.getRoot().children(ASTImportDeclaration.class)
                .any(i -> APACHE_BEAN_UTILS.equals(i.getImportedName())));
        if (apache) {
            report(data, node, "java.other.AvoidApacheBeanUtilsCopyRule.rule.msg");
        }
        return super.visit(node, data);
    }
}
