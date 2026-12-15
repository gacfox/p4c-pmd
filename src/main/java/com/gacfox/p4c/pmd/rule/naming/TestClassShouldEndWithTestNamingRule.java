package com.gacfox.p4c.pmd.rule.naming;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotation;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Top-level classes containing JUnit 3/4/5 test methods must end with 'Test'.
 */
public class TestClassShouldEndWithTestNamingRule extends AbstractP4cJavaRule {

    private static final Set<String> TEST_ANNOTATIONS = new HashSet<>(Arrays.asList(
            "Test", "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate",
            "org.junit.Test", "org.junit.jupiter.api.Test", "org.junit.jupiter.params.ParameterizedTest",
            "org.junit.jupiter.api.RepeatedTest", "org.junit.jupiter.api.TestFactory", "org.junit.jupiter.api.TestTemplate"
    ));

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (node.isInterface() || node.isAbstract() || node.isNested() || node.isLocal()) {
            return super.visit(node, data);
        }
        String name = node.getSimpleName();
        if (name == null || name.endsWith("Test")) {
            return super.visit(node, data);
        }
        for (ASTMethodDeclaration method : node.getDeclarations(ASTMethodDeclaration.class).toList()) {
            if (isTestMethod(method)) {
                report(data, node, "java.naming.TestClassShouldEndWithTestNamingRule.violation.msg", name);
                break;
            }
        }
        return super.visit(node, data);
    }

    private boolean isTestMethod(ASTMethodDeclaration method) {
        for (ASTAnnotation annotation : method.getDeclaredAnnotations().toList()) {
            if (TEST_ANNOTATIONS.contains(annotation.getSimpleName())
                    || TEST_ANNOTATIONS.contains(annotation.getTypeNode().getSimpleName())) {
                return true;
            }
        }
        // JUnit 3 convention: public void testXxx()
        return method.getName().startsWith("test") && method.getArity() == 0
                && method.hasVisibility(net.sourceforge.pmd.lang.java.ast.ModifierOwner.Visibility.V_PUBLIC)
                && method.isVoid() && !method.isStatic();
    }
}
