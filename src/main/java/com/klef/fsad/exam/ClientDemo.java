package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.Scanner;

public class ClientDemo {

    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        // Initialize Hibernate SessionFactory
        sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Shipment.class)
                .buildSessionFactory();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Shipment Management System =====");
            System.out.println("1. Insert Shipment Record");
            System.out.println("2. Delete Shipment by ID (HQL with Named Parameters)");
            System.out.println("3. Display All Shipments");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    insertShipment(scanner);
                    break;
                case 2:
                    deleteShipmentById(scanner);
                    break;
                case 3:
                    displayAllShipments();
                    break;
                case 4:
                    System.out.println("Exiting...");
                    sessionFactory.close();
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    /**
     * I. Insert records using a persistent object
     */
    private static void insertShipment(Scanner scanner) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            System.out.println("\n----- Insert New Shipment -----");

            System.out.print("Enter Shipment Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Status (Pending/In Transit/Delivered): ");
            String status = scanner.nextLine();

            System.out.print("Enter Source Location: ");
            String sourceLocation = scanner.nextLine();

            System.out.print("Enter Destination Location: ");
            String destinationLocation = scanner.nextLine();

            System.out.print("Enter Tracking Number: ");
            String trackingNumber = scanner.nextLine();

            System.out.print("Enter Weight (kg): ");
            Double weight = scanner.nextDouble();

            System.out.print("Enter Shipping Cost: ");
            Double shippingCost = scanner.nextDouble();
            scanner.nextLine(); // consume newline

            // Create persistent object
            Shipment shipment = new Shipment();
            shipment.setName(name);
            shipment.setDate(new Date()); // Current date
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

            System.out.println("Shipment inserted successfully with ID: " + shipment.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Error inserting shipment: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    /**
     * II. Delete the record based on the ID using HQL with named parameters
     */
    private static void deleteShipmentById(Scanner scanner) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            System.out.println("\n----- Delete Shipment by ID -----");
            System.out.print("Enter Shipment ID to delete: ");
            Integer id = scanner.nextInt();
            scanner.nextLine(); // consume newline

            transaction = session.beginTransaction();

            // HQL DELETE query with named parameter
            String hql = "DELETE FROM Shipment s WHERE s.id = :shipmentId";
            Query<?> query = session.createQuery(hql);
            query.setParameter("shipmentId", id);

            int result = query.executeUpdate();
            transaction.commit();

            if (result > 0) {
                System.out.println("Shipment with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No shipment found with ID " + id);
            }

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Error deleting shipment: " + e.getMessage());
            e.printStackTrace();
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
            java.util.List<Shipment> shipments = query.getResultList();

            System.out.println("\n----- All Shipments -----");
            if (shipments.isEmpty()) {
                System.out.println("No shipments found.");
            } else {
                for (Shipment shipment : shipments) {
                    System.out.println(shipment);
                }
                System.out.println("Total shipments: " + shipments.size());
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Error retrieving shipments: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
