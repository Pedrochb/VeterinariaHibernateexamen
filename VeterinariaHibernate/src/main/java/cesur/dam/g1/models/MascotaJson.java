package cesur.dam.g1.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MascotaJson(String nombre,
                          String especie,
                          LocalDate fechaNacimiento,
                          String nombreDueno,
                          String telefonoDueno,
                          LocalDate ultimaVisita,
                          List<VisitaJson> visitas) {
}
