import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class CreateUsersTable {
    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 5432;
        String database = "nrts";
        String user = "postgres";
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                user_id  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                username    VARCHAR(50) NOT NULL UNIQUE,
                gender  VARCHAR(6) NOT NULL CHECK (gender IN ('Male', 'Female')),
                mobile  VARCHAR(13) NOT NULL,
                email   VARCHAR(100) NOT NULL UNIQUE,
                password_hash   TEXT NOT NULL,
                role    VARCHAR(13) NOT NULL CHECK (role IN ('Manager', 'Administrator', 'Viewer')),
                is_active   BOOLEAN NOT NULL DEFAULT TRUE,
                created_at TIMESTAMPTZ NOT NULL DEFAULT now()
            )
        """;

        char[] password = System.console().readPassword("Password for %s: ", user);

        try (Connection conn = DriverManager.getConnection(url, user, new String(password));
        Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("The users table is ready in the " + database + " database.");
        }
    }
}
