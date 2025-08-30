package comiteolimpico.application;

import comiteolimpico.dominio.Athlete;
import comiteolimpico.dominio.TrainingSession;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class AthleteService {
  private final AthleteRepository repo;

  public AthleteService(AthleteRepository r){ this.repo=r; }

  // Alias usado por los Main
  public List<TrainingSession> listSessions(String id){ return history(id); }

  public void registerAthlete(Athlete a){ repo.save(a); }

  public void addTraining(String id, TrainingSession s){
    var a=getAthlete(id);
    a.addSession(s);
    repo.save(a);
  }

  public List<TrainingSession> history(String id){
    var copy=new ArrayList<>(getAthlete(id).getSessions());
    copy.sort(Comparator.comparing(TrainingSession::getDate));
    return copy;
  }

  public double average(String id, StatsCalculator calc){ return calc.calculate(history(id)); }

  public double bestMark(String id){
    return history(id).stream().mapToDouble(TrainingSession::getMark).max().orElse(Double.NaN);
  }

  public Athlete getAthlete(String id){
    return repo.findById(id).orElseThrow(()->new NoSuchElementException("No existe atleta: "+id));
  }

  public List<Athlete> findAll(){ return repo.findAll(); }

  public void updateAthlete(String id, String n, Integer age, String d, String dep){
    var a=getAthlete(id);
    repo.save(new Athlete(
      a.getId(),
      (n!=null && !n.isBlank())?n:a.getName(),
      age!=null?age:a.getAge(),
      (d!=null && !d.isBlank())?d:a.getDiscipline(),
      (dep!=null && !dep.isBlank())?dep:a.getDepartment(),
      a.getSessions()
    ));
  }

  public void updateSession(String id, int idx, TrainingSession s){
    var list=new ArrayList<>(history(id));
    if(idx<0||idx>=list.size()) throw new IndexOutOfBoundsException("Índice inválido");
    list.set(idx,s);
    var a=getAthlete(id);
    repo.save(new Athlete(a.getId(),a.getName(),a.getAge(),a.getDiscipline(),a.getDepartment(),list));
  }

  public void deleteSession(String id, int idx){
    var list=new ArrayList<>(history(id));
    if(idx<0||idx>=list.size()) throw new IndexOutOfBoundsException("Índice inválido");
    list.remove(idx);
    var a=getAthlete(id);
    repo.save(new Athlete(a.getId(),a.getName(),a.getAge(),a.getDiscipline(),a.getDepartment(),list));
  }
}
