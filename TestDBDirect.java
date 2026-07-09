import dbConnect.DataConnect;
import java.sql.Connection;

public class TestDBDirect {
    public static void main(String[] args) {
        System.out.println("Testing DB connection...");
        Connection conn = DataConnect.getConnection();
        if (conn == null) {
            System.out.println("FAILED: Connection is null!");
        } else {
            System.out.println("SUCCESS: Got connection: " + conn);
        }
    }
}
