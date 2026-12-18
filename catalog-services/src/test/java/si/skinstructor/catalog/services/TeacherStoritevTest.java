package si.skinstructor.catalog.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.skinstructor.catalog.persistence.TeacherEntiteta;
import si.skinstructor.catalog.persistence.TeacherRepozitorij;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherStoritevTest {

    @Mock
    TeacherRepozitorij repozitorij;

    @InjectMocks
    TeacherStoritev storitev;

    private TeacherEntiteta vzorec(Long id) {
        TeacherEntiteta e = new TeacherEntiteta();
        e.id = id;
        e.name = "Janez";
        e.surname = "Novak";
        e.resort = "Vogel";
        e.pricePerHour = 45.0;
        e.languages = List.of("sl", "en");
        e.licenseLevel = "ISIA";
        e.bio = "Opis";
        e.contactEmail = "janez@skinstructor.si";
        return e;
    }

    @Test
    void vrniVseUcitelePrenesFiltreRepozitoriju() {
        when(repozitorij.poisci("Vogel", 50.0, "sl")).thenReturn(List.of(vzorec(1L)));

        List<TeacherEntiteta> rezultat = storitev.vrniVseUcitele("Vogel", 50.0, "sl");

        assertEquals(1, rezultat.size());
        verify(repozitorij).poisci("Vogel", 50.0, "sl");
    }

    @Test
    void vrniVseUciteleNegativnaCenaVrzeIzjemo() {
        assertThrows(IllegalArgumentException.class,
                () -> storitev.vrniVseUcitele(null, -1.0, null));
        verifyNoInteractions(repozitorij);
    }

    @Test
    void vrniUcitelePoIdjuObstojecVrneEntiteto() {
        when(repozitorij.najdiPoId(5L)).thenReturn(Optional.of(vzorec(5L)));

        Optional<TeacherEntiteta> rezultat = storitev.vrniUcitelePoIdju(5L);

        assertTrue(rezultat.isPresent());
        assertEquals(5L, rezultat.get().id);
    }

    @Test
    void vrniUcitelePoIdjuNeobstojecVrneEmpty() {
        when(repozitorij.najdiPoId(99L)).thenReturn(Optional.empty());

        assertTrue(storitev.vrniUcitelePoIdju(99L).isEmpty());
    }

    @Test
    void ustvariUcitelePonastaviIdInShrani() {
        TeacherEntiteta nov = vzorec(42L);
        when(repozitorij.shrani(any())).thenAnswer(i -> i.getArgument(0));

        TeacherEntiteta rezultat = storitev.ustvariUcitele(nov);

        assertNull(rezultat.id);
        verify(repozitorij).shrani(nov);
    }

    @Test
    void posodobiUciteleObstojecPosodobiPolja() {
        TeacherEntiteta obstojeci = vzorec(3L);
        TeacherEntiteta podatki = vzorec(null);
        podatki.name = "Novo";
        podatki.pricePerHour = 60.0;
        when(repozitorij.najdiPoId(3L)).thenReturn(Optional.of(obstojeci));
        when(repozitorij.shrani(obstojeci)).thenReturn(obstojeci);

        Optional<TeacherEntiteta> rezultat = storitev.posodobiUcitele(3L, podatki);

        assertTrue(rezultat.isPresent());
        assertEquals("Novo", rezultat.get().name);
        assertEquals(60.0, rezultat.get().pricePerHour);
    }

    @Test
    void posodobiUciteleNeobstojecVrneEmpty() {
        when(repozitorij.najdiPoId(99L)).thenReturn(Optional.empty());

        assertTrue(storitev.posodobiUcitele(99L, vzorec(null)).isEmpty());
        verify(repozitorij, never()).shrani(any());
    }

    @Test
    void izbrisiUciteleVrneRezultatRepozitorija() {
        when(repozitorij.izbrisi(7L)).thenReturn(true);
        when(repozitorij.izbrisi(404L)).thenReturn(false);

        assertTrue(storitev.izbrisiUcitele(7L));
        assertFalse(storitev.izbrisiUcitele(404L));
    }
}