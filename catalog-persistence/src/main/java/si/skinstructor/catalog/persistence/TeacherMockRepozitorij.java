package si.skinstructor.catalog.persistence;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class TeacherMockRepozitorij implements TeacherRepozitorij {

    private final Map<Long, TeacherEntiteta> podatki = new ConcurrentHashMap<>();
    private final AtomicLong zaporedje = new AtomicLong();

    @Override
    public List<TeacherEntiteta> poisci(String resort, Double maxPrice, String language) {
        return podatki.values().stream()
                .filter(t -> resort == null || resort.isBlank() || t.resort.equalsIgnoreCase(resort))
                .filter(t -> maxPrice == null || t.pricePerHour <= maxPrice)
                .filter(t -> language == null || language.isBlank() || t.languages.contains(language))
                .toList();
    }

    @Override
    public Optional<TeacherEntiteta> najdiPoId(Long id) {
        return Optional.ofNullable(podatki.get(id));
    }

    @Override
    public TeacherEntiteta shrani(TeacherEntiteta t) {
        if (t.id == null) {
            t.id = zaporedje.incrementAndGet();
        }
        podatki.put(t.id, t);
        return t;
    }

    @Override
    public boolean izbrisi(Long id) {
        return podatki.remove(id) != null;
    }
}