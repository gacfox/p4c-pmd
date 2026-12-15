package com.gacfox.p4c.pmd.internal.util;

import net.sourceforge.pmd.lang.java.ast.ASTAnnotation;
import net.sourceforge.pmd.lang.java.ast.ASTCompilationUnit;
import net.sourceforge.pmd.lang.java.ast.ASTImportDeclaration;
import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;
import net.sourceforge.pmd.lang.java.symbols.JClassSymbol;
import net.sourceforge.pmd.lang.java.types.JTypeMirror;

import java.util.Arrays;
import java.util.List;

/**
 * Detects generated source files (e.g. MapStruct, Lombok, Dagger, JAXB).
 */
public final class GeneratedCodeUtils {

    private static final List<String> GENERATED_ANNOTATIONS = Arrays.asList(
            "javax.annotation.Generated",
            "javax.annotation.processing.Generated",
            "lombok.Generated"
    );

    private GeneratedCodeUtils() {
    }

    public static boolean isGenerated(ASTCompilationUnit unit) {
        for (ASTTypeDeclaration type : unit.descendants(ASTTypeDeclaration.class).toList()) {
            for (ASTAnnotation annotation : type.getDeclaredAnnotations().toList()) {
                if (isGeneratedAnnotation(annotation)) {
                    return true;
                }
            }
        }
        for (ASTImportDeclaration importDecl : unit.children(ASTImportDeclaration.class).toList()) {
            String imported = importDecl.getImportedName();
            if ("lombok".equals(imported) && hasLombokGeneratedAnnotation(unit)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasLombokGeneratedAnnotation(ASTCompilationUnit unit) {
        for (ASTAnnotation annotation : unit.descendants(ASTAnnotation.class).toList()) {
            if ("Generated".equals(annotation.getSimpleName())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGeneratedAnnotation(ASTAnnotation annotation) {
        JTypeMirror mirror = annotation.getTypeMirror();
        if (mirror instanceof net.sourceforge.pmd.lang.java.types.JClassType) {
            JClassSymbol symbol = ((net.sourceforge.pmd.lang.java.types.JClassType) mirror).getSymbol();
            if (!symbol.isUnresolved() && GENERATED_ANNOTATIONS.contains(symbol.getCanonicalName())) {
                return true;
            }
        }
        String simple = annotation.getSimpleName();
        return "Generated".equals(simple) && unitHasGeneratedImport(annotation);
    }

    private static boolean unitHasGeneratedImport(ASTAnnotation annotation) {
        ASTCompilationUnit unit = annotation.getRoot();
        for (ASTImportDeclaration importDecl : unit.children(ASTImportDeclaration.class).toList()) {
            String name = importDecl.getImportedName();
            if (GENERATED_ANNOTATIONS.contains(name) || "javax.annotation.processing.*".equals(name)
                    || "javax.annotation.*".equals(name) || "lombok.*".equals(name)) {
                return true;
            }
        }
        return false;
    }
}
