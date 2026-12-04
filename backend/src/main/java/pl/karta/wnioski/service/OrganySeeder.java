package pl.karta.wnioski.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.karta.wnioski.model.Organ;
import pl.karta.wnioski.model.OrganRepository;

/** Wczytuje listę organów z konfiguracji, jeśli tabela organów jest pusta. */
@Component
@EnableConfigurationProperties(OrganyProperties.class)
public class OrganySeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OrganySeeder.class);

    private final OrganRepository repository;
    private final OrganyProperties properties;

    public OrganySeeder(OrganRepository repository, OrganyProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        properties.organy().forEach(o -> repository.save(new Organ(o.nazwa().trim(), o.adres().trim())));
        log.info("Wczytano {} organów z konfiguracji", properties.organy().size());
    }
}
