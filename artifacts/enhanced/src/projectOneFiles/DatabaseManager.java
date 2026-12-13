
package projectOneFiles;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Class used to manage connections to the SQLite database
public class DatabaseManager {

    // Location of the main application database
    private static final String DATABASE_URL = "jdbc:sqlite:contacts.db";

    // Establishes a connection to the main database
    public static Connection getConnection() throws SQLException {
        return getConnection(DATABASE_URL);
    }

    // Establishes a connection using a specified database location
    public static Connection getConnection(String databaseUrl)
            throws SQLException {

        return DriverManager.getConnection(databaseUrl);
    }

    // Initializes the main application database
    public static void initializeDatabase() throws SQLException {
        initializeDatabase(DATABASE_URL);
    }

    // Creates the contacts table and indexes if they don't exist
    public static void initializeDatabase(String databaseUrl)
            throws SQLException {

        // SQL statement used to create the contacts table
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS contacts (
                contact_id TEXT PRIMARY KEY,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                phone_number TEXT NOT NULL,
                address TEXT NOT NULL
            )
            """;

        // Creates an index for exact full-name searching
        String createNameIndexSQL = """
            CREATE INDEX IF NOT EXISTS idx_contacts_full_name
            ON contacts (
                lower(trim(first_name) || ' ' || trim(last_name))
            )
            """;

        // Creates an index for alphabetical sorting
        String createSortIndexSQL = """
            CREATE INDEX IF NOT EXISTS idx_contacts_name_sort
            ON contacts (
                lower(trim(first_name)),
                lower(trim(last_name)),
                contact_id
            )
            """;

        // Opens a database connection
        try (Connection connection = getConnection(databaseUrl);
             Statement statement = connection.createStatement()) {

            // Creates the contacts table if needed
            statement.executeUpdate(createTableSQL);

            // Creates both indexes if they don't already exist
            statement.executeUpdate(createNameIndexSQL);
            statement.executeUpdate(createSortIndexSQL);
        }
    }

    // Tests the database connection and initialization
    public static void main(String[] args) {

        try {
            initializeDatabase();

            System.out.println("Successfully connected to SQLite!");
            System.out.println("Contacts table initialized successfully.");
            System.out.println("Name index initialized successfully.");
            System.out.println("Sorting index initialized successfully.");

        } catch (SQLException e) {

            System.out.println("Database initialization failed.");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
