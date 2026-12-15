package com.gacfox.p4c.pmd.rule.set;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import net.sourceforge.pmd.lang.java.ast.ASTConstructorCall;
import net.sourceforge.pmd.lang.java.ast.ASTMethodDeclaration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * HashMap / ConcurrentHashMap initialized inside a method should specify an initial capacity.
 */
public class CollectionInitShouldAssignCapacityRule extends AbstractP4cJavaRule {

    private static final Set<String> COLLECTION_TYPES = new HashSet<>(Arrays.asList(
            "java.util.HashMap", "java.util.concurrent.ConcurrentHashMap"
    ));

    @Override
    public Object visit(ASTConstructorCall node, Object data) {
        String canonical = JavaAstUtils.canonicalName(node.getTypeMirror());
        String simpleName = node.getTypeNode().getSimpleName();
        boolean matches = (canonical != null && COLLECTION_TYPES.contains(canonical))
                || "HashMap".equals(simpleName) || "ConcurrentHashMap".equals(simpleName);
        if (matches && node.getArguments().isEmpty()
                && JavaAstUtils.firstAncestor(node, ASTMethodDeclaration.class) != null) {
            report(data, node.getArguments(), "java.set.CollectionInitShouldAssignCapacityRule.violation.msg", simpleName);
        }
        return super.visit(node, data);
    }
}
