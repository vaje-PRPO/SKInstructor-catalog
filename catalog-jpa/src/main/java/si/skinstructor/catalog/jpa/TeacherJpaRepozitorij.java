package si.skinstructor.catalog.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import si.skinstructor.catalog.persistence.TeacherEntiteta;
import si.skinstructor.catalog.persistence.TeacherRepozitorij;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class TeacherJpaRepozitorij implements TeacherRepozitorij, PanacheRepository<TeacherEntiteta> {

    @Override
    public List<TeacherEntiteta> poisci(String resort, Double maxPrice, String language) {
        List<String> pogoji = new ArrayList<>();
        Map<String, Object> parametri = new HashMap<>();

        if (resort != null && !resort.isBlank()) {
            pogoji.add("lower(resort) = lower(:resort)");
            parametri.put("resort", resort);
        }
        if (maxPrice != null) {
            pogoji.add("pricePerHour <= :maxPrice");
            parametri.put("maxPrice", maxPrice);
        }
        if (language != null && !language.isBlank()) {
            pogoji.add(":language member of languages");
            parametri.put("language", language);
        }

        if (pogoji.isEmpty()) {
            return listAll();
        }
        return list(String.join(" and ", pogoji), parametri);
    }

    @Override
    public Optional<TeacherEntiteta> najdiPoId(Long id) {
        return findByIdOptional(id);
    }

    @Override
    public TeacherEntiteta shrani(TeacherEntiteta ucitelj) {
        if (ucitelj.id == null) {
            persist(ucitelj);
            return ucitelj;
        }
        return getEntityManager().merge(ucitelj);
    }

    @Override
    public boolean izbrisi(Long id) {
        return deleteById(id);
    }
}