package si.skinstructor.catalog.persistence;

import java.util.List;
import java.util.Optional;

public interface TeacherRepozitorij {
    List<TeacherEntiteta> poisci(String resort, Double maxPrice, String language);

    Optional<TeacherEntiteta> najdiPoId(Long id);

    TeacherEntiteta shrani(TeacherEntiteta ucitelj);

    boolean izbrisi(Long id);
}