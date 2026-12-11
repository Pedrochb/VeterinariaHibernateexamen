package cesur.dam.g1.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VisitaJson(LocalDate fecha, String motivo, BigDecimal importe) {
}
