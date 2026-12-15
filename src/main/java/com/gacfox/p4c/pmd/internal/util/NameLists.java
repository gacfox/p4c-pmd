package com.gacfox.p4c.pmd.internal.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.HashSet;

/**
 * Typed access to rule whitelist/blacklist constants in namelist.properties.
 */
public final class NameLists {

    private static final Properties PROPERTIES = load();
    private static final Gson GSON = new Gson();

    private NameLists() {
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = NameLists.class.getClassLoader().getResourceAsStream("namelist.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load namelist.properties", e);
        }
        return props;
    }

    public static List<String> getList(String key) {
        String json = PROPERTIES.getProperty(key);
        if (json == null) {
            return Collections.emptyList();
        }
        return GSON.fromJson(json, new TypeToken<List<String>>() { }.getType());
    }

    public static Set<String> getSet(String key) {
        return new HashSet<>(getList(key));
    }

    public static <K, V> Map<K, V> getMap(String key, Class<K> keyClass, Class<V> valueClass) {
        String json = PROPERTIES.getProperty(key);
        if (json == null) {
            return Collections.emptyMap();
        }
        java.lang.reflect.Type type = TypeToken.getParameterized(Map.class, keyClass, valueClass).getType();
        return GSON.fromJson(json, type);
    }
}
