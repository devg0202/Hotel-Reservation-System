import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.Scanner;
import java.sql.Statement;
import java.sql.ResultSet;

public class HotelReservationSystem {

    private static final String url = "jdbc:mysql://127.0.0.1:3306/hotel_management";

    private static final String username ="root";

    private static final String password = "@Ntaexam2024";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

        }catch(ClassNotFoundException e){
            System.out.println(e.getMessage());
        }
        try{
            // instance of connection interface
            Connection connection = DriverManager.getConnection(url,username,password);
            Statement statement = connection.createStatement();
           while(true){
               System.out.println();
               System.out.println("welcome to :");
               System.out.println("HOTEL MANAGEMENT SYSTEM");
               // instance of Scanner class
               Scanner input = new Scanner(System.in);

               System.out.println("1. Reserve a room");
               System.out.println("2. View Reservation");
               System.out.println("3. Get Room Number");
               System.out.println("4. Update Reservation");
               System.out.println("5. Delete Reservation");
               System.out.println("0. Exit");
               System.out.print("Choose an option : ");
               int choice = input.nextInt();
               switch(choice){
                   case 1:
                       reserveRoom(statement,input);
                       break;
                   case 2:
                       viewReservations(statement);
                       break;
                   case 3:
                       getRoomNumber(statement,input);
                       break;
                   case 4:
                       updateReservations(statement,input);
                       break;
                   case 5:
                       deleteReservation(statement,input);
                       break;
                   case 0:
                       exit(input);
                       input.close();
                       return;
                   default:
                       System.out.println("Invalid choice");
               }
           }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        } catch (InterruptedException e){
            throw new RuntimeException(e);
        }
    }
    public static void reserveRoom(Statement statement,Scanner input) throws SQLException{
        input.nextLine();
        System.out.print("Enter Guest Name : ");
        String guestName = input.nextLine();
        System.out.print("Enter contact number : ");
        String contactNumber = input.nextLine();
        System.out.print("Enter Room Number : ");
        int roomNumber = input.nextInt();
        System.out.print("Enter Room Price : ");
        double roomPrice = input.nextDouble();

        String sql = " INSERT INTO reservations (guest_name ,room_number ,contact_number,room_price) "+" VALUES (' "+guestName+"' , "+roomNumber+" , '"+contactNumber+" ', ' "+roomPrice+" '); ";
       try {
           int affectRows = statement.executeUpdate(sql);

           if(affectRows>0){
               System.out.println("Room Reserved");
           } else {
               System.out.println("Reserved Failed");
           }
       } catch(SQLException e){
           System.out.println(e.getMessage());
       }
    }
    public static void viewReservations(Statement statement) throws SQLException{
    String sql =" SELECT reservation_id ,guest_name ,room_number, contact_number,reservation_date ,room_price FROM reservations ";
    try{
        ResultSet resultSet = statement.executeQuery(sql);
        System.out.println("Current Reservation");
        System.out.println("\n");
        while(resultSet.next()){
             int reservationID = resultSet.getInt("reservation_id");
              String  guestName = resultSet.getString("guest_name");
              int roomNumber = resultSet.getInt("room_number");
              String contactNumber = resultSet.getString("contact_number");
              double roomPrice = resultSet.getDouble("room_price");
              String reservation_date =  resultSet.getString("reservation_date");
            System.out.println("Guest : '"+ guestName +"' is residing in Room Number : "+roomNumber);
            System.out.println( "Contact Number : "+contactNumber+"\n"+"Room Price : $"+roomPrice+"\n"+"Reserved On :"+reservation_date);
            System.out.println();
        }
    } catch(SQLException e){
        System.out.println(e.getMessage());
    }
    }
    public static void getRoomNumber(Statement statement,Scanner input) throws SQLException{
        System.out.print("Enter reservation ID : ");
      int reservationID= input.nextInt();
      input.nextLine();
        System.out.print("Enter Guest Name : ");
        String guestName = input.nextLine();

        String sql = "SELECT room_number From reservations where reservation_id = "+reservationID+" AND guest_name ='"+guestName+"';";
try {
    ResultSet resultSet = statement.executeQuery(sql);

    if (resultSet.next()) {
        int roomNumber = resultSet.getInt("room_number");
        System.out.println("Room Number for Reservation ID" + reservationID + " and Guest Name '" + guestName + "'" + " is " + roomNumber);
    }else {
        System.out.println("Room Number for Reservation ID " + reservationID + " is null");
    }
}catch(SQLException e){
    System.out.println(e.getMessage());
}

    }
    public static void updateReservations(Statement statement,Scanner input) throws SQLException{
        System.out.print("Enter reservation ID to update : ");
        int reservationID= input.nextInt();
        input.nextLine();
        if(!reservationExist(statement,reservationID)){
            System.out.println("Reservation ID does not exist");
            return ;
        }
        System.out.print("Enter new Name to update : ");
        String newName = input.nextLine();

        System.out.print("Enter new Room Number to update : ");
        int newRoomNumber = input.nextInt();
        input.nextLine();
        System.out.print("Enter new Contact Number to update : ");
        String newContactNumber = input.nextLine();

        System.out.print("Enter new Room Price to update : ");
        double newRoomPrice = input.nextDouble();

        String sql= "UPDATE reservations  SET guest_name = '"+newName+"' , "+ " room_number = "+newRoomNumber+", "+" contact_number = '"+newContactNumber+"',"+" room_price = "+newRoomPrice+" where reservation_id = "+reservationID+ ";";

       try {
           int affectedRows  = statement.executeUpdate(sql);

           if(affectedRows>0){
               System.out.println("Reservation Updated");
           }else{
               System.out.println("Reservation Update Failed");
           }
       }catch (SQLException e){
           System.out.println(e.getMessage());
       }
       }
       public static void deleteReservation(Statement statement,Scanner input) throws SQLException{

        System.out.print("Enter reservation ID to Delete : ");

        int reservationID= input.nextInt();

        if(!reservationExist(statement,reservationID)){
            System.out.println("Reservation ID does not exist");
            return ;
        }

        String sql ="Delete from reservations where reservation_id ="+reservationID;

        try{
            int affectedRows  = statement.executeUpdate(sql);

            if(affectedRows>0){
                System.out.println("Reservation Deleted");
            }else{
                System.out.println("Reservation Delete Failed");
            }

        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
    private static boolean reservationExist(Statement statement, int reservation_id) {
        try {
            String sql = "SELECT reservation_id FROM reservations where reservation_id = " + reservation_id;
            ResultSet resultSet = statement.executeQuery(sql);
            return resultSet.next();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }


    }
    public static void exit(Scanner input) throws InterruptedException{

                int i =5 ;
                System.out.print("Exiting System");
                while(i!=0){

                    System.out.print(".");
                    Thread.sleep(300);
                    i--;
                }
                System.out.println();
                System.out.println("Thanks for using Hotel Reservation System");
    }
}