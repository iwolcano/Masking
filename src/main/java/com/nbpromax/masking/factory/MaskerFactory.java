package com.nbpromax.masking.factory;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.contract.Masker;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ConfigurationBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class MaskerFactory {

    private static final Logger log = LoggerFactory.getLogger(MaskerFactory.class);

    private static volatile MaskerFactory instance;

    private final String basePackage = "com.nbpromax.masking";

    /**
     * type / alias -> Masker class
     */
    private final Map<String, Class<? extends Masker>> maskerClasses =
            new ConcurrentHashMap<>();

    /**
     * configJson -> Configuration
     */
    private final Map<String, Configuration> configCache =
            new ConcurrentHashMap<>();

    /**
     * type@configHash -> Masker instance
     */
    private final Map<String, Masker> maskerCache =
            new ConcurrentHashMap<>();

    private MaskerFactory() {
        loadByReflections();
    }

    public static MaskerFactory getInstance() {
        if (instance == null) {
            synchronized (MaskerFactory.class) {
                if (instance == null) {
                    instance = new MaskerFactory();
                    log.info(
                            "MaskerFactory initialized, total maskers: {}, types: {}",
                            instance.maskerClasses.size(),
                            instance.listMaskers()
                    );
                }
            }
        }
        return instance;
    }

    private void loadByReflections() {

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        log.info("Loading Masker via Reflections (annotated only), classLoader={}", cl);

        Reflections reflections = new Reflections(
                new ConfigurationBuilder()
                        .addClassLoaders(cl)
                        .forPackage(basePackage)
                        .setScanners(
                                Scanners.TypesAnnotated   // 只关心注解
                        )
        );

        Set<Class<?>> annotatedTypes =
                reflections.getTypesAnnotatedWith(MaskerType.class);

        int implCount = 0;
        int typeCountBefore = maskerClasses.size();

        for (Class<?> implClass : annotatedTypes) {

            // 必须是 Masker 的实现
            if (!Masker.class.isAssignableFrom(implClass)) {
                log.warn(
                        "Class annotated with @MaskerType but not implementing Masker: {}",
                        implClass.getName()
                );
                continue;
            }

            // 跳过接口 / 抽象类
            if (implClass.isInterface()
                    || Modifier.isAbstract(implClass.getModifiers())) {
                continue;
            }

            @SuppressWarnings("unchecked")
            Class<? extends Masker> maskerClass =
                    (Class<? extends Masker>) implClass;

            MaskerType annotation = maskerClass.getAnnotation(MaskerType.class);

            // 主 type
            register(annotation.value(), maskerClass);

            // aliases
            for (String alias : annotation.aliases()) {
                register(alias, maskerClass);
            }

            implCount++;
            log.info("Loaded masker via Reflections: {}", maskerClass.getName());
        }

        int typeCountAfter = maskerClasses.size();

        if (implCount == 0) {
            throw new IllegalStateException(
                    "No Masker implementations found with @MaskerType"
            );
        }

        log.info(
                "Reflections loaded {} masker implementations, registered {} types (new {})",
                implCount,
                typeCountAfter,
                typeCountAfter - typeCountBefore
        );
    }



    private void register(String type, Class<? extends Masker> clazz) {
        String key = type.toLowerCase();

        Class<? extends Masker> old = maskerClasses.putIfAbsent(key, clazz);
        if (old != null && old != clazz) {
            throw new IllegalStateException(
                    "Duplicate masker type: " + key +
                            ", " + old.getName() +
                            " vs " + clazz.getName()
            );
        }
    }

    // ================= API =================

    /**
     * 对外统一入口（推荐用这个）
     */
    public Masker getMasker(String type, String configJson) {
        if (type == null) {
            throw new IllegalArgumentException("Masker type is null");
        }

        String key = type.toLowerCase();

        Class<? extends Masker> clazz = maskerClasses.get(key);
        if (clazz == null) {
            throw new IllegalArgumentException("Unsupported masker type: " + type);
        }

        String json = (configJson == null || configJson.isEmpty())
                ? "{}"
                : configJson;

        // Configuration 缓存
        Configuration config = configCache.computeIfAbsent(
                json,
                Configuration::from
        );

        String cacheKey = key + "@" + config.hashCode();

        // Masker 缓存
        return maskerCache.computeIfAbsent(cacheKey, k -> {
            try {
                return clazz
                        .getConstructor(Configuration.class)
                        .newInstance(config);
            } catch (Exception e) {
                throw new RuntimeException(
                        "Failed to instantiate masker: " + type, e
                );
            }
        });
    }

    /**
     * 可用 masker 类型（含 alias）
     */
    public Set<String> listMaskers() {
        return Collections.unmodifiableSet(maskerClasses.keySet());
    }
}
