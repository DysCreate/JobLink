package com.jobplatform.dao;

import com.jobplatform.model.Application;
import com.jobplatform.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class ApplicationDAOImpl implements ApplicationDAO {

    @Override
    public Application save(Application application) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(application);
            transaction.commit();
            return application;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error saving application", e);
        }
    }

    @Override
    public Optional<Application> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Application application = session.get(Application.class, id);
            if (application != null) {
                // Initialize lazy-loaded relationships
                application.getJob().getTitle();
                application.getEmployee().getName();
            }
            return Optional.ofNullable(application);
        } catch (Exception e) {
            throw new RuntimeException("Error finding application by id", e);
        }
    }

    @Override
    public List<Application> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Application> query = session.createQuery(
                "FROM Application a LEFT JOIN FETCH a.job LEFT JOIN FETCH a.employee ORDER BY a.appliedAt DESC", 
                Application.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all applications", e);
        }
    }

    @Override
    public List<Application> findByJobId(Long jobId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Application> query = session.createQuery(
                "FROM Application a LEFT JOIN FETCH a.employee WHERE a.job.id = :jobId ORDER BY a.appliedAt DESC", 
                Application.class);
            query.setParameter("jobId", jobId);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding applications by job id", e);
        }
    }

    @Override
    public List<Application> findByEmployeeId(Long employeeId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Application> query = session.createQuery(
                "FROM Application a LEFT JOIN FETCH a.job j LEFT JOIN FETCH j.employer WHERE a.employee.id = :employeeId ORDER BY a.appliedAt DESC", 
                Application.class);
            query.setParameter("employeeId", employeeId);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Error finding applications by employee id", e);
        }
    }

    @Override
    public Optional<Application> findByJobIdAndEmployeeId(Long jobId, Long employeeId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Application> query = session.createQuery(
                "FROM Application a WHERE a.job.id = :jobId AND a.employee.id = :employeeId", 
                Application.class);
            query.setParameter("jobId", jobId);
            query.setParameter("employeeId", employeeId);
            return query.uniqueResultOptional();
        } catch (Exception e) {
            throw new RuntimeException("Error finding application by job and employee id", e);
        }
    }

    @Override
    public void update(Application application) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(application);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error updating application", e);
        }
    }

    @Override
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Application application = session.get(Application.class, id);
            if (application != null) {
                session.remove(application);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error deleting application", e);
        }
    }
}
