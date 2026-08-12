package com.agileoracles.leave_portal_app.config;

import com.oracle.bmc.Region;
import com.oracle.bmc.auth.BasicAuthenticationDetailsProvider;
import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import com.oracle.bmc.auth.InstancePrincipalsAuthenticationDetailsProvider;
import com.oracle.bmc.objectstorage.ObjectStorage;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class OciConfig {

    @Bean(destroyMethod = "close")
    public ObjectStorage objectStorageClient(
            OciProperties ociProperties
    ) throws IOException {

        BasicAuthenticationDetailsProvider provider;

        if ("instance-principal".equalsIgnoreCase(
                ociProperties.getAuthMode()
        )) {

            provider =
                    InstancePrincipalsAuthenticationDetailsProvider
                            .builder()
                            .build();

        } else {

            provider =
                    new ConfigFileAuthenticationDetailsProvider(
                            ociProperties.getConfigFile(),
                            ociProperties.getProfile()
                    );
        }

        return ObjectStorageClient
                .builder()
                .region(
                        Region.fromRegionId(
                                ociProperties.getRegion()
                        )
                )
                .build(provider);
    }

    private String objectPrefix;

    public String getObjectPrefix() {
        return objectPrefix;
    }

    public void setObjectPrefix(String objectPrefix) {
        this.objectPrefix = objectPrefix;
    }
}