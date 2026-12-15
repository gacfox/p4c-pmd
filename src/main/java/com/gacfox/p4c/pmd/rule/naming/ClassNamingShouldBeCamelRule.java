package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.util.NameLists;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTRecordDeclaration;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Class names should be UpperCamelCase, allowing domain suffixes like DO/BO/DTO/VO/DAO.
 */
public class ClassNamingShouldBeCamelRule extends AbstractP4cJavaRule {

    private static final Pattern PATTERN =
            Pattern.compile("^I?([A-Z][a-z0-9]+)+(([A-Z])|(DO|DTO|VO|DAO|BO|DAOImpl|YunOS|AO|PO))?$");
    private static final List<String> WHITE_LIST =
            NameLists.getList("ClassNamingShouldBeCamelRule_CLASS_NAMING_WHITE_LIST");

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        checkName(node, data);
        return super.visit(node, data);
    }

    @Override
    public Object visit(ASTRecordDeclaration node, Object data) {
        checkName(node, data);
        return super.visit(node, data);
    }

    private void checkName(net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration node, Object data) {
        String name = node.getSimpleName();
        if (name == null || name.isEmpty()) {
            return;
        }
        for (String allowed : WHITE_LIST) {
            if (name.contains(allowed)) {
                return;
            }
        }
        if (!PATTERN.matcher(name).matches()) {
            report(data, node, "java.naming.ClassNamingShouldBeCamelRule.violation.msg", name);
        }
    }
}
