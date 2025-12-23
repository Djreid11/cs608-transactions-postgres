package cs608;

import java.sql.*;

public class TransactionDemo {

  static Connection connect(String url, String user, String pass) throws SQLException {
    Connection conn = DriverManager.getConnection(url, user, pass);
    conn.setAutoCommit(false);
    conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
    return conn;
  }

  static void printTables(Connection conn) throws SQLException {
    System.out.println("---- Product ----");
    try (Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery("SELECT * FROM Product ORDER BY prodid")) {
      while (rs.next())
        System.out.printf("%s | %s | %d%n",
            rs.getString(1), rs.getString(2), rs.getInt(3));
    }

    System.out.println("---- Depot ----");
    try (Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery("SELECT * FROM Depot ORDER BY depid")) {
      while (rs.next())
        System.out.printf("%s | %s | %d%n",
            rs.getString(1), rs.getString(2), rs.getInt(3));
    }

    System.out.println("---- Stock ----");
    try (Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery("SELECT * FROM Stock ORDER BY prodid, depid")) {
      while (rs.next())
        System.out.printf("%s | %s | %d%n",
            rs.getString(1), rs.getString(2), rs.getInt(3));
    }
    System.out.println();
  }

  static void runTx(Connection conn, RunnableTx tx) throws SQLException {
    try {
      tx.run();
      conn.commit();
      System.out.println("COMMIT");
    } catch (Exception e) {
      conn.rollback();
      System.out.println("ROLLBACK: " + e.getMessage());
    }
    printTables(conn);
  }

  interface RunnableTx { void run() throws Exception; }

  public static void main(String[] args) throws Exception {
    if (args.length != 3) {
      System.out.println("Usage: java TransactionDemo <url> <user> <pass>");
      return;
    }

    Connection conn = connect(args[0], args[1], args[2]);

    System.out.println("INITIAL STATE");
    printTables(conn);

    // Transaction 1: delete product p1
    runTx(conn, () -> {
      PreparedStatement ps =
        conn.prepareStatement("DELETE FROM Product WHERE prodid='p1'");
      ps.executeUpdate();
    });

    conn.close();
  }
}

