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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SslPropsEnvironmentPostProcessorTest {

    @BeforeEach
    void setUp() {
        // Clear all SSL-related system properties before each test
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.keyPassword");
    }

    /**
     * Ensures that when the ssl.props.enabled property is set to false,
     * no modifications are made to system properties.
     */
    @Test
    void testPostProcessEnvironmentWithSslDisabled() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(false);

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertNull(System.getProperty("javax.net.ssl.trustStore"));
        assertNull(System.getProperty("javax.net.ssl.keyStore"));
    }

    /**
     * Tests that SSL properties are cleared when ssl.props.override is set to true.
     */
    @Test
    void testPostProcessEnvironmentWithOverrideEnabled() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        // Set initial SSL-related system properties
        System.setProperty("javax.net.ssl.trustStore", "existingTrustStore");
        System.setProperty("javax.net.ssl.keyStore", "existingKeyStore");

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertNull(System.getProperty("javax.net.ssl.trustStore"));
        assertNull(System.getProperty("javax.net.ssl.keyStore"));
    }

    /**
     * Tests that SSL properties are set correctly based on environment values.
     */
    @Test
    void testPostProcessEnvironmentWithSslEnabled() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(false);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("testTrustStore");
        Mockito.when(env.getProperty("ssl.props.trust-store-password")).thenReturn("testTrustPassword");
        Mockito.when(env.getProperty("ssl.props.trust-store-type")).thenReturn("JKS");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("testTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertEquals("testTrustPassword", System.getProperty("javax.net.ssl.trustStorePassword"));
        assertEquals("JKS", System.getProperty("javax.net.ssl.trustStoreType"));
    }

    /**
     * Ensures that SSL bundle configuration is correctly applied and overrides default settings.
     */
    @Test
    void testPostProcessEnvironmentWithBundleProvided() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.bundle")).thenReturn("prod");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.prod.trustStore")).thenReturn("bundleTrustStore");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.prod.trustStorePassword")).thenReturn("bundleTrustStorePassword");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("bundleTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertEquals("bundleTrustStorePassword", System.getProperty("javax.net.ssl.trustStorePassword"));
    }

    /**
     * Verifies that existing system properties are not overridden unless explicitly allowed.
     */
    @Test
    void testPostProcessEnvironmentWithoutOverride() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        System.setProperty("javax.net.ssl.trustStore", "existingTrustStore");

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(false);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("newTrustStore");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("existingTrustStore", System.getProperty("javax.net.ssl.trustStore"));
    }

    /**
     * Validates that the toKebabCase method transforms string to expected kebab-case.
     */
    @Test
    void testToKebabCaseConversion() throws Exception {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();

        var toKebabCaseMethod = SslPropsEnvironmentPostProcessor.class.getDeclaredMethod("toKebabCase", String.class);
        toKebabCaseMethod.setAccessible(true);

        assertEquals("trust-store-password", toKebabCaseMethod.invoke(processor, "trustStorePassword"));
        assertEquals("key-store", toKebabCaseMethod.invoke(processor, "keyStore"));
    }

    /**
     * Ensures that empty or invalid property values are ignored during processing.
     */
    @Test
    void testPostProcessEnvironmentWithEmptyValues() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);
        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("");
        Mockito.when(env.getProperty("ssl.props.trust-store-type")).thenReturn(null);

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertNull(System.getProperty("javax.net.ssl.trustStore"));
        assertNull(System.getProperty("javax.net.ssl.trustStoreType"));
    }

    /**
     * Tests that keyStore properties are correctly set from environment.
     */
    @Test
    void testPostProcessEnvironmentWithKeyStoreProperties() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.key-store")).thenReturn("testKeyStore");
        Mockito.when(env.getProperty("ssl.props.key-store-password")).thenReturn("testKeyStorePassword");
        Mockito.when(env.getProperty("ssl.props.key-store-type")).thenReturn("PKCS12");
        Mockito.when(env.getProperty("ssl.props.key-password")).thenReturn("testKeyPassword");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("testKeyStore", System.getProperty("javax.net.ssl.keyStore"));
        assertEquals("testKeyStorePassword", System.getProperty("javax.net.ssl.keyStorePassword"));
        assertEquals("PKCS12", System.getProperty("javax.net.ssl.keyStoreType"));
        assertEquals("testKeyPassword", System.getProperty("javax.net.ssl.keyPassword"));
    }

    /**
     * Tests that both trustStore and keyStore properties can be set simultaneously.
     */
    @Test
    void testPostProcessEnvironmentWithBothTrustStoreAndKeyStore() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("testTrustStore");
        Mockito.when(env.getProperty("ssl.props.trust-store-password")).thenReturn("trustPass");
        Mockito.when(env.getProperty("ssl.props.key-store")).thenReturn("testKeyStore");
        Mockito.when(env.getProperty("ssl.props.key-store-password")).thenReturn("keyPass");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("testTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertEquals("trustPass", System.getProperty("javax.net.ssl.trustStorePassword"));
        assertEquals("testKeyStore", System.getProperty("javax.net.ssl.keyStore"));
        assertEquals("keyPass", System.getProperty("javax.net.ssl.keyStorePassword"));
    }

    /**
     * Tests that camelCase property names are also supported alongside kebab-case.
     */
    @Test
    void testPostProcessEnvironmentWithCamelCaseProperties() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.trustStore")).thenReturn("camelCaseTrustStore");
        Mockito.when(env.getProperty("ssl.props.keyStore")).thenReturn("camelCaseKeyStore");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("camelCaseTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertEquals("camelCaseKeyStore", System.getProperty("javax.net.ssl.keyStore"));
    }

    /**
     * Tests that bundle properties override direct properties when both are present.
     */
    @Test
    void testPostProcessEnvironmentBundleOverridesDirectProperties() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("directTrustStore");
        Mockito.when(env.getProperty("ssl.props.bundle")).thenReturn("prod");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.prod.trustStore")).thenReturn("bundleTrustStore");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        // Bundle properties should override direct properties
        assertEquals("bundleTrustStore", System.getProperty("javax.net.ssl.trustStore"));
    }

    /**
     * Tests that complete bundle configuration is applied correctly.
     */
    @Test
    void testPostProcessEnvironmentWithCompleteBundleConfiguration() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.bundle")).thenReturn("myBundle");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.trustStore")).thenReturn("bundleTrustStore");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.trustStorePassword")).thenReturn("bundleTrustPass");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.trustStoreType")).thenReturn("JKS");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.keyStore")).thenReturn("bundleKeyStore");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.keyStorePassword")).thenReturn("bundleKeyPass");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.keyStoreType")).thenReturn("PKCS12");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.myBundle.keyPassword")).thenReturn("bundleKeyPassword");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("bundleTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertEquals("bundleTrustPass", System.getProperty("javax.net.ssl.trustStorePassword"));
        assertEquals("JKS", System.getProperty("javax.net.ssl.trustStoreType"));
        assertEquals("bundleKeyStore", System.getProperty("javax.net.ssl.keyStore"));
        assertEquals("bundleKeyPass", System.getProperty("javax.net.ssl.keyStorePassword"));
        assertEquals("PKCS12", System.getProperty("javax.net.ssl.keyStoreType"));
        assertEquals("bundleKeyPassword", System.getProperty("javax.net.ssl.keyPassword"));
    }

    /**
     * Tests that resolveLocation correctly handles file: prefix.
     */
    @Test
    void testResolveLocationWithFilePrefix() throws Exception {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        var method = SslPropsEnvironmentPostProcessor.class.getDeclaredMethod("resolveLocation", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(processor, "file:/path/to/keystore.jks");
        assertEquals("/path/to/keystore.jks", result);
    }

    /**
     * Tests that resolveLocation returns value as-is when no prefix is present.
     */
    @Test
    void testResolveLocationWithoutPrefix() throws Exception {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        var method = SslPropsEnvironmentPostProcessor.class.getDeclaredMethod("resolveLocation", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(processor, "/absolute/path/keystore.jks");
        assertEquals("/absolute/path/keystore.jks", result);
    }

    /**
     * Tests that getOrder returns the correct default order value.
     */
    @Test
    void testGetOrder() {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        assertEquals(org.springframework.core.Ordered.HIGHEST_PRECEDENCE + 11, processor.getOrder());
    }

    /**
     * Tests that setOrder correctly updates the order value.
     */
    @Test
    void testSetOrder() {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.setOrder(100);
        assertEquals(100, processor.getOrder());
    }

    /**
     * Tests that bundle with empty name is handled gracefully.
     */
    @Test
    void testPostProcessEnvironmentWithEmptyBundleName() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.bundle")).thenReturn("");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        // Should not throw exception and no properties should be set from bundle
        assertNull(System.getProperty("javax.net.ssl.trustStore"));
    }

    /**
     * Tests toKebabCase with edge cases.
     */
    @Test
    void testToKebabCaseWithEdgeCases() throws Exception {
        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        var method = SslPropsEnvironmentPostProcessor.class.getDeclaredMethod("toKebabCase", String.class);
        method.setAccessible(true);

        assertEquals("", method.invoke(processor, ""));
        assertEquals("a", method.invoke(processor, "a"));
        assertEquals("a", method.invoke(processor, "A"));
        assertEquals("abc", method.invoke(processor, "abc"));
        assertEquals("a-b-c", method.invoke(processor, "ABC"));
        assertEquals("ssl-property", method.invoke(processor, "SslProperty"));
    }

    /**
     * Tests that override with specific properties being set works correctly.
     */
    @Test
    void testOverrideWithNewValuesSet() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        System.setProperty("javax.net.ssl.trustStore", "oldValue");
        System.setProperty("javax.net.ssl.keyStore", "oldKeyStore");

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.trust-store")).thenReturn("newTrustStore");

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("newTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertNull(System.getProperty("javax.net.ssl.keyStore"));
    }

    /**
     * Tests that partial bundle configuration is handled correctly.
     */
    @Test
    void testPostProcessEnvironmentWithPartialBundleConfiguration() {
        ConfigurableEnvironment env = Mockito.mock(ConfigurableEnvironment.class);
        SpringApplication app = Mockito.mock(SpringApplication.class);

        Mockito.when(env.getProperty("ssl.props.enabled", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.override", Boolean.class, false)).thenReturn(true);
        Mockito.when(env.getProperty("ssl.props.bundle")).thenReturn("partial");
        Mockito.when(env.getProperty("spring.ssl.bundle.jks.partial.trustStore")).thenReturn("bundleTrustStore");
        // Other bundle properties are not set

        SslPropsEnvironmentPostProcessor processor = new SslPropsEnvironmentPostProcessor();
        processor.postProcessEnvironment(env, app);

        assertEquals("bundleTrustStore", System.getProperty("javax.net.ssl.trustStore"));
        assertNull(System.getProperty("javax.net.ssl.trustStorePassword"));
        assertNull(System.getProperty("javax.net.ssl.keyStore"));
    }
}