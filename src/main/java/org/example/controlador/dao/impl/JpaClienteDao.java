
package org.example.controlador.dao.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.EntityTransaction;
import org.example.controlador.dao.ClienteDao;
import org.example.modelo.Cliente;
import org.example.modelo.Coche;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JpaClienteDao implements ClienteDao {

    private final EntityManagerFactory entityManagerFactory;

    public JpaClienteDao() {
        this.entityManagerFactory =
                Persistence.createEntityManagerFactory("default");
    }

    @Override
    public Cliente save(Cliente cliente) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Cliente clienteManaged = em.merge(cliente);

            tx.commit();

            return clienteManaged;

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Cliente> findById(int id) {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            List<Cliente> resultados = em.createQuery("""
                    SELECT DISTINCT c
                    FROM Cliente c
                    LEFT JOIN FETCH c.coches
                    WHERE c.id = :id
                    """, Cliente.class)
                    .setParameter("id", id)
                    .getResultList();

            return resultados.stream().findFirst();

        } finally {
            em.close();
        }
    }

    @Override
    public List<Cliente> findAll() {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("""
                    SELECT DISTINCT c
                    FROM Cliente c
                    LEFT JOIN FETCH c.coches
                    """, Cliente.class)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public List<Cliente> findByModelo(String marca, String modelo) {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("""
                    SELECT DISTINCT cli
                    FROM Cliente cli
                    JOIN FETCH cli.coches
                    WHERE EXISTS (
                        SELECT co.id
                        FROM Coche co
                        WHERE co.propietario = cli
                        AND co.marca = :marca
                        AND co.modelo = :modelo
                    )
                    """, Cliente.class)
                    .setParameter("marca", marca)
                    .setParameter("modelo", modelo)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public void update(Cliente cliente) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.merge(cliente);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Cliente cliente) {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Cliente clienteGestionado = em.merge(cliente);
            em.remove(clienteGestionado);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Cliente> findByNombre(String nombre) {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery("""
                    SELECT c
                    FROM Cliente c
                    WHERE c.nombre = :nombre
                    """, Cliente.class)
                    .setParameter("nombre", nombre)
                    .getResultList();

        } finally {
            em.close();
        }
    }
}
