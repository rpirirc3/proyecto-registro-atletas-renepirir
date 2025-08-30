package comiteolimpico.dominio;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.LocalDate;

public class TrainingSession implements Serializable {
  private final LocalDate date;
  private final String type;
  private final double mark;

  @JsonCreator
  public TrainingSession(@JsonProperty("date") LocalDate date,
                         @JsonProperty("type") String type,
                         @JsonProperty("mark") double mark) {
    this.date = date;
    this.type = type;
    this.mark = mark;
  }

  public LocalDate getDate() { return date; }
  public String getType() { return type; }
  public double getMark() { return mark; }
}
