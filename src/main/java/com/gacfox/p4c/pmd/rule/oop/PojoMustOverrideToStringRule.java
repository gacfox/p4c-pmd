package com.gacfox.p4c.pmd.rule.oop;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.util.PojoUtils;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTAnnotation;
import net.sourceforge.pmd.lang.java.ast.ASTClassDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTClassType;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTSuperExpression;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.ast.JModifier;
import net.sourceforge.pmd.lang.java.ast.ModifierOwner;

/**
 * POJO classes must override toString() (or use Lombok @Data / @ToString).
 * If extending another POJO, toString() should call super.toString().
 */
public class PojoMustOverrideToStringRule extends AbstractP4cJavaRule {

    private static final String KEY_PREFIX = "java.oop.PojoMustOverrideToStringRule.violation.msg";
    private static final Set<String> LOMBOK_TO_STRING = new HashSet<>(Arrays.asList("Data", "ToString"));

    @Override
    public Object visit(ASTClassDeclaration node, Object data) {
        if (!PojoUtils.isPojo(node) || node.isAbstract() || hasLombokAnnotation(node)) {
            return super.visit(node, data);
        }
        ASTMethodDeclaration toStringMethod = findToStringMethod(node);
        if (toStringMethod == null) {
            report(data, node, KEY_PREFIX + ".notostring", node.getSimpleName());
        } else {
            ASTClassType superClassNode = node.getSuperClassTypeNode();
            if (superClassNode != null && PojoUtils.isPojo(superClassNode.getSimpleName())
                && !callsSuperToString(toStringMethod)) {
                report(data, toStringMethod, KEY_PREFIX + ".usesuper");
            }
        }
        return super.visit(node, data);
    }

    private boolean hasLombokAnnotation(ASTTypeDeclaration node) {
        for (ASTAnnotation ann : node.getDeclaredAnnotations().toList()) {
            if (LOMBOK_TO_STRING.contains(ann.getSimpleName())
                && (ann.getTypeNode().getText().toString().startsWith("lombok.")
                    || node.getRoot().children(net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration.class)
                        .any(i -> "lombok".equals(i.getImportedName())
                            || ("lombok." + ann.getSimpleName()).equals(i.getImportedName())))) {
                return true;
            }
        }
        return false;
    }

    private ASTMethodDeclaration findToStringMethod(ASTClassDeclaration node) {
        for (ASTMethodDeclaration method : node.getDeclarations(ASTMethodDeclaration.class).toList()) {
            if ("toString".equals(method.getName()) && method.getArity() == 0
                && method.hasVisibility(ModifierOwner.Visibility.V_PUBLIC)
                && !method.hasModifiers(JModifier.STATIC)) {
                return method;
            }
        }
        return null;
    }

    private boolean callsSuperToString(ASTMethodDeclaration method) {
        if (method.getBody() == null) {
            return false;
        }
        return method.getBody().descendants(ASTMethodCall.class).any(call ->
            "toString".equals(call.getMethodName())
                && call instanceof net.sourceforge.pmd.lang.java.ast.QualifiableExpression
                && ((net.sourceforge.pmd.lang.java.ast.QualifiableExpression) call).getQualifier() instanceof ASTSuperExpression);
    }
}
