package comiteolimpico.infrastructure;

import comiteolimpico.application.StatsCalculator;
import comiteolimpico.dominio.TrainingSession;
import java.util.List;

public class BestMarkCalculator implements StatsCalculator {
  @Override public double calculate(List<TrainingSession> s){
    if(s.isEmpty()) return Double.NaN;
    return s.stream().mapToDouble(TrainingSession::getMark).max().orElse(Double.NaN);
  }
}
