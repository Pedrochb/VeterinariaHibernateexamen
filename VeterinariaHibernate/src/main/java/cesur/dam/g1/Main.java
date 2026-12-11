package cesur.dam.g1;

import cesur.dam.g1.models.MascotaJson;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.JdbcService;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        FicherosService ficheros = new FicherosService();
        JdbcService jdbc = new JdbcService();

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
    }

    private static void titulo(String texto) {
        System.out.println("-".repeat(80));
        System.out.println(texto);
        System.out.println("-".repeat(80));
    }
}