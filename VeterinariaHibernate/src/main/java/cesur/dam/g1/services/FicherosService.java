package cesur.dam.g1.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cesur.dam.g1.models.MascotaJson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    public List<MascotaJson> leerMascotas(String ruta) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper.readValue(Path.of(ruta).toFile(), new TypeReference<List<MascotaJson>>() {});
    }

    public int generarAgenda(List<MascotaJson> mascotas, LocalDate fecha, String ruta) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("====================");

        List<MascotaJson> ordenadas = new ArrayList<>(mascotas);
        ordenadas.sort(Comparator.comparing(MascotaJson::nombre));

        int total = 0;
        for (MascotaJson m : ordenadas) {
            for (var v : m.visitas()) {
                if (v.fecha().equals(fecha)) {
                    lineas.add(m.nombre() + " - " + v.motivo());
                    total++;
                }
            }
        }

        if (total == 0) {
            lineas.add("No hay visitas este día");
        }
        lineas.add("");
        lineas.add("Total de visitas: " + total);

        Files.write(Path.of(ruta), lineas);
        return total;
    }
}