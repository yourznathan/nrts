import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SeedUsers {
   static final int ITERATIONS = 600_000;
   static final SecureRandom RANDOM = new SecureRandom();
   
   // username, gender, mobile, role (email = username@example.com)
   static final String[][] USERS = {
    // Administrators: lab technicians and system administrators
    {"peter.otieno", "Male", "+254700000001", "Administrator"},
    {"grace.wanjiru", "Female", "+254700000002", "Administrator"},
    {"brian.mutua", "Male", "+254700000003", "Administrator"},
    {"faith.achieng", "Female", "+254700000004", "Administrator"},
    // Viewers: lecturers or other staff who check lab readiness
    {"james.mwangi",     "Male",   "+254700000005", "Viewer"},
    {"mary.njeri",       "Female", "+254700000006", "Viewer"},
    {"daniel.kiprop",    "Male",   "+254700000007", "Viewer"},
    {"esther.wambui",    "Female", "+254700000008", "Viewer"},
    {"kevin.omondi",     "Male",   "+254700000009", "Viewer"},
    {"lucy.chebet",      "Female", "+254700000010", "Viewer"},
    {"samuel.kiptoo",    "Male",   "+254700000011", "Viewer"},
    {"ann.nyambura",     "Female", "+254700000012", "Viewer"},
    {"dennis.ouma",      "Male",   "+254700000013", "Viewer"},
    {"joyce.akinyi",     "Female", "+254700000014", "Viewer"},
    {"victor.kibet",     "Male",   "+254700000015", "Viewer"},
    {"caroline.muthoni", "Female", "+254700000016", "Viewer"},
    {"george.odhiambo",  "Male",   "+254700000017", "Viewer"},
    {"mercy.wairimu",    "Female", "+254700000018", "Viewer"},
    {"collins.wekesa",   "Male",   "+254700000019", "Viewer"},
    {"diana.atieno",     "Female", "+254700000020", "Viewer"},
   };

   public static void main(String[] args)throws Exception{
        String host = "localhost";
        int port = 5432;
        String database = "nrts";
        String user = "postgres";
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        char[] password = System.console().readPassword("Password for %s: ", user);

        try(Connection conn = DriverManager.getConnection(url, user, new String(password))) {
            // Stop if users were already added, so running this twice doesn't duplicate them
            try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) { // checks first whether the table already has users
                rs.next();
                if (rs.getInt(1) > 0) {
                    System.out.println("The users table already has " + rs.getInt(1) + " users. Nothing was added.");
                    return;
                }
            }

            conn.setAutoCommit(false); // all 20 users are saved together, else none are
            StringBuilder testPasswords = new StringBuilder();
            String insert = "INSERT INTO users (username, gender, mobile, email, password_hash, role) " + "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                for (String[] u : USERS) {
                    String plain = randomPassword(12);
                    ps.setString(1, u[0]);
                    ps.setString(2, u[1]);
                    ps.setString(3, u[2]);
                    ps.setString(4, u[0] + "@example.com");
                    ps.setString(5, hash(plain));
                    ps.setString(6, u[3]);
                    ps.executeUpdate();
                    testPasswords.append(u[0]).append("  ").append(plain).append(System.lineSeparator());
                    System.out.println("Added " + u[0] + " (" + u[3] + ")");
                }
            }
            conn.commit(); // commit is a transaction. Either all 20 users are saved, or, if something fails halfway, none are.
            Files.writeString(Path.of("test-passwords.txt"), testPasswords);
            System.out.println("20 users saved. Their test passwords are in test-passwords.txt");
        }
   }

   // PBKDF with HMAC-SHA-256: stored as pbkdf_sha256$iterations$salt$hash
   static String hash(String plain) throws Exception{
    byte[] salt = new byte[16];
    RANDOM.nextBytes(salt);
    PBEKeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, ITERATIONS, 256);
    byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    Base64.Encoder b64 = Base64.getEncoder();
    return "pbkdf2_sha256$" + ITERATIONS + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
   }

    static String randomPassword(int length){
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
