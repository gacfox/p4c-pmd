package com.gacfox.p4c.pmd.internal.ast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.sourceforge.pmd.lang.ast.Node;
import net.sourceforge.pmd.lang.ast.NodeStream;
import net.sourceforge.pmd.lang.java.ast.ASTArgumentList;
import net.sourceforge.pmd.lang.java.ast.ASTAssignableExpr;
import net.sourceforge.pmd.lang.java.ast.ASTExpression;
import net.sourceforge.pmd.lang.java.ast.ASTFieldDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTMethodCall;
import net.sourceforge.pmd.lang.java.ast.ASTVariableId;
import net.sourceforge.pmd.lang.java.ast.InvocationNode;
import net.sourceforge.pmd.lang.java.ast.QualifiableExpression;
import net.sourceforge.pmd.lang.java.ast.TypeNode;
import net.sourceforge.pmd.lang.java.symbols.JClassSymbol;
import net.sourceforge.pmd.lang.java.symbols.JVariableSymbol;
import net.sourceforge.pmd.lang.java.types.JArrayType;
import net.sourceforge.pmd.lang.java.types.JClassType;
import net.sourceforge.pmd.lang.java.types.JPrimitiveType;
import net.sourceforge.pmd.lang.java.types.JTypeMirror;
import net.sourceforge.pmd.lang.java.types.TypeSystem;

/**
 * Clean PMD 7 AST and type-system helpers.
 */
public final class JavaAstUtils {

    private JavaAstUtils() {
    }

    public static JTypeMirror typeOf(TypeNode node) {
        return node == null ? null : node.getTypeMirror();
    }

    public static boolean isKnownType(JTypeMirror type) {
        if (type == null) {
            return false;
        }
        TypeSystem ts = type.getTypeSystem();
        return !type.equals(ts.UNKNOWN) && !type.equals(ts.ERROR) && !type.equals(ts.NO_TYPE);
    }

    public static String canonicalName(JTypeMirror type) {
        if (type instanceof JClassType) {
            JClassSymbol symbol = ((JClassType) type).getSymbol();
            return symbol.isUnresolved() ? null : symbol.getCanonicalName();
        }
        return null;
    }

    public static boolean isType(JTypeMirror actual, Class<?> expected) {
        String name = canonicalName(actual);
        return name != null && name.equals(expected.getCanonicalName());
    }

    public static boolean isType(TypeNode node, Class<?> expected) {
        return isType(typeOf(node), expected);
    }

    public static boolean isType(TypeNode node, String expectedCanonicalName) {
        String actual = canonicalName(typeOf(node));
        return actual != null && actual.equals(expectedCanonicalName);
    }

    public static boolean isAnyType(TypeNode node, Class<?>... expected) {
        for (Class<?> c : expected) {
            if (isType(node, c)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPrimitive(TypeNode node, JPrimitiveType.PrimitiveTypeKind... kinds) {
        JTypeMirror type = typeOf(node);
        if (type == null || !type.isPrimitive()) {
            return false;
        }
        if (kinds.length == 0) {
            return true;
        }
        for (JPrimitiveType.PrimitiveTypeKind kind : kinds) {
            if (type.isPrimitive(kind)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isBoxedPrimitive(TypeNode node) {
        JTypeMirror type = typeOf(node);
        return type != null && type.isBoxedPrimitive();
    }

    public static boolean isArrayOf(TypeNode node, Class<?> componentClass) {
        JTypeMirror type = typeOf(node);
        return type instanceof JArrayType && isType(((JArrayType) type).getComponentType(), componentClass);
    }

    public static boolean isSubtypeOf(TypeNode node, Class<?> superType) {
        JTypeMirror type = typeOf(node);
        if (!isKnownType(type)) {
            return false;
        }
        TypeSystem ts = type.getTypeSystem();
        JClassSymbol symbol = ts.getClassSymbol(superType);
        JTypeMirror target = symbol == null ? null : ts.declaration(symbol);
        return target != null && type.isSubtypeOf(target);
    }

    public static ASTVariableId resolveVariable(Node node) {
        if (node instanceof ASTVariableId) {
            return (ASTVariableId) node;
        }
        if (node instanceof ASTAssignableExpr.ASTNamedReferenceExpr) {
            JVariableSymbol symbol = ((ASTAssignableExpr.ASTNamedReferenceExpr) node).getReferencedSym();
            return symbol == null ? null : symbol.tryGetNode();
        }
        return null;
    }

    public static boolean isMethodCall(ASTMethodCall call, String methodName) {
        return call != null && methodName.equals(call.getMethodName());
    }

    public static ASTExpression getQualifier(ASTMethodCall call) {
        return call instanceof QualifiableExpression ? ((QualifiableExpression) call).getQualifier() : null;
    }

    public static List<ASTExpression> getArguments(InvocationNode invocation) {
        ASTArgumentList list = invocation.getArguments();
        return list == null ? new ArrayList<ASTExpression>() : list.toList();
    }

    public static <T extends Node> T firstAncestor(Node node, Class<T> type) {
        return node.ancestors(type).firstOpt().orElse(null);
    }

    public static boolean hasAnyAncestor(Node node, Class<? extends Node>... types) {
        return node.ancestors().any(n -> Arrays.stream(types).anyMatch(t -> t.isInstance(n)));
    }

    public static boolean isSelfOrDescendant(Node node, Node ancestor) {
        if (node == ancestor) {
            return true;
        }
        return node != null && ancestor != null && node.ancestors().any(n -> n == ancestor);
    }

    public static <T extends Node> NodeStream<T> descendantsAndSelf(Node node, Class<T> type) {
        NodeStream<T> descendants = node.descendants(type);
        return type.isInstance(node) ? descendants.append(NodeStream.of(type.cast(node))) : descendants;
    }

    public static boolean isConstantReference(Node node) {
        ASTVariableId var = resolveVariable(node);
        return var != null && var.isField() && var.getSymbol() != null && var.getSymbol().isFinal();
    }

    public static String variableNameOf(ASTFieldDeclaration field) {
        ASTVariableId id = field.descendants(ASTVariableId.class).firstOpt().orElse(null);
        return id == null ? null : id.getName();
    }

    public static boolean isSameVariable(Node left, Node right) {
        ASTVariableId l = resolveVariable(left);
        ASTVariableId r = resolveVariable(right);
        return l != null && l == r;
    }
}
