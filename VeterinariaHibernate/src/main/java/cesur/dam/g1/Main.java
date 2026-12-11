package cesur.dam.g1;

import cesur.dam.g1.models.MascotaJson;
import cesur.dam.g1.services.FicherosService;

import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        FicherosService ficheros = new FicherosService();

        titulo("H1 leerMascotas");
        List<MascotaJson> mascotas = ficheros.leerMascotas("mascotas.json");
        mascotas.forEach(m -> System.out.println(m.nombre() + " (" + m.especie() + ") - "
                + m.visitas().size() + " visitas"));
    }

    private static void titulo(String texto) {
        System.out.println("-".repeat(80));
        System.out.println(texto);
        System.out.println("-".repeat(80));
    }
}