package comiteolimpico.dominio;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Athlete implements Serializable {
  private final String id;
  private final String name;
  private final int age;
  private final String discipline;
  private final String department;
  private final List<TrainingSession> sessions;

  @JsonCreator
  public Athlete(@JsonProperty("id") String id,
                 @JsonProperty("name") String name,
                 @JsonProperty("age") int age,
                 @JsonProperty("discipline") String discipline,
                 @JsonProperty("department") String department,
                 @JsonProperty("sessions") List<TrainingSession> sessions) {
    this.id = id;
    this.name = name;
    this.age = age;
    this.discipline = discipline;
    this.department = department;
    this.sessions = sessions != null ? new ArrayList<>(sessions) : new ArrayList<>();
  }

  public String getId() { return id; }
  public String getName() { return name; }
  public int getAge() { return age; }
  public String getDiscipline() { return discipline; }
  public String getDepartment() { return department; }
  public List<TrainingSession> getSessions() { return sessions; }

  public void addSession(TrainingSession s) { sessions.add(s); }

  @Override public String toString() {
    return "%s [id=%s] — %d años — %s — %s"
      .formatted(name, id, age, discipline, department);
  }
}
