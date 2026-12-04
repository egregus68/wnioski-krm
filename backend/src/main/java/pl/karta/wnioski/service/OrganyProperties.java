package pl.karta.wnioski.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Początkowa lista organów (app.organy) wczytywana do pustej bazy. */
@ConfigurationProperties("app")
public record OrganyProperties(List<OrganWpis> organy) {

    public OrganyProperties {
        organy = organy == null ? List.of() : List.copyOf(organy);
    }

    public record OrganWpis(String nazwa, String adres) {
    }
}
