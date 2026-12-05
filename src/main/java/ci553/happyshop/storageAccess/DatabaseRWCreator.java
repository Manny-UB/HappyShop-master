package ci553.happyshop.storageAccess;

// The DatabaseRWCreator class centralises database configuration
// and provides a concrete implementation of DatabaseRW (e.g., DerbyRW)

// Responsibilities:
// - Stores the database URL used to connect to the database
// - Creates an implementation of the DatabaseRW interface (e.g., DerbyRW, MySQL

// Benefits:
// - Database abstraction: the rest of the system depends on the
// DatabaseRW interface rather than a specific implementation
// - Easy future changes: switching to another database only
// requires modifying this class
// - Centralised creation: database object creation is managed
// in one place instead of scattered across the system
public class DatabaseRWCreator {

    // Can be changed to other databases in the future
    // (e.g., MySQL or SQLite)
    public static String dbURL = "jdbc:derby:happyShopDB";

    // This method creates and returns an instance of a class that implements the DatabaseRW interface.
    // Currently, it returns an instance of DerbyRW, which is the implementation for the Derby database.
    // In the future, this method could be modified to return different implementations
    public static DatabaseRW createDatabaseRW() {
        return new DerbyRW();
    }
}

