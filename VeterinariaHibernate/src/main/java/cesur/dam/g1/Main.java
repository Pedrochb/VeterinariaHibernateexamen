package cesur.dam.g1;

import cesur.dam.g1.models.Mascota;
import cesur.dam.g1.models.MascotaJson;
import cesur.dam.g1.models.Visita;
import cesur.dam.g1.repositories.MascotaRepository;
import cesur.dam.g1.repositories.VisitaRepository;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.HibernateService;
import cesur.dam.g1.services.JdbcService;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        FicherosService ficheros = new FicherosService();
        JdbcService jdbc = new JdbcService();

        SessionFactory sf = SessionFactoryProvider.getSessionFactory();
        HibernateService hibernate = new HibernateService(
                sf, new MascotaRepository(sf), new VisitaRepository(sf));

        titulo("H1 leerMascotas");
        List<MascotaJson> mascotas = ficheros.leerMascotas("mascotas.json");
        mascotas.forEach(m -> System.out.println(m.nombre() + " (" + m.especie() + ") - "
                + m.visitas().size() + " visitas"));

        titulo("H2 generarAgenda");
        int total = ficheros.generarAgenda(mascotas, LocalDate.parse("2026-05-18"), "agenda.txt");
        System.out.println(Files.readString(Path.of("agenda.txt")));
        System.out.println("Visitas en la agenda: " + total);
        total = ficheros.generarAgenda(mascotas, LocalDate.parse("2000-01-01"), "agenda-vacia.txt");
        System.out.println("Día sin visitas -> visitas en la agenda: " + total);

        titulo("H3 importarMascotas");
        System.out.println("Primera vez, insertadas: " + jdbc.importarMascotas(mascotas));
        System.out.println("Segunda vez, insertadas: " + jdbc.importarMascotas(mascotas));

        titulo("H4 registrarVisita");
        jdbc.registrarVisita(1, LocalDate.parse("2026-12-01"), "Vacunación", new BigDecimal("42.50"));
        System.out.println("Visita registrada para la mascota 1");

        titulo("H5 facturacionPorMascota");
        jdbc.facturacionPorMascota().forEach((id, importe) ->
                System.out.println("Mascota " + id + ": " + importe));

        titulo("H6 guardarMascotaConVisitas");
        Mascota rocky = new Mascota();
        rocky.setNombre("Rocky");
        rocky.setEspecie("Perro");
        rocky.setFechaNacimiento(LocalDate.parse("2019-06-01"));
        rocky.setNombreDueno("Marta Ruiz");
        rocky.setTelefonoDueno("600111222");

        Visita v1 = new Visita();
        v1.setFecha(LocalDate.parse("2026-12-05"));
        v1.setMotivo("Desparasitación");
        v1.setImporte(new BigDecimal("60.00"));
        rocky.addVisita(v1);

        Visita v2 = new Visita();
        v2.setFecha(LocalDate.parse("2026-12-09"));
        v2.setMotivo("Revisión general");
        v2.setImporte(new BigDecimal("30.00"));
        rocky.addVisita(v2);

        Mascota guardada = hibernate.guardarMascotaConVisitas(rocky);
        System.out.println("Guardada con id " + guardada.getId());

        titulo("H7 buscarFichaCompleta");
        Mascota ficha = hibernate.buscarFichaCompleta(3);
        System.out.println(ficha);
        ficha.getVisitas().forEach(System.out::println);
        System.out.println("Mascota 9999: " + hibernate.buscarFichaCompleta(9999));

        titulo("H8 moverVisita");
        hibernate.moverVisita(1, 3);
        hibernate.moverVisita(9999, 3);
        hibernate.moverVisita(1, 9999);
        System.out.println("Visita 1 movida a la mascota 3");
        hibernate.buscarFichaCompleta(2).getVisitas().forEach(System.out::println);
        hibernate.buscarFichaCompleta(3).getVisitas().forEach(System.out::println);

        titulo("H9 visitasCaras");
        for (Visita v : hibernate.visitasCaras(new BigDecimal("30"))) {
            System.out.println(v.getFecha() + " | " + v.getMotivo() + " | " + v.getImporte()
                    + " | " + v.getMascota().getNombre() + " | " + v.getMascota().getNombreDueno());
        }

        sf.close();
    }

    private static void titulo(String texto) {
        System.out.println("-".repeat(80));
        System.out.println(texto);
        System.out.println("-".repeat(80));
    }
}