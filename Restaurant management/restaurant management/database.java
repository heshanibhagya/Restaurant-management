import java.sql.*;
public class database {
    public static void main (String[] args) {
        String url = "jdbc:mysql://localhost:3306/restaurant";
        String user = "root";
        String password = "1234";
        String query = "SELECT * FROM  menu_items ";
        String query = "SELECT * FROM  orders ";
        String query = "SELECT * FROM  order_items";
        String query = "SELECT * FROM   payments";
        ;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            connection connetion = DriverManager.getConnection(url,user,password);
            Statement statement=connetion.createStatement();
            Statement.executeQuery(query);
        }catch (Exception e) {
            system.out.println(e);
        }

    }
}
