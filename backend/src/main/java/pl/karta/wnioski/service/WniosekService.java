package pl.karta.wnioski.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.karta.wnioski.auth.Uzytkownik;
import pl.karta.wnioski.dto.AdresDto;
import pl.karta.wnioski.dto.BladPola;
import pl.karta.wnioski.dto.CzlonekRodzinyDto;
import pl.karta.wnioski.dto.DaneOsoboweDto;
import pl.karta.wnioski.dto.WniosekRequest;
import pl.karta.wnioski.model.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WniosekService {

    private final WniosekRepository repository;
    private final OrganRepository organRepository;
    private final WniosekValidator validator;
    private final Clock clock;

    public WniosekService(WniosekRepository repository, OrganRepository organRepository,
                          WniosekValidator validator, Clock clock) {
        this.repository = repository;
        this.organRepository = organRepository;
        this.validator = validator;
        this.clock = clock;
    }

    @Transactional
    public Wniosek zloz(WniosekRequest r, Uzytkownik u) {
        // PESEL potwierdzony przy logowaniu musi być PESEL-em wnioskodawcy
        if (u.pesel() != null && (r.wnioskodawca().brakPesel() || !u.pesel().equals(trim(r.wnioskodawca().pesel())))) {
            throw new BladWalidacjiException(List.of(new BladPola("wnioskodawca.pesel",
                    "Numer PESEL wnioskodawcy musi być zgodny z tożsamością potwierdzoną przy logowaniu")));
        }
        Organ organ = organRepository.findByIdAndAktywnyTrue(r.organId()).orElse(null);
        validator.waliduj(r, organ != null);

        Wniosek w = new Wniosek();
        w.setWlasciciel(u.identyfikator());
        w.setPotwierdzonoPrzez(u.dostawca());
        w.setDataZlozenia(LocalDateTime.now(clock));
        w.setStatus(StatusWniosku.ZLOZONY);
        w.setOrganId(organ.getId());
        w.setOrganNazwa(organ.getNazwa());
        w.setOrganAdres(organ.getAdres());
        w.setTytul(r.tytul());
        w.setTytulOpis(r.tytul() == TytulPrzyznania.INNY ? trim(r.tytulOpis()) : null);
        w.setWnioskodawca(mapuj(r.wnioskodawca()));
        // imiona i nazwisko potwierdzone przez dostawcę tożsamości mają pierwszeństwo
        if (u.imiona() != null) w.getWnioskodawca().setImiona(u.imiona());
        if (u.nazwisko() != null) w.getWnioskodawca().setNazwisko(u.nazwisko());

        w.setNumerDokumentuUprawniajacego(trim(r.numerDokumentuUprawniajacego()));
        // numery szczególne zapisujemy tylko dla właściwego tytułu
        w.setNumerEwidencyjnyPsp(r.tytul() == TytulPrzyznania.STRAZAK_PSP ? trim(r.numerEwidencyjnyPsp()) : null);
        w.setNumerLegitymacjiOsp(r.tytul() == TytulPrzyznania.STRAZAK_RATOWNIK_OSP ? trim(r.numerLegitymacjiOsp()) : null);
        w.setNumerLegitymacjiWeterana(r.tytul() == TytulPrzyznania.WETERAN ? trim(r.numerLegitymacjiWeterana()) : null);
        w.setNumerLegitymacjiWeteranaPoszkodowanego(r.tytul() == TytulPrzyznania.WETERAN_POSZKODOWANY
                ? trim(r.numerLegitymacjiWeteranaPoszkodowanego()) : null);

        w.setAdresKorespondencyjny(mapuj(r.adresKorespondencyjny()));
        w.setTelefon(trim(r.telefon()));
        w.setEmail(trim(r.email()));

        w.setDotyczyCzlonkowRodziny(r.dotyczyCzlonkowRodziny());
        boolean saDzieci = false;
        if (r.dotyczyCzlonkowRodziny() && r.czlonkowieRodziny() != null) {
            for (CzlonekRodzinyDto c : r.czlonkowieRodziny()) {
                w.dodajCzlonka(mapuj(c));
                saDzieci |= c.stopienPokrewienstwa() == StopienPokrewienstwa.DZIECKO;
            }
        }
        w.setOswiadczenieWladzaRodzicielska(saDzieci ? Boolean.TRUE : null);
        w.setKlauzulaOdpowiedzialnosci(r.klauzulaOdpowiedzialnosci());

        w.setRodzajKarty(r.rodzajKarty());
        w.setBrakUprawnieniaDoKartyElektronicznej(r.brakUprawnieniaDoKartyElektronicznej());

        w = repository.save(w);
        w.setNumer("KARTA/%d/%06d".formatted(w.getDataZlozenia().getYear(), w.getId()));
        return w;
    }

    @Transactional(readOnly = true)
    public List<Wniosek> lista(Uzytkownik u) {
        return repository.findAllByWlascicielOrderByDataZlozeniaDesc(u.identyfikator());
    }

    @Transactional(readOnly = true)
    public Wniosek pobierz(Long id, Uzytkownik u) {
        return repository.findByIdAndWlasciciel(id, u.identyfikator())
                .orElseThrow(() -> new NieZnalezionoException("Nie znaleziono wniosku o id " + id));
    }

    private static DaneOsobowe mapuj(DaneOsoboweDto d) {
        DaneOsobowe o = new DaneOsobowe();
        o.setImiona(d.imiona().trim());
        o.setNazwisko(d.nazwisko().trim());
        if (d.brakPesel()) {
            o.setTypDokumentu(d.typDokumentu());
            o.setNumerDokumentu(trim(d.numerDokumentu()));
        } else {
            o.setPesel(trim(d.pesel()));
        }
        return o;
    }

    private static Adres mapuj(AdresDto a) {
        Adres adres = new Adres();
        adres.setUlica(trim(a.ulica()));
        adres.setNrDomu(trim(a.nrDomu()));
        adres.setNrLokalu(trim(a.nrLokalu()));
        adres.setKodPocztowy(trim(a.kodPocztowy()));
        adres.setMiejscowosc(trim(a.miejscowosc()));
        adres.setKraj(trim(a.kraj()));
        return adres;
    }

    private static CzlonekRodziny mapuj(CzlonekRodzinyDto c) {
        CzlonekRodziny cr = new CzlonekRodziny();
        cr.setDane(mapuj(c.dane()));
        cr.setStanCywilny(c.stanCywilny());
        cr.setStopienPokrewienstwa(c.stopienPokrewienstwa());
        if (c.stopienPokrewienstwa() == StopienPokrewienstwa.DZIECKO) {
            cr.setUczySiePowyzej18(c.uczySiePowyzej18());
            cr.setPlanowanyTerminUkonczeniaNauki(c.uczySiePowyzej18() ? c.planowanyTerminUkonczeniaNauki() : null);
            cr.setNiezdolnosc(c.niezdolnosc());
        }
        return cr;
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
