package cesur.dam.g1.repositories;

import cesur.dam.g1.models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class VisitaRepository implements Repository<Visita,Integer> {

    private final SessionFactory sessionFactory;

    public VisitaRepository(SessionFactory sf){
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Visita> findById(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Visita.class,id)
        );
    }

    @Override
    public List<Visita> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Visita", Visita.class)
                .getResultList();
    }

    @Override
    public Visita save(Visita entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != null
                && session.find(Visita.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Visita entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    public List<Visita> findByImporteMayorQue(BigDecimal importeMinimo) {
        return this.sessionFactory.getCurrentSession()
                .createQuery(
                        "FROM Visita v JOIN FETCH v.mascota WHERE v.importe > :importe ORDER BY v.importe DESC",
                        Visita.class)
                .setParameter("importe", importeMinimo)
                .getResultList();
    }
}