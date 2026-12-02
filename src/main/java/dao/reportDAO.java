package dao;

import db.DBConnection;
import java.sql.*;

public class reportDAO {
    // Dedicated Print Report Method
    private static void printReport(String title, String sql,
                                    String[] headers, int[] widths, Object... params) {

        int cols = headers.length;

        // Build the row format, e.g. "%-9.9s %-26.26s %9s%n"
        StringBuilder fmt = new StringBuilder();
        int lineWidth = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();

                for (int i = 0; i < cols; i++) {
                    if (isNumeric(meta.getColumnType(i + 1))) {
                        fmt.append("%").append(widths[i]).append("s");
                    } else {
                        fmt.append("%-").append(widths[i]).append(".").append(widths[i]).append("s");
                    }
                    if (i < cols - 1) {
                        fmt.append(" ");
                    }
                    lineWidth += widths[i] + (i < cols - 1 ? 1 : 0);
                }
                fmt.append("%n");
                String rowFormat = fmt.toString();

                // Title and header
                System.out.println();
                System.out.println("=".repeat(lineWidth));
                System.out.println(" " + title.toUpperCase());
                System.out.println("=".repeat(lineWidth));
                System.out.printf(rowFormat, (Object[]) headers);
                System.out.println("-".repeat(lineWidth));

                // Rows
                int count = 0;
                Object[] values = new Object[cols];
                while (rs.next()) {
                    for (int i = 0; i < cols; i++) {
                        String v = rs.getString(i + 1);
                        values[i] = (v == null) ? "N/A" : v;
                    }
                    System.out.printf(rowFormat, values);
                    count++;
                }

                // Footer
                System.out.println("-".repeat(lineWidth));
                if (count == 0) {
                    System.out.println("No records found.");
                } else {
                    System.out.println("Total records: " + count);
                }
                System.out.println("=".repeat(lineWidth));
            }

        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }

    private static boolean isNumeric(int sqlType) {
        return sqlType == Types.INTEGER || sqlType == Types.BIGINT
                || sqlType == Types.SMALLINT || sqlType == Types.TINYINT
                || sqlType == Types.DECIMAL || sqlType == Types.NUMERIC
                || sqlType == Types.FLOAT || sqlType == Types.DOUBLE
                || sqlType == Types.REAL;
    }


    public static void inventoryList(String itemType) {
        String sql = """
                SELECT i.item_code, i.item_name, c.category_name, i.unit,
                       COALESCE(SUM(b.quantity_on_hand), 0) AS available,
                       i.reorder_level
                FROM item i
                JOIN category c ON c.category_id = i.category_id
                LEFT JOIN stock_batch b ON b.item_id = i.item_id
                WHERE i.item_type = ?
                  AND i.is_active = TRUE
                GROUP BY i.item_id, i.item_code, i.item_name,
                         c.category_name, i.unit, i.reorder_level
                ORDER BY i.item_code
                """;

        String title = itemType.equals("Medicine")
                ? "Medicines Inventory List"
                : "Equipment Inventory List";

        printReport(title, sql,
                new String[]{"Code", "Item Name", "Category", "Unit", "Available", "Reorder"},
                new int[]   {9,      26,          22,         9,      9,           8},
                itemType);
    }


    public static void suppliersWithReceipts() {
        String sql = """
                SELECT COALESCE(s.supplier_name, 'N/A') AS supplier_label,
                       r.reference_no, r.receipt_date,
                       i.item_name, b.batch_number, b.quantity_received
                FROM stock_receipt r
                LEFT JOIN supplier s ON s.supplier_id = r.supplier_id
                JOIN stock_batch b   ON b.receipt_id  = r.receipt_id
                JOIN item i          ON i.item_id     = b.item_id
                ORDER BY supplier_label, r.receipt_date, i.item_name
                """;

        printReport("Suppliers and Stock Receipts", sql,
                new String[]{"Supplier", "Reference No", "Date", "Item Name", "Batch", "Qty Rcvd"},
                new int[]   {30,         14,             10,     24,          10,      8});
    }


    public static void transactionReport() {
        String sql = """
                SELECT t.transaction_id, t.transaction_date, t.transaction_type,
                       i.item_name, b.batch_number, t.quantity, s.full_name
                FROM inventory_transaction t
                JOIN stock_batch b ON b.batch_id = t.batch_id
                JOIN item i        ON i.item_id  = b.item_id
                JOIN staff s       ON s.staff_id = t.staff_id
                ORDER BY t.transaction_date DESC, t.transaction_id DESC
                """;

        printReport("Inventory Transaction Report", sql,
                new String[]{"ID", "Date and Time", "Type", "Item Name", "Batch", "Qty", "Recorded By"},
                new int[]   {5,    19,              8,      24,          10,      6,     18});
    }


    public static void lowStock() {
        String sql = """
                SELECT i.item_code, i.item_name, i.item_type,
                       COALESCE(SUM(b.quantity_on_hand), 0) AS available,
                       i.reorder_level
                FROM item i
                LEFT JOIN stock_batch b ON b.item_id = i.item_id
                WHERE i.is_active = TRUE
                GROUP BY i.item_id, i.item_code, i.item_name, i.item_type, i.reorder_level
                HAVING COALESCE(SUM(b.quantity_on_hand), 0) <= i.reorder_level
                ORDER BY i.item_code
                """;

        printReport("Low Stock Report", sql,
                new String[]{"Code", "Item Name", "Type", "Available", "Reorder"},
                new int[]   {9,      26,          10,     9,           8});
    }


    public static void expiringBatches(int days) {
        String sql = """
                SELECT i.item_code, i.item_name, b.batch_number, b.expiration_date,
                       b.quantity_on_hand,
                       DATEDIFF(b.expiration_date, CURDATE()) AS days_left,
                       CASE WHEN b.expiration_date < CURDATE()
                            THEN 'EXPIRED' ELSE 'Expiring soon' END AS status
                FROM stock_batch b
                JOIN item i ON i.item_id = b.item_id
                WHERE b.expiration_date IS NOT NULL
                  AND b.quantity_on_hand > 0
                  AND b.expiration_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)
                ORDER BY b.expiration_date
                """;

        printReport("Expired and Expiring Batches (within " + days + " days)", sql,
                new String[]{"Code", "Item Name", "Batch", "Expires", "On Hand", "Days Left", "Status"},
                new int[]   {9,      24,          10,      10,        8,         9,           14},
                days);
    }


    public static void masterList() {
        String sql = """
                SELECT i.item_code, i.item_name, i.item_type, c.category_name,
                       b.batch_number, b.expiration_date, b.quantity_on_hand,
                       COALESCE(s.supplier_name, 'N/A') AS supplier_label
                FROM item i
                JOIN category c           ON c.category_id = i.category_id
                LEFT JOIN stock_batch b   ON b.item_id     = i.item_id
                LEFT JOIN stock_receipt r ON r.receipt_id  = b.receipt_id
                LEFT JOIN supplier s      ON s.supplier_id = r.supplier_id
                ORDER BY i.item_code, b.expiration_date
                """;

        printReport("Master Inventory List", sql,
                new String[]{"Code", "Item Name", "Type", "Category", "Batch", "Expires", "On Hand", "Supplier"},
                new int[]   {9,      24,          10,     20,         10,      10,        8,         28});
    }
}
