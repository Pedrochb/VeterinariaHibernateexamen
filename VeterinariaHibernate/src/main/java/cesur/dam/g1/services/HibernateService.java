package cesur.dam.g1.services;

import cesur.dam.g1.models.Mascota;
import cesur.dam.g1.repositories.MascotaRepository;
import cesur.dam.g1.repositories.VisitaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class HibernateService {

    private final SessionFactory sf;
    private final MascotaRepository mascotaRepository;
    private final VisitaRepository visitaRepository;

    public HibernateService(SessionFactory sf,
                            MascotaRepository mascotaRepository,
                            VisitaRepository visitaRepository) {
        this.sf = sf;
        this.mascotaRepository = mascotaRepository;
        this.visitaRepository = visitaRepository;
    }

    public Mascota guardarMascotaConVisitas(Mascota mascota) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Mascota guardada = mascotaRepository.save(mascota);
            tx.commit();
            return guardada;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public Mascota buscarFichaCompleta(Integer idMascota) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Mascota ficha = mascotaRepository.findFichaCompleta(idMascota).orElse(null);
            tx.commit();
            return ficha;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}