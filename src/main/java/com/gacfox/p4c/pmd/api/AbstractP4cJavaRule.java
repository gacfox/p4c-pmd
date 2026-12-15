package com.gacfox.p4c.pmd.api;

import com.gacfox.p4c.pmd.internal.i18n.I18nResources;
import com.gacfox.p4c.pmd.internal.util.GeneratedCodeUtils;
import net.sourceforge.pmd.lang.ast.Node;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.rule.AbstractJavaRule;

/**
 * Base class for P4C Java rules with built-in i18n and generated-code filtering.
 */
public abstract class AbstractP4cJavaRule extends AbstractJavaRule {

    @Override
    public void setDescription(String description) {
        super.setDescription(I18nResources.getMessage(description));
    }

    @Override
    public void setMessage(String message) {
        super.setMessage(I18nResources.getMessage(message));
    }

    @Override
    public Object visit(ASTCompilationUnit node, Object data) {
        if (GeneratedCodeUtils.isGenerated(node)) {
            return data;
        }
        return super.visit(node, data);
    }

    protected void report(Object data, Node node, String messageKey, Object... args) {
        String message = I18nResources.format(messageKey, args);
        asCtx(data).addViolationWithMessage(node, message);
    }

    protected void reportAt(Object data, Node node, net.sourceforge.pmd.lang.document.FileLocation location,
                            String messageKey, Object... args) {
        String message = I18nResources.format(messageKey, args);
        asCtx(data).addViolationWithPosition(node, node.getAstInfo(), location, message);
    }
}
