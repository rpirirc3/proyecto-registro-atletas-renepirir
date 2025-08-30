package comiteolimpico;

import comiteolimpico.application.*;
import comiteolimpico.dominio.*;
import comiteolimpico.infrastructure.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main{
  private static final Scanner sc=new Scanner(System.in);
  private static final Random RNG=new Random();

  public static void main(String[] args){
    System.out.println("=== SISTEMA DE MONITOREO DE ATLETAS ===");

    AthleteRepository repo=new JsonAthleteRepository("data/athletes.json");
    var s=new AthleteService(repo);
    boolean run=true;
    while(run){
      menu();
      String op=sc.nextLine().trim();
      try{
        switch(op){
          case "1" -> alta(s);
          case "2" -> sesion(s);
          case "3" -> listar(s);
          case "4" -> historial(s);
          case "5" -> promedio(s);
          case "6" -> mejor(s);
          case "7" -> editar(s);
          case "8" -> editarSesion(s);
          case "9" -> borrarSesion(s);
          case "10"-> resumen(s);
          case "0" -> { run=false; System.out.println("Hasta la próxima."); }
          default -> System.out.println("Opción inválida.");
        }
      }catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
      System.out.println();
    }
  }

  private static void menu(){
    System.out.println("""
[1] Alta de atleta        [2] Registrar sesión
[3] Listar atletas        [4] Ver historial
[5] Promedio por atleta   [6] Mejor marca
[7] Editar atleta         [8] Editar sesión
[9] Eliminar sesión       [10] Resumen general
[0] Salir

Tip: escribe 'cancelar' o 'salir' en cualquier campo para abortar.
Elige: """);
  }

  private static boolean cancel(String s){ return s!=null && (s.equalsIgnoreCase("cancelar")||s.equalsIgnoreCase("salir")); }
  private static String shortId(String name){ String letters=name.replaceAll("[^A-Za-z]"," ").replace(" ","").toUpperCase(); letters=(letters.length()>=3)?letters.substring(0,3):(letters+"XXX").substring(0,3); int num=1000+RNG.nextInt(9000); return letters+num; }

  private static void alta(AthleteService s){ System.out.print("Nombre: "); String n=sc.nextLine().trim(); if(cancel(n)){System.out.println("Cancelado."); return;}
    Integer age=iCancelable("Edad: "); if(age==null){System.out.println("Cancelado."); return;}
    System.out.print("Disciplina: "); String d=sc.nextLine().trim(); if(cancel(d)){System.out.println("Cancelado."); return;}
    System.out.print("Departamento: "); String dep=sc.nextLine().trim(); if(cancel(dep)){System.out.println("Cancelado."); return;}
    var a=new Athlete(shortId(n), n, age, d, dep, List.of()); s.registerAthlete(a); System.out.println("Alta OK, id="+a.getId()); }

  private static void sesion(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;}
    LocalDate f=fechaCancelable("Fecha (YYYY-MM-DD): "); if(f==null){System.out.println("Cancelado."); return;}
    System.out.print("Tipo: "); String t=sc.nextLine().trim(); if(cancel(t)){System.out.println("Cancelado."); return;}
    Double m=dCancelable("Marca/Valor: "); if(m==null){System.out.println("Cancelado."); return;}
    s.addTraining(id,new TrainingSession(f,t,m)); System.out.println("Sesión guardada."); }

  private static void listar(AthleteService s){ var all=s.findAll(); if(all.isEmpty()){System.out.println("No hay atletas."); return;} all.forEach(a->System.out.println("• "+a)); }

  private static void historial(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;}
    var list=s.history(id); if(list.isEmpty()){System.out.println("Sin sesiones."); return;} for(int i=0;i<list.size();i++){var x=list.get(i); System.out.printf("[%d] %s | %-20s | %.3f%n", i,x.getDate(),x.getType(),x.getMark());} }

  private static void promedio(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;} System.out.println("Promedio: "+s.average(id,new AverageCalculator())); }

  private static void mejor(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;} System.out.println("Mejor marca: "+s.bestMark(id)); }

  private static void editar(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;}
    var a=s.getAthlete(id); System.out.println("Deja vacío para mantener.");
    System.out.print("Nombre nuevo: "); String n=sc.nextLine().trim(); if(cancel(n)){System.out.println("Cancelado."); return;}
    System.out.print("Edad nueva: "); String e=sc.nextLine().trim(); if(cancel(e)){System.out.println("Cancelado."); return;} Integer age=e.isBlank()?null:Integer.parseInt(e);
    System.out.print("Disciplina nueva: "); String d=sc.nextLine().trim(); if(cancel(d)){System.out.println("Cancelado."); return;}
    System.out.print("Depto nuevo: "); String dep=sc.nextLine().trim(); if(cancel(dep)){System.out.println("Cancelado."); return;}
    s.updateAthlete(id,n,age,d,dep); System.out.println("Atleta actualizado."); }

  private static void editarSesion(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;}
    var list=s.listSessions(id); if(list.isEmpty()){System.out.println("Sin sesiones."); return;} for(int i=0;i<list.size();i++){var x=list.get(i); System.out.printf("[%d] %s | %-20s | %.3f%n", i,x.getDate(),x.getType(),x.getMark());}
    Integer idx=iCancelable("Índice a editar: "); if(idx==null){System.out.println("Cancelado."); return;} var cur=list.get(idx);
    LocalDate d=fNullable("Nueva fecha (YYYY-MM-DD): "); System.out.print("Nuevo tipo: "); String t=sc.nextLine().trim(); if(cancel(t)){System.out.println("Cancelado."); return;}
    Double m=dNullable("Nueva marca: "); s.updateSession(id, idx, new TrainingSession(d!=null?d:cur.getDate(), (!t.isBlank()?t:cur.getType()), m!=null?m:cur.getMark())); System.out.println("Sesión actualizada."); }

  private static void borrarSesion(AthleteService s){ System.out.print("ID atleta: "); String id=sc.nextLine().trim(); if(cancel(id)){System.out.println("Cancelado."); return;}
    var list=s.listSessions(id); if(list.isEmpty()){System.out.println("Sin sesiones."); return;} for(int i=0;i<list.size();i++){var x=list.get(i); System.out.printf("[%d] %s | %-20s | %.3f%n", i,x.getDate(),x.getType(),x.getMark());}
    Integer idx=iCancelable("Índice a eliminar: "); if(idx==null){System.out.println("Cancelado."); return;} s.deleteSession(id,idx); System.out.println("Sesión eliminada."); }

  private static void resumen(AthleteService s){ var ats=s.findAll(); if(ats.isEmpty()){System.out.println("No hay atletas."); return;}
    System.out.println("====== RESUMEN GENERAL ======"); for(var a:ats){ var hs=s.history(a.getId());
      System.out.printf("%s (id=%s) | %s | Sesiones=%d%n", a.getName(), a.getId(), a.getDiscipline(), hs.size());
      for(var x:hs) System.out.printf("  - %s | %-20s | %.3f%n", x.getDate(), x.getType(), x.getMark()); } }

  // helpers cancelables
  private static Integer iCancelable(String prompt){ while(true){ System.out.print(prompt); String s=sc.nextLine().trim(); if(cancel(s)) return null; try{ return Integer.parseInt(s);}catch(Exception e){ System.out.println("Inválido."); } } }
  private static Double dCancelable(String prompt){ while(true){ System.out.print(prompt); String s=sc.nextLine().trim(); if(cancel(s)) return null; try{ return Double.parseDouble(s);}catch(Exception e){ System.out.println("Inválido."); } } }
  private static LocalDate fechaCancelable(String prompt){ while(true){ System.out.print(prompt); String s=sc.nextLine().trim(); if(cancel(s)) return null; try{ return LocalDate.parse(s);}catch(DateTimeParseException e){ System.out.println("Fecha inválida."); } } }
  private static LocalDate fNullable(String prompt){ System.out.print(prompt); String s=sc.nextLine().trim(); if(cancel(s)||s.isBlank()) return null; try{ return LocalDate.parse(s);}catch(Exception e){ return null;} }
  private static Double dNullable(String prompt){ System.out.print(prompt); String s=sc.nextLine().trim(); if(cancel(s)||s.isBlank()) return null; try{ return Double.parseDouble(s);}catch(Exception e){ return null;} }
}
