package comiteolimpico.infrastructure;

import comiteolimpico.application.AthleteRepository;
import comiteolimpico.dominio.Athlete;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JsonAthleteRepository implements AthleteRepository {
  private final Path file;
  private final Map<String, Athlete> cache=new HashMap<>();
  private final ObjectMapper mapper=new ObjectMapper()
      .registerModule(new JavaTimeModule())
      .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

  public JsonAthleteRepository(String filePath){
    this.file=Paths.get(filePath);
    load();
  }

  @Override public void save(Athlete a){ cache.put(a.getId(),a); persist(); }
  @Override public Optional<Athlete> findById(String id){ return Optional.ofNullable(cache.get(id)); }
  @Override public List<Athlete> findAll(){ return new ArrayList<>(cache.values()); }

  private void load(){
    if(!Files.exists(file)) return;
    try{
      var list=mapper.readValue(Files.readAllBytes(file), new TypeReference<List<Athlete>>(){});
      cache.clear();
      for(var a:list) cache.put(a.getId(),a);
    }catch(IOException e){ throw new RuntimeException("Error leyendo JSON: "+e); }
  }

  private void persist(){
    try{
      if(file.getParent()!=null) Files.createDirectories(file.getParent());
      var json=mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(new ArrayList<>(cache.values()));
      Files.write(file,json,StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);
    }catch(IOException e){ throw new RuntimeException("Error escribiendo JSON: "+e); }
  }
}
