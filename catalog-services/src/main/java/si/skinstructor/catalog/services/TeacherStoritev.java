package si.skinstructor.catalog.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skinstructor.catalog.persistence.TeacherEntiteta;
import si.skinstructor.catalog.persistence.TeacherRepozitorij;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TeacherStoritev {

    private final TeacherRepozitorij repozitorij;

    @Inject
    public TeacherStoritev(TeacherRepozitorij repozitorij) {
        this.repozitorij = repozitorij;
    }

    public List<TeacherEntiteta> vrniVseUcitele(String resort, Double maxPrice, String language) {
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("maxPrice ne sme biti negativen");
        }
        return repozitorij.poisci(resort, maxPrice, language);
    }

    public Optional<TeacherEntiteta> vrniUcitelePoIdju(Long id) {
        return repozitorij.najdiPoId(id);
    }

    @Transactional
    public TeacherEntiteta ustvariUcitele(TeacherEntiteta nov) {
        nov.id = null;
        return repozitorij.shrani(nov);
    }

    @Transactional
    public Optional<TeacherEntiteta> posodobiUcitele(Long id, TeacherEntiteta podatki) {
        return repozitorij.najdiPoId(id).map(obstojeci -> {
            obstojeci.name = podatki.name;
            obstojeci.surname = podatki.surname;
            obstojeci.resort = podatki.resort;
            obstojeci.pricePerHour = podatki.pricePerHour;
            obstojeci.languages = podatki.languages;
            obstojeci.licenseLevel = podatki.licenseLevel;
            obstojeci.bio = podatki.bio;
            obstojeci.contactEmail = podatki.contactEmail;
            return repozitorij.shrani(obstojeci);
        });
    }

    @Transactional
    public boolean izbrisiUcitele(Long id) {
        return repozitorij.izbrisi(id);
    }
}