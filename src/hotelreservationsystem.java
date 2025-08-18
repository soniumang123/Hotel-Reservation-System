import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Scanner;

public class hotelreservationsystem {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";

    private static final String username = "root";

    private static final String password = "umang@123";

    public static void main(String[] args) throws ClassNotFoundException, SQLException{
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            System.out.println(e.getMessage());

        }
        try{
            Connection conn = DriverManager.getConnection(url,username,password);

            while(true){
                System.out.println();
                System.out.println("Hotel Management System");
                Scanner sc=new Scanner(System.in);
                System.out.println("1. RESERVE A ROOM");
                System.out.println("2. VIEW RESERVATION");
                System.out.println("3. GET ROOM NUMBER");
                System.out.println("4. UPDATE RESERVATION");
                System.out.println("5. DELETE RESERVATION");
                System.out.println("0. EXIT");
                System.out.print("CHOOSE YOUR OPTION: ");
                int choice = sc.nextInt();
                switch(choice){
                    case 1:
                        reserveRoom(conn,sc);
                        break;
                    case 2:
                        viewReservation(conn,sc);
                        break;
                    case 3:
                        getRoomNumber(conn,sc);
                        break;
                    case 4:
                        updateReservation(conn,sc);
                        break;
                    case 5:
                        DeleteReservation(conn,sc);
                        break;
                    case 0:
                        exit();
                        sc.close();
                        return;
                    default:
                        System.out.println("INVALID CHOICE TRY AGAIN.");
                }
            }
        } catch(SQLException s){
            System.out.println(s.getMessage());
        } catch(InterruptedException e){
            throw new RuntimeException(e);
        }

    }



    private static void reserveRoom(Connection conn, Scanner sc) {
        System.out.print("ENTER GUEST NAME: ");
        String guest_name= sc.next();
        sc.nextLine();
        System.out.print("ENTER ROOM NUMBER: ");
        int room_no = sc.nextInt();
        System.out.print("ENTER CONTACT NUMBER: ");
        String contact_no = sc.next();

        String sql = " INSERT INTO reservations (guest_name,room_no,contact_no)" + "VALUES ('" + guest_name + "'," + room_no + ",'" + contact_no + "')";
        try(Statement stat = conn.createStatement()){
            int affectedRows = stat.executeUpdate(sql);

            if(affectedRows > 0){
                System.out.println("Reservation successful!");
            }else{
                System.out.println("Reservation failed.");
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    private static void viewReservation(Connection conn, Scanner sc )throws SQLException{
        String sql = "SELECT reservation_id,guest_name,room_no,contact_no,reservation_date FROM reservations";
        try(Statement stat = conn.createStatement();
            ResultSet rs = stat.executeQuery(sql)){
            while(rs.next()){
                int reservationID = rs.getInt("reservation_id");
                String guest_name = rs.getString("guest_name");
                int room_no = rs.getInt("room_no");
                String contact_no = rs.getString("contact_no");
                String reservationDate = rs.getTimestamp("reservation_date").toString();
                System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s |\n",
                        reservationID,guest_name,room_no,contact_no,reservationDate);
            }
        }


    }
    private static void getRoomNumber(Connection conn, Scanner sc){
        try{
            System.out.print("Enter reservation ID: ");
            int reservationId = sc.nextInt();
            System.out.print("Enter guest name: ");
            String guest_name = sc.next();

            String sql = "SELECT room_no FROM reservations " + "WHERE reservation_id = " + reservationId + " AND guest_name = '" + guest_name + "'";
            try(Statement stat = conn.createStatement();
                ResultSet rs = stat.executeQuery(sql)){
                if(rs.next()){
                    int room_no = rs.getInt("room_no");
                    System.out.println("ROOM NUMBER FOR RESERVATION ID " + reservationId + " and Guest " + guest_name + " is: " + room_no );
                }else{
                    System.out.println("RESERVATION IS NOT FOUND FOR THE GIVEN ID AND GUEST NAME.");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();

        }

    }
    private static void updateReservation(Connection conn , Scanner sc){
        try{
            System.out.print("Enter reservation Id to update: " );
            int reservationID = sc.nextInt();
            sc.nextLine();
            if (!reservationExists(conn, reservationID)) {
                System.out.println("Reservation not found for the given ID.");
                return;
            }
            System.out.print("Enter new guest name: ");
            String new_guest_name = sc.nextLine();
            System.out.print("Enter new room number: ");
            int new_room_no = sc.nextInt();
            System.out.print("Enter new contact number: ");
            String newContact_no = sc.next();

            String sql = "UPDATE reservations SET guest_name = '" + new_guest_name + "' , " + "ROOM_NO = " + new_room_no + "," + " contact_no = '" + newContact_no + "'" + "WHERE reservation_id = " + reservationID;
            try(Statement stat = conn.createStatement()){
                int affectedRows = stat.executeUpdate(sql);

                if(affectedRows > 0){
                    System.out.println("Reservation updated successfully!");
                }else{
                    System.out.println("Reservation update failed");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }

    }
    private static void DeleteReservation(Connection conn , Scanner sc){
        try{
            System.out.print("Enter reservation ID to delete: ");
            int reservationID = sc.nextInt();

            if(!reservationExists(conn,reservationID)){
                System.out.println("RESERVATION NOT FOUND FOR THE GIVEN ID OR NAME ");
                return;
            }
            String sql = "DELETE FROM reservations WHERE reservation_id = " + reservationID;
            try(Statement stat = conn.createStatement()){
                int affectedRows = stat.executeUpdate(sql);

                if(affectedRows >0){
                    System.out.println("Deleted Successfully!");
                }else{
                    System.out.println("NOT DELETED");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    private static boolean reservationExists(Connection conn, int reservationID) {
        try{
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationID;

            try(Statement stat = conn.createStatement();
                ResultSet rs = stat.executeQuery(sql)){

                return rs.next();
            }
        }catch(SQLException E){
            E.printStackTrace();
            return false;
        }

    }

    public static void exit()throws InterruptedException{
        System.out.print("Exiting System");
        int i=5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(1000);
            i--;
        }
        System.out.println();
        System.out.println("Thank you! Welcome back again!!!");

    }
}