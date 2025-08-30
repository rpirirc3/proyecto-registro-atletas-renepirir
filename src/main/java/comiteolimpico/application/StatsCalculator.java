package comiteolimpico.application;

import comiteolimpico.dominio.TrainingSession;
import java.util.List;

public interface StatsCalculator {
  double calculate(List<TrainingSession> sessions);
}
