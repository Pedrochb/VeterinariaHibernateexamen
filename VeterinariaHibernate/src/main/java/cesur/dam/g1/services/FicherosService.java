package cesur.dam.g1.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import cesur.dam.g1.models.MascotaJson;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class FicherosService {

    public List<MascotaJson> leerMascotas(String ruta) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper.readValue(Path.of(ruta).toFile(), new TypeReference<List<MascotaJson>>() {});
    }
}