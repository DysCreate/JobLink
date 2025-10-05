package com.jobplatform.dao;

import com.jobplatform.model.Job;
import com.jobplatform.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class JobDAOImpl implements JobDAO {

    @Override
    public Job save(Job job) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(job);
            transaction.commit();
            return job;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error saving job", e);
        }
    }

    @Override
    public Optional<Job> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Job job = session.get(Job.class, id);
            if (job != null) {
                // Initialize lazy-loaded employer
                job.getEmployer().getName();
            }
            return Optional.ofNullable(job);
        } catch (Exception e) {
            throw new RuntimeException("Error finding job by id", e);
        }
    }

    @Override
    public List<Job> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Job> query = session.createQuery(
                "FROM Job j LEFT JOIN FETCH j.employer ORDER BY j.createdAt DESC", Job.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all jobs", e);
        }
    }

    @Override
    public List<Job> findByEmployerId(Long employerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Job> query = session.createQuery(
                "FROM Job j WHERE j.employer.id = :employerId ORDER BY j.createdAt DESC", Job.class);
            query.setParameter("employerId", employerId);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding jobs by employer id", e);
        }
    }

    @Override
    public List<Job> findByStatus(Job.Status status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Job> query = session.createQuery(
                "FROM Job j LEFT JOIN FETCH j.employer WHERE j.status = :status ORDER BY j.createdAt DESC", Job.class);
            query.setParameter("status", status);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding jobs by status", e);
        }
    }

    @Override
    public void update(Job job) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(job);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error updating job", e);
        }
    }

    @Override
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Job job = session.get(Job.class, id);
            if (job != null) {
                session.remove(job);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error deleting job", e);
        }
    }
}
