package com.gacfox.p4c.pmd.internal.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads rule descriptions and violation messages from XML property bundles.
 */
public final class I18nResources {

    private static final String DEFAULT_LANGUAGE = "zh";
    private static final Map<Locale, Properties> BUNDLES = new ConcurrentHashMap<>();
    private static volatile Locale currentLocale = resolveLocale();

    private I18nResources() {
    }

    private static Locale resolveLocale() {
        String lang = System.getProperty("p4c.pmd.language",
                System.getProperty("pmd.language", DEFAULT_LANGUAGE));
        return "en".equalsIgnoreCase(lang) ? Locale.ENGLISH : Locale.SIMPLIFIED_CHINESE;
    }

    public static synchronized void changeLanguage(String language) {
        currentLocale = "en".equalsIgnoreCase(language) ? Locale.ENGLISH : Locale.SIMPLIFIED_CHINESE;
    }

    public static String getMessage(String key) {
        if (key == null || key.isEmpty()) {
            return "";
        }
        String value = load(currentLocale).getProperty(key);
        if (value == null && !Locale.SIMPLIFIED_CHINESE.equals(currentLocale)) {
            value = load(Locale.SIMPLIFIED_CHINESE).getProperty(key);
        }
        return value == null ? key : value.trim();
    }

    public static String format(String key, Object... args) {
        String template = getMessage(key);
        return args == null || args.length == 0 ? template : String.format(template, args);
    }

    private static Properties load(Locale locale) {
        Properties cached = BUNDLES.get(locale);
        if (cached != null) {
            return cached;
        }
        Properties props = new Properties();
        String resource = locale.getLanguage().startsWith("en") ? "messages_en.xml" : "messages.xml";
        ClassLoader cl = I18nResources.class.getClassLoader();
        try (InputStream in = cl.getResourceAsStream(resource)) {
            if (in != null) {
                props.loadFromXML(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load i18n bundle " + resource, e);
        }
        BUNDLES.put(locale, props);
        return props;
    }
}
