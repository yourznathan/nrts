import java.sql.Connection; // Class that handles link to the database
import java.sql.DriverManager; 
import java.sql.ResultSet; // Class that holds what comes back
import java.sql.Statement; // Class that sends SQL

public class ConnectTest{
    public static void main(String[] args) throws Exception{
        String host = "localhost"; // IP address of the computer running PostgreSQL
        int port = 5432; // port PostgreSQL listens on
        String database = "nrts";
        String user = "postgres"; // username

        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        char[] password = System.console().readPassword("Password for %s: ", user);

        // 'try' closes the connection automatically when the block ends
        try (Connection conn = DriverManager.getConnection(url, user, new String(password));
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT version()")) {
            rs.next();
            System.out.println("Connected to " + url);
            System.out.println(rs.getString(1));
        }
    }
}