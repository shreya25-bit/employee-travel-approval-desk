// Entry point of the Employee Travel Approval Desk application.
// Requires: Java 21, MySQL 8 with the travel_approval_desk schema loaded
// (see travel_approval_desk.sql) and MySQL Connector/J on the classpath.
public class TravelApprovalApp {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("      EMPLOYEE TRAVEL APPROVAL DESK (Java 21)");
        System.out.println("=================================================");
        new ConsoleUI().run();
    }
}