package com.jobplatform.dao;

import com.jobplatform.model.Job;
import com.jobplatform.util.HibernateUtil;
import org.hibernate.Hibernate;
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
            System.out.println("DEBUG DAO: Saving job: " + job.getTitle());
            transaction = session.beginTransaction();
            session.persist(job);
            
            // Explicitly initialize employer BEFORE commit to prevent LazyInitializationException
            if (job.getEmployer() != null) {
                System.out.println("DEBUG DAO: Initializing employer for saved job");
                Hibernate.initialize(job.getEmployer());
            }
            
            transaction.commit();
            System.out.println("DEBUG DAO: Job saved successfully with ID: " + job.getId());
            return job;
        } catch (Exception e) {
            System.err.println("ERROR in save(): " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Error saving job", e);
        }
    }

    @Override
    public Optional<Job> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Job> query = session.createQuery(
                "FROM Job j LEFT JOIN FETCH j.employer WHERE j.id = :id", Job.class);
            query.setParameter("id", id);
            Job job = query.uniqueResult();
            // Explicitly initialize employer to prevent LazyInitializationException
            if (job != null && job.getEmployer() != null) {
                Hibernate.initialize(job.getEmployer());
            }
            return Optional.ofNullable(job);
        } catch (Exception e) {
            throw new RuntimeException("Error finding job by id", e);
        }
    }

    @Override
    public List<Job> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            System.out.println("DEBUG DAO: Opening session for findAll()");
            Query<Job> query = session.createQuery(
                "FROM Job j LEFT JOIN FETCH j.employer ORDER BY j.createdAt DESC", Job.class);
            List<Job> jobs = query.list();
            System.out.println("DEBUG DAO: Query returned " + jobs.size() + " jobs");
            
            // Explicitly initialize employer to prevent LazyInitializationException
            for (Job job : jobs) {
                if (job.getEmployer() != null) {
                    System.out.println("DEBUG DAO: Initializing employer for job " + job.getId());
                    Hibernate.initialize(job.getEmployer());
                } else {
                    System.out.println("DEBUG DAO: Job " + job.getId() + " has NULL employer!");
                }
            }
            System.out.println("DEBUG DAO: Returning " + jobs.size() + " jobs");
            return jobs;
        } catch (Exception e) {
            System.err.println("ERROR in findAll(): " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error finding all jobs", e);
        }
    }

    @Override
    public List<Job> findByEmployerId(Long employerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Job> query = session.createQuery(
                "FROM Job j LEFT JOIN FETCH j.employer WHERE j.employer.id = :employerId ORDER BY j.createdAt DESC", Job.class);
            query.setParameter("employerId", employerId);
            List<Job> jobs = query.list();
            // Explicitly initialize employer to prevent LazyInitializationException
            for (Job job : jobs) {
                if (job.getEmployer() != null) {
                    Hibernate.initialize(job.getEmployer());
                }
            }
            return jobs;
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
            List<Job> jobs = query.list();
            // Explicitly initialize employer to prevent LazyInitializationException
            for (Job job : jobs) {
                if (job.getEmployer() != null) {
                    Hibernate.initialize(job.getEmployer());
                }
            }
            return jobs;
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
