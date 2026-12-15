package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import com.gacfox.p4c.pmd.internal.util.NameLists;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTType;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.JModifier;

/**
 * Static final constants (excluding Log/Logger and whitelisted names) must be UPPER_CASE.
 */
public class ConstantFieldShouldBeUpperCaseRule extends AbstractP4cJavaRule {

    private static final Set<String> LOG_TYPES = NameLists.getSet("ConstantFieldShouldBeUpperCaseRule_LOG_VARIABLE_TYPE_SET");
    private static final Set<String> WHITE_LIST = NameLists.getSet("ConstantFieldShouldBeUpperCaseRule_WHITE_LIST");

    @Override
    public Object visit(ASTFieldDeclaration node, Object data) {
        if (!node.hasModifiers(JModifier.STATIC, JModifier.FINAL)) {
            return super.visit(node, data);
        }
        ASTType typeNode = node.getTypeNode();
        String typeName = typeNode instanceof net.sourceforge.pmd.lang.java.ast.ASTClassType
            ? ((net.sourceforge.pmd.lang.java.ast.ASTClassType) typeNode).getSimpleName()
            : null;
        if (typeName != null && LOG_TYPES.contains(typeName)) {
            return super.visit(node, data);
        }
        for (ASTVariableId id : node.descendants(ASTVariableId.class).toList()) {
            String name = id.getName();
            if (name == null || WHITE_LIST.contains(name) || name.endsWith("Service")) {
                continue;
            }
            if (!name.equals(name.toUpperCase(java.util.Locale.ROOT))) {
                report(data, id, "java.naming.ConstantFieldShouldBeUpperCaseRule.violation.msg", name);
            }
        }
        return super.visit(node, data);
    }
}
