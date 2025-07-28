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

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

/**
 * Configuration properties class for managing SSL-related settings.
 */
@Data
@ConfigurationProperties(prefix = "ssl.props")
public final class SslPropsProperties {
    private final Boolean enabled;
    private final Boolean override;
    private final String bundle;
    private final String trustStore;
    private final String keyStore;
    private final String trustStorePassword;
    private final String trustStoreType;
    private final String keyStorePassword;
    private final String keyStoreType;

    /**
     * Constructs a new instance of the SslPropsProperties class with the specified SSL-related property values.
     *
     * @param enabled whether SSL is enabled.
     * @param override whether SSL settings should override existing configuration.
     * @param bundle the name of the SSL bundle.
     * @param trustStore the path to the trust store file.
     * @param keyStore the path to the key store file.
     * @param trustStorePassword the password for accessing the trust store.
     * @param trustStoreType the type of trust store (e.g., JKS, PKCS12).
     * @param keyStorePassword the password for accessing the key store.
     * @param keyStoreType the type of key store (e.g., JKS, PKCS12).
     */
    @ConstructorBinding
    public SslPropsProperties(Boolean enabled,
                              Boolean override,
                              String bundle,
                              String trustStore,
                              String keyStore,
                              String trustStorePassword,
                              String trustStoreType,
                              String keyStorePassword,
                              String keyStoreType) {
        this.enabled = enabled;
        this.override = override;
        this.bundle = bundle;
        this.trustStore = trustStore;
        this.keyStore = keyStore;
        this.trustStorePassword = trustStorePassword;
        this.trustStoreType = trustStoreType;
        this.keyStorePassword = keyStorePassword;
        this.keyStoreType = keyStoreType;
    }
}
