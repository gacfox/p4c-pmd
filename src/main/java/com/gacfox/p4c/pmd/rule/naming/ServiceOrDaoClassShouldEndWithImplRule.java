package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTClassType;

/**
 * Concrete classes implementing a *Service or *DAO interface must end with 'Impl'.
 */
public class ServiceOrDaoClassShouldEndWithImplRule extends AbstractP4cJavaRule {

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (node.isInterface() || node.isAbstract()) {
            return super.visit(node, data);
        }
        String name = node.getSimpleName();
        if (name == null || name.endsWith("Impl")) {
            return super.visit(node, data);
        }
        for (ASTClassType superInterface : node.getSuperInterfaceTypeNodes().toList()) {
            String interfaceName = superInterface.getSimpleName();
            if (interfaceName != null && (interfaceName.endsWith("Service") || interfaceName.endsWith("DAO"))) {
                report(data, node, "java.naming.ServiceOrDaoClassShouldEndWithImplRule.violation.msg", name);
                break;
            }
        }
        return super.visit(node, data);
    }
}
