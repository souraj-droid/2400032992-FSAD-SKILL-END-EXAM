package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

public class AutomatedDemo {

    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        System.out.println("===== HIBERNATE HQL SHIPMENT DEMO =====\n");

        // Initialize Hibernate SessionFactory
        sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Shipment.class)
                .buildSessionFactory();

        System.out.println("[INFO] Hibernate SessionFactory initialized successfully\n");

        // I. INSERT RECORDS using persistent objects
        System.out.println("===== I. INSERTING RECORDS (Persistent Objects) =====");
        Shipment shipment1 = insertShipment("Laptop Package", "In Transit", 
                "New York", "Los Angeles", "TRK001", 2.5, 25.50);
        
        Shipment shipment2 = insertShipment("Mobile Phones", "Pending", 
                "Chicago", "Houston", "TRK002", 5.0, 45.00);
        
        Shipment shipment3 = insertShipment("Documents", "Delivered", 
                "Boston", "Seattle", "TRK003", 0.5, 12.00);

        System.out.println("[SUCCESS] Inserted 3 shipment records\n");

        // Display all shipments
        System.out.println("===== ALL SHIPMENTS AFTER INSERT =====");
        displayAllShipments();

        // II. DELETE RECORD using HQL with named parameters
        System.out.println("\n===== II. DELETING RECORD (HQL with Named Parameters) =====");
        System.out.println("[INFO] Deleting shipment with ID: " + shipment2.getId());
        deleteShipmentById(shipment2.getId());
        System.out.println("[SUCCESS] Deleted shipment with ID: " + shipment2.getId() + "\n");

        // Display all shipments after delete
        System.out.println("===== ALL SHIPMENTS AFTER DELETE =====");
        displayAllShipments();

        // Additional HQL Query Examples
        System.out.println("\n===== ADDITIONAL HQL QUERIES =====");
        
        // Query 1: Find by status
        System.out.println("\n1. Query: Find shipments with status 'In Transit'");
        queryByStatus("In Transit");
        
        // Query 2: Count total shipments
        System.out.println("\n2. Query: Count total shipments");
        countShipments();

        // Cleanup
        sessionFactory.close();
        System.out.println("\n[INFO] Hibernate SessionFactory closed");
        System.out.println("===== DEMO COMPLETED =====");
    }

    /**
     * I. Insert records using a persistent object
     */
    private static Shipment insertShipment(String name, String status, 
            String sourceLocation, String destinationLocation, 
            String trackingNumber, Double weight, Double shippingCost) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        Shipment shipment = null;

        try {
            // Create persistent object
            shipment = new Shipment();
            shipment.setName(name);
            shipment.setDate(new Date());
            shipment.setStatus(status);
            shipment.setSourceLocation(sourceLocation);
            shipment.setDestinationLocation(destinationLocation);
            shipment.setTrackingNumber(trackingNumber);
            shipment.setWeight(weight);
            shipment.setShippingCost(shippingCost);

            // Begin transaction and save the persistent object
            transaction = session.beginTransaction();
            session.save(shipment);
            transaction.commit();

            System.out.println("  [INSERT] ID=" + shipment.getId() + ", Name=" + name + 
                    ", Status=" + status + ", Tracking=" + trackingNumber);

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error inserting shipment: " + e.getMessage());
        } finally {
            session.close();
        }
        return shipment;
    }

    /**
     * II. Delete the record based on the ID using HQL with named parameters
     */
    private static void deleteShipmentById(Integer id) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // HQL DELETE query with named parameter :shipmentId
            String hql = "DELETE FROM Shipment s WHERE s.id = :shipmentId";
            Query<?> query = session.createQuery(hql);
            query.setParameter("shipmentId", id);

            int result = query.executeUpdate();
            transaction.commit();

            System.out.println("  [DELETE] Rows affected: " + result);
            System.out.println("  [HQL] " + hql);
            System.out.println("  [PARAM] shipmentId = " + id);

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error deleting shipment: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /**
     * Display all shipments using HQL SELECT query
     */
    private static void displayAllShipments() {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // HQL SELECT query
            String hql = "FROM Shipment";
            Query<Shipment> query = session.createQuery(hql, Shipment.class);
            List<Shipment> shipments = query.getResultList();

            System.out.println("  [HQL] " + hql);
            System.out.println("  Results:");
            if (shipments.isEmpty()) {
                System.out.println("    No shipments found.");
            } else {
                for (Shipment shipment : shipments) {
                    System.out.println("    - ID=" + shipment.getId() + 
                            ", Name=" + shipment.getName() + 
                            ", Status=" + shipment.getStatus() +
                            ", Tracking=" + shipment.getTrackingNumber());
                }
                System.out.println("  Total: " + shipments.size() + " shipment(s)");
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error retrieving shipments: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /**
     * Query shipments by status using HQL with named parameter
     */
    private static void queryByStatus(String status) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // HQL query with named parameter
            String hql = "FROM Shipment s WHERE s.status = :statusParam";
            Query<Shipment> query = session.createQuery(hql, Shipment.class);
            query.setParameter("statusParam", status);
            List<Shipment> shipments = query.getResultList();

            System.out.println("  [HQL] " + hql);
            System.out.println("  [PARAM] statusParam = " + status);
            System.out.println("  Results:");
            for (Shipment s : shipments) {
                System.out.println("    - ID=" + s.getId() + ", Name=" + s.getName());
            }
            System.out.println("  Found: " + shipments.size() + " shipment(s)");

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    /**
     * Count total shipments using HQL aggregate function
     */
    private static void countShipments() {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // HQL aggregate query
            String hql = "SELECT COUNT(s) FROM Shipment s";
            Query<Long> query = session.createQuery(hql, Long.class);
            Long count = query.uniqueResult();

            System.out.println("  [HQL] " + hql);
            System.out.println("  Total shipments count: " + count);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Error: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
