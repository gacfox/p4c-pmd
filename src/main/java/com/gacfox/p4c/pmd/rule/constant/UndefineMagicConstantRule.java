package com.gacfox.p4c.pmd.rule.constant;

import com.gacfox.p4c.pmd.api.AbstractP4cJavaRule;
import com.gacfox.p4c.pmd.internal.ast.JavaAstUtils;
import com.gacfox.p4c.pmd.internal.util.NameLists;
import java.util.Set;
import net.sourceforge.pmd.lang.java.ast.ASTBooleanLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTCharLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTForStatement;
import net.sourceforge.pmd.lang.java.ast.ASTIfStatement;
import net.sourceforge.pmd.lang.java.ast.ASTLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTNullLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTNumericLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTStringLiteral;
import net.sourceforge.pmd.lang.java.ast.ASTWhileStatement;

/**
 * Magic values, except for predefined constants, are forbidden in coding.
 * Preserves the original p3c behavior: literals directly in non-loop if/for/while conditions.
 */
public class UndefineMagicConstantRule extends AbstractP4cJavaRule {

    private static final Set<String> LITERAL_WHITE_LIST =
        NameLists.getSet("UndefineMagicConstantRule_LITERAL_WHITE_LIST");

    @Override
    public Object visit(ASTBooleanLiteral node, Object data) {
        return checkLiteral(node, data);
    }

    @Override
    public Object visit(ASTNullLiteral node, Object data) {
        return checkLiteral(node, data);
    }

    @Override
    public Object visit(ASTNumericLiteral node, Object data) {
        return checkLiteral(node, data);
    }

    @Override
    public Object visit(ASTCharLiteral node, Object data) {
        return checkLiteral(node, data);
    }

    @Override
    public Object visit(ASTStringLiteral node, Object data) {
        return checkLiteral(node, data);
    }

    private Object checkLiteral(ASTLiteral node, Object data) {
        String image = node.getImage();
        if (image == null || node instanceof ASTBooleanLiteral || node instanceof ASTNullLiteral
            || LITERAL_WHITE_LIST.contains(image)) {
            return visitNode(node, data);
        }
        if (isInCondition(node)) {
            report(data, node, "java.constant.UndefineMagicConstantRule.violation.msg", image.replace("{", "'{"));
        }
        return visitNode(node, data);
    }

    private boolean isInCondition(ASTLiteral literal) {
        ASTIfStatement ifStmt = JavaAstUtils.firstAncestor(literal, ASTIfStatement.class);
        if (ifStmt != null && literal.getBeginLine() == ifStmt.getBeginLine()) {
            return JavaAstUtils.firstAncestor(literal, ASTForStatement.class) == null
                && JavaAstUtils.firstAncestor(literal, ASTWhileStatement.class) == null;
        }
        ASTForStatement forStmt = JavaAstUtils.firstAncestor(literal, ASTForStatement.class);
        if (forStmt != null && literal.getBeginLine() == forStmt.getBeginLine()) {
            return true;
        }
        ASTWhileStatement whileStmt = JavaAstUtils.firstAncestor(literal, ASTWhileStatement.class);
        return whileStmt != null && literal.getBeginLine() == whileStmt.getBeginLine();
    }
}
