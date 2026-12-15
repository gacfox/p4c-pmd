package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTPackageDeclaration;

import java.util.regex.Pattern;

/**
 * Package names must be lowercase words separated by dots.
 */
public class PackageNamingRule extends AbstractP4cJavaRule {

    private static final Pattern PATTERN = Pattern.compile("^[a-z0-9]+(\\.[a-z][a-z0-9]*)*$");

    @Override
    public Object visit(ASTPackageDeclaration node, Object data) {
        String name = node.getName();
        if (name != null && !PATTERN.matcher(name).matches()) {
            report(data, node, "java.naming.PackageNamingRule.violation.msg", name);
        }
        return super.visit(node, data);
    }
}
