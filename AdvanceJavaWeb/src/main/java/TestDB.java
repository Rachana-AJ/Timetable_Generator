import java.sql.Connection;
import com.timetable.db.DBConnection;

public class TestDB {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null)
            System.out.println("Connected to MySQL ✅");
        else
            System.out.println("Connection Failed ❌");
    }
}