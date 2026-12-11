package cesur.dam.g1.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "mascota")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "especie", nullable = false)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false)
    private String nombreDueno;

    @Column(name = "telefono_dueno")
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "mascota",
            fetch = FetchType.LAZY,
            cascade = CascadeType.PERSIST)
    private List<Visita> visitas = new ArrayList<>();

    public void addVisita(Visita v) {
        v.setMascota(this);
        this.visitas.add(v);
    }

    public void removeVisita(Visita v) {
        this.visitas.remove(v);
        v.setMascota(null);
    }
}
