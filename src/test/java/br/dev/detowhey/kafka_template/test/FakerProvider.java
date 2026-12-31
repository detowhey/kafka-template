package br.dev.detowhey.kafka_template.test;

import net.datafaker.Faker;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class FakerProvider {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("pt-BR");
    private static final Map<Locale, Faker> INSTANCES = new ConcurrentHashMap<>();

    private FakerProvider() {
        throw new UnsupportedOperationException("A utility class should not be instantiated.");
    }

    public static Faker getInstance() {
        return getInstance(DEFAULT_LOCALE);
    }

    public static Faker getInstance(Locale locale) {
        Objects.requireNonNull(locale, "Local cannot be null");
        return INSTANCES.computeIfAbsent(locale, Faker::new);
    }
}
