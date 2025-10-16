package io.arenadata.tools.ssl_props_starter;
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

import lombok.Setter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * An implementation of {@link EnvironmentPostProcessor} that processes SSL-related properties
 * from the {@link Environment} and updates the system properties accordingly. This processor is
 * intended to facilitate SSL configuration by allowing properties to be specified in the
 * environment and programmatically applied at runtime.
 * <p>
 * The processing order is intentionally set higher than default to allow SSL settings to be
 * processed after other configurations, such as those related to vaults, if applicable.
 * <p>
 * Configuration options:
 * - ssl.props.enabled: Enables or disables the processor. Default is false.
 * - ssl.props.override: If true, clears pre-existing SSL system properties before applying new ones. Default is false.
 * - ssl.props.bundle: Specifies a predefined SSL bundle configuration to apply. Default is null.
 * <p>
 * SSL-related system properties that can be processed:
 * - javax.net.ssl.trustStore
 * - javax.net.ssl.trustStorePassword
 * - javax.net.ssl.trustStoreType
 * - javax.net.ssl.keyStore
 * - javax.net.ssl.keyStorePassword
 * - javax.net.ssl.keyStoreType
 * - javax.net.ssl.keyPassword
 */
@Setter
public class SslPropsEnvironmentPostProcessor
        implements EnvironmentPostProcessor, Ordered {

    // Value 11 is chosen to ensure SSL settings are applied after vault properties configuration
    // when spring-cloud-starter-vault-config is present in the project
    private static final int DEFAULT_ORDER = Ordered.HIGHEST_PRECEDENCE + 11;
    private static final String PREFIX = "ssl.props";
    private int order = DEFAULT_ORDER;

    /**
     * Default constructor for the {@code SslPropsEnvironmentPostProcessor} class.
     */
    public SslPropsEnvironmentPostProcessor() {
    }

    @Override
    public int getOrder() {
        return order;
    }

    /**
     * Processes the given {@link ConfigurableEnvironment} and updates system properties for SSL configuration.
     * Enables or disables SSL property processing based on a configurable flag, clears existing properties if required,
     * and binds SSL properties from the environment to system properties. Additionally, processes SSL bundle
     * configurations when specified.
     *
     * @param env the {@link ConfigurableEnvironment} to process, containing SSL-related properties
     * @param app the {@link SpringApplication} instance from which the environment is derived
     */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env,
                                       SpringApplication app) {

        // Check if SSL property processing is enabled, default is false
        Boolean enabled = env.getProperty(PREFIX + ".enabled", Boolean.class, false);
        if (!enabled) {
            return;
        }

        // Check if existing system properties should be overridden
        // If true, clear all existing SSL system properties
        boolean override = env.getProperty(PREFIX + ".override", Boolean.class, false);
        if (override) {
            System.clearProperty("javax.net.ssl.trustStore");
            System.clearProperty("javax.net.ssl.trustStorePassword");
            System.clearProperty("javax.net.ssl.trustStoreType");
            System.clearProperty("javax.net.ssl.keyStore");
            System.clearProperty("javax.net.ssl.keyStorePassword");
            System.clearProperty("javax.net.ssl.keyStoreType");
            System.clearProperty("javax.net.ssl.keyPassword");
        }
        Map<String, String> toSet = new HashMap<>();
        // Bind trust store related properties from environment to system properties
        bindBlock(env, toSet,
                "javax.net.ssl.trustStore",
                "javax.net.ssl.trustStorePassword",
                "javax.net.ssl.trustStoreType");

        // Bind key store-related properties from environment to system properties
        bindBlock(env, toSet,
                "javax.net.ssl.keyStore",
                "javax.net.ssl.keyStorePassword",
                "javax.net.ssl.keyStoreType",
                "javax.net.ssl.keyPassword");

        // Process SSL bundle configuration if specified
        String bundle = env.getProperty(PREFIX + ".bundle");
        if (StringUtils.hasText(bundle)) {
            String base = "spring.ssl.bundle.jks." + bundle + ".";
            putIfPresent(env, toSet,
                    base + "trustStore", "javax.net.ssl.trustStore");
            putIfPresent(env, toSet,
                    base + "trustStorePassword", "javax.net.ssl.trustStorePassword");
            putIfPresent(env, toSet,
                    base + "trustStoreType", "javax.net.ssl.trustStoreType");

            putIfPresent(env, toSet,
                    base + "keyStore", "javax.net.ssl.keyStore");
            putIfPresent(env, toSet,
                    base + "keyStorePassword", "javax.net.ssl.keyStorePassword");
            putIfPresent(env, toSet,
                    base + "keyStoreType", "javax.net.ssl.keyStoreType");
            putIfPresent(env, toSet,
                    base + "keyPassword", "javax.net.ssl.keyPassword");
        }

        // Set system properties for all collected SSL configurations
        // Skip empty values and existing properties unless override is true
        toSet.forEach((k, v) -> {
            if (!StringUtils.hasText(v)) return;
            if (!override && System.getProperty(k) != null) return;
            String propertyValue = resolveLocation(v);
            System.setProperty(k, propertyValue);
        });
    }

    private void bindBlock(Environment env, Map<String, String> map, String... keys) {
        String propertyPrefix = PREFIX + ".";
        for (String key : keys) {
            String leaf = key.substring(key.lastIndexOf('.') + 1);
            Stream.of(leaf, toKebabCase(leaf)).forEach(l -> putIfPresent(env, map, propertyPrefix + l, key));
        }
    }

    /**
     * Converts the provided string into kebab-case format. Uppercase letters in the input
     * string are converted to lowercase and prefixed with a hyphen, starting from the
     * second uppercase letter in the string.
     *
     * @param leaf the input string to be converted to kebab-case
     * @return the kebab-case representation of the input string
     */
    private String toKebabCase(String leaf) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < leaf.length(); i++) {
            char c = leaf.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) sb.append('-');
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void putIfPresent(Environment env, Map<String, String> map,
                              String propKey, String sysKey) {
        String val = env.getProperty(propKey);
        if (StringUtils.hasText(val)) {
            map.put(sysKey, val);
        }
    }

    private String resolveLocation(String value) {
        if (value.startsWith("file:")) return value.substring("file:".length());
        if (!value.startsWith("classpath:")) return value;
        String path = value.substring("classpath:".length());
        var url = Thread.currentThread().getContextClassLoader()
                .getResource(path);
        if (url == null) return value;
        try {
            return url.toURI().getPath();
        } catch (Exception ex) {
            return value;
        }
    }
}

