package comiteolimpico.application;

import comiteolimpico.dominio.Athlete;
import java.util.List;
import java.util.Optional;

public interface AthleteRepository {
  void save(Athlete a);
  Optional<Athlete> findById(String id);
  List<Athlete> findAll();
}
