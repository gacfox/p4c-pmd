package com.gacfox.p4c.pmd.internal.util;

import net.sourceforge.pmd.lang.java.ast.ASTTypeDeclaration;

import java.util.List;

/**
 * Utilities for identifying Alibaba-style POJOs (DO / BO / DTO / VO / DAO).
 */
public final class PojoUtils {

    private static final List<String> POJO_SUFFIXES =
            NameLists.getList("PojoMustOverrideToStringRule_POJO_SUFFIX_SET");

    private PojoUtils() {
    }

    public static boolean isPojo(String className) {
        if (className == null) {
            return false;
        }
        for (String suffix : POJO_SUFFIXES) {
            if (className.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPojo(ASTTypeDeclaration type) {
        // Records, interfaces, enums and annotations are not traditional JavaBean POJOs
        return type != null && type.isRegularClass() && isPojo(type.getSimpleName());
    }
}
