package com.mycompany.assista.config;

import java.time.Duration;
import org.ehcache.config.builders.*;
import org.ehcache.jsr107.Eh107Configuration;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableCaching
public class CacheConfiguration {

    private final javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration;

    public CacheConfiguration(JHipsterProperties jHipsterProperties) {
        var ehcache = jHipsterProperties.getCache().getEhcache();

        jcacheConfiguration = Eh107Configuration.fromEhcacheCacheConfiguration(
            CacheConfigurationBuilder.newCacheConfigurationBuilder(
                Object.class,
                Object.class,
                ResourcePoolsBuilder.heap(ehcache.getMaxEntries())
            )
                .withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofSeconds(ehcache.getTimeToLiveSeconds())))
                .build()
        );
    }

    @Bean
    public JCacheManagerCustomizer cacheManagerCustomizer() {
        return cm -> {
            createCache(cm, com.mycompany.assista.repository.UserRepository.USERS_BY_LOGIN_CACHE);
            createCache(cm, com.mycompany.assista.repository.UserRepository.USERS_BY_EMAIL_CACHE);
            createCache(cm, com.mycompany.assista.domain.Authority.class.getName());
            createCache(cm, com.mycompany.assista.domain.Crise.class.getName());
            createCache(cm, com.mycompany.assista.domain.Crise.class.getName() + ".sinistreses");
            createCache(cm, com.mycompany.assista.domain.Demande.class.getName());
            createCache(cm, com.mycompany.assista.domain.Demande.class.getName() + ".offreses");
            createCache(cm, com.mycompany.assista.domain.Offre.class.getName());
            createCache(cm, com.mycompany.assista.domain.Offre.class.getName() + ".demandeses");
            createCache(cm, com.mycompany.assista.domain.Information.class.getName());
            createCache(cm, com.mycompany.assista.domain.Message.class.getName());
            createCache(cm, com.mycompany.assista.domain.ProfilUtilisateur.class.getName());
            // jhipster-needle-ehcache-add-entry
        };
    }

    private void createCache(javax.cache.CacheManager cm, String cacheName) {
        javax.cache.Cache<Object, Object> cache = cm.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        } else {
            cm.createCache(cacheName, jcacheConfiguration);
        }
    }
}
