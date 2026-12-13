package org.example.controlador.dao.impl;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.controlador.dao.CocheDao;
import org.example.modelo.Cliente;
import org.example.modelo.Coche;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;

public class JpaCocheDao implements CocheDao {
    private final EntityManagerFactory entityManagerFactory;

    public JpaCocheDao() {
        this.entityManagerFactory = Persistence.createEntityManagerFactory("default");
    }

    @Override
    public Coche save(Coche coche) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        var transaction = entityManager.getTransaction();

        try {
            transaction.begin();

            if (coche.getPropietario() != null) {
                coche.setPropietario(entityManager.merge(coche.getPropietario()));
            }

            entityManager.persist(coche);
            transaction.commit();

            return coche;

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            entityManager.close();
        }
    }

    @Override
    public Optional<Coche> findById(int id) throws SQLException {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

        try {
            Coche coche = entityManager.find(Coche.class, id);
            return Optional.ofNullable(coche);
        } finally {
            entityManager.close();
        }
    }

    @Override
    public List<Coche> findAll() throws SQLException {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

        try {
            return entityManager.createQuery(
                    "SELECT c FROM Coche c", Coche.class
            ).getResultList();
        } finally {
            entityManager.close();
        }
    }


    @Override
    public Optional<Coche> findByMatricula(String matricula) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();

        try {
            List<Coche> resultados = entityManager.createQuery(
                            """
                            SELECT DISTINCT c
                            FROM Coche c
                            LEFT JOIN FETCH c.propietario p
                            LEFT JOIN FETCH p.coches
                            WHERE c.matricula = :matricula
                            """, Coche.class)
                    .setParameter("matricula", matricula)
                    .getResultList();
            return resultados.stream().findFirst();

        } finally {
            entityManager.close();
        }
    }
    @Override
    public void update(Coche coche) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        entityManager.merge(coche);
        if (coche.getPropietario() != null) {
            entityManager.merge(coche.getPropietario());
        }
        entityManager.getTransaction().commit();
        entityManager.close();
    }

    @Override
    public void delete(Coche coche) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        // Asegurarse de que el coche
        coche = entityManager.merge(coche);
        entityManager.remove(coche);
        entityManager.getTransaction().commit();
        entityManager.close();
    }


    @Override
    public List<Coche> findByPropietario(Cliente cliente) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            return entityManager.createQuery(
                            "SELECT c FROM Coche c WHERE c.propietario.id = :idCliente",
                            Coche.class)
                    .setParameter("idCliente", cliente.getId())
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }
}
