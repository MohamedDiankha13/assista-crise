package com.mycompany.assista;

import com.mycompany.assista.config.AsyncSyncConfiguration;
import com.mycompany.assista.config.ElasticsearchTestConfiguration;
import com.mycompany.assista.config.ElasticsearchTestContainer;
import com.mycompany.assista.config.EmbeddedSQL;
import com.mycompany.assista.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        AssistaCriseApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.mycompany.assista.config.JacksonHibernateConfiguration.class,
        ElasticsearchTestConfiguration.class,
    }
)
@EmbeddedSQL
@ImportTestcontainers(ElasticsearchTestContainer.class)
public @interface IntegrationTest {}
