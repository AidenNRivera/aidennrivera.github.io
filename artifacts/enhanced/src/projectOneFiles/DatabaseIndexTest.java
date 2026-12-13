
package projectOneFiles;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Class used to check how SQLite performs name searches
public class DatabaseIndexTest {

    public static void main(String[] args) {

        try {
            // Makes sure the database and name index exist
            DatabaseManager.initializeDatabase();

            System.out.println("===== SQLite Query Plan Analysis =====");

            // Tests whether exact-name searching uses the index
            String exactNameSQL = """
                EXPLAIN QUERY PLAN
                SELECT *
                FROM contacts
                WHERE lower(trim(first_name) || ' ' ||
                            trim(last_name)) = ?
                """;

            System.out.println("\nExact Name Search:");
            displayQueryPlan(exactNameSQL, "john smith");

            // Tests how SQLite handles prefix searching
            String prefixSQL = """
                EXPLAIN QUERY PLAN
                SELECT *
                FROM contacts
                WHERE substr(
                    lower(trim(first_name) || ' ' ||
                          trim(last_name)),
                    1,
                    length(?)
                ) = ?
                """;

            System.out.println("\nPrefix Search:");
            displayQueryPlan(prefixSQL, "jo", "jo");

            // Tests how SQLite handles alphabetical sorting
            String sortedSQL = """
                EXPLAIN QUERY PLAN
                SELECT *
                FROM contacts
                ORDER BY lower(trim(first_name)),
                         lower(trim(last_name)),
                         contact_id
                """;

            System.out.println("\nAlphabetical Sorting:");
            displayQueryPlan(sortedSQL);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Displays the query plan for a SQL statement
    private static void displayQueryPlan(
            String sql, String... parameters) throws SQLException {

        // Opens a connection to the main database
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            // Adds any parameters required by the SQL statement
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }

            // Runs the query plan without retrieving contact records
            try (ResultSet results = statement.executeQuery()) {

                while (results.next()) {

                    // Displays how SQLite plans to execute the query
                    System.out.println(results.getString("detail"));
                }
            }
        }
    }
}
