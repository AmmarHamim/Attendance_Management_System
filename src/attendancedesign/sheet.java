/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package attendancedesign;

/**
 *
 * @author ammar
 */
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import static java.awt.print.Printable.NO_SUCH_PAGE;
import static java.awt.print.Printable.PAGE_EXISTS;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class sheet extends javax.swing.JFrame {

    /**
     * Creates new form sheet
     */
    public sheet() {
        initComponents();
        connect();
        table_input();
        table_input2();
//        loadAttendanceData();
    }

    Connection con;
    PreparedStatement pst;

    public void connect() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");  //register
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost/attendance_management", "root", "8118"); //connection
            System.out.println("connected");
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

    }

    public void table_input() {

        int cnt;

        try {
            pst = con.prepareStatement("SELECT * FROM `stu_info`");

            ResultSet rs = pst.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            cnt = rsmd.getColumnCount();
            DefaultTableModel dtm = (DefaultTableModel) table.getModel();
            dtm.setRowCount(0);
            while (rs.next()) {
                Vector v = new Vector();
                for (int i = 1; i <= cnt; i++) {
                    v.add(rs.getString("ID"));
                    v.add(rs.getString("Name"));
                    v.add(rs.getString("Date Of Birth"));
                    v.add(rs.getString("Gender"));
                    v.add(rs.getString("Blood Group"));
                    v.add(rs.getString("Phone"));
                    v.add(rs.getString("Email"));
//                    v.add(rs.getString(""));
//                    v.add(false);
                }
                dtm.addRow(v);

            }
            dtm.fireTableDataChanged();
        } catch (SQLException ex) {
//            Logger.getLogger(sheet.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void table_input2() {

        int cnt;

        try {
            pst = con.prepareStatement("SELECT * FROM `stu_info`");

            ResultSet rs = pst.executeQuery();
            ResultSetMetaData rsmd = rs.getMetaData();
            cnt = rsmd.getColumnCount();
            DefaultTableModel dtm = (DefaultTableModel) table2.getModel();
            dtm.setRowCount(0);
            while (rs.next()) {
                Vector v = new Vector();
                for (int i = 1; i <= cnt; i++) {
                    v.add(rs.getString("ID"));
                    v.add(rs.getString("Name"));
//                    v.add(rs.getString("Status"));
                    v.add(false);
                }
                dtm.addRow(v);

            }
            dtm.fireTableDataChanged();
        } catch (SQLException ex) {
//            Logger.getLogger(sheet.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void loadAttendanceData() {

       try {
        // Prepare the query to fetch all columns from stu_atten
        pst = con.prepareStatement("SELECT * FROM stu_atten"); // Fetch all columns and rows

        ResultSet rs = pst.executeQuery();

        // Get the metadata of the result set to dynamically retrieve column names
        ResultSetMetaData rsMetaData = rs.getMetaData();
        int columnCount = rsMetaData.getColumnCount();

        // Create a DefaultTableModel to display the data
        DefaultTableModel model = new DefaultTableModel();

        // Add columns to the model based on the result set metadata
        for (int i = 1; i <= columnCount; i++) {
            model.addColumn(rsMetaData.getColumnName(i)); // Column names from the database
        }

        // Add additional columns for total 1s and total 0s
        model.addColumn("TP");
        model.addColumn("TA");
        model.addColumn("Percentage");

        // Process the result set and add data to the model
        while (rs.next()) {
            Object[] row = new Object[columnCount + 3]; // Array to hold one row's data, including new columns
            int countOnes = 0;  // Counter for 1s
            int countZeros = 0; // Counter for 0s

            // Populate the row with data from the result set
            for (int i = 1; i <= columnCount; i++) {
                Object value = rs.getObject(i);

                // Check for 1s and 0s in the data (assumes numeric data)
                if (i > 2 && value instanceof Integer) {
                    int intValue = (int) value;
                    if (intValue == 1) {
                        value = "P";
                        countOnes++;
                    } else if (intValue == 0) {
                        value = "A";
                        countZeros++;
                    }
                }
                row[i - 1] = value;
            }
            double percentage = ((double) countOnes / (countOnes + countZeros)) * 100;
            // Add the totals to the new columns
            row[columnCount] = countOnes;
            row[columnCount + 1] = countZeros;
            row[columnCount + 2] = String.format("%.2f", percentage) + " %";

            // Add the row to the table model
            model.addRow(row);
        }

        // Set the model to the table
        table3.setModel(model);

        // Adjust column widths for better readability
        for (int i = 0; i < columnCount + 3; i++) {
            if (i == 0 || i == 1) {
                table3.getColumnModel().getColumn(i).setPreferredWidth(100); // First two columns
            } else {
                table3.getColumnModel().getColumn(i).setPreferredWidth(80); // Other columns
            }
        }



        // Customize the table header appearance
JTableHeader header = table3.getTableHeader();
header.setFont(new Font("Arial", Font.BOLD, 12)); // Set bold font
header.setForeground(Color.WHITE); // Set text color to white
header.setBackground(new Color(0, 102, 204)); // Set background color to blue

// Apply the changes
header.setOpaque(true);

table3.setModel(model);  // Your existing code
   
//table3.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        // Prevent JTable from squeezing columns
table3.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);


table3.getColumnModel().getColumn(0).setPreferredWidth(80);
table3.getColumnModel().getColumn(1).setPreferredWidth(150);
table3.getColumnModel().getColumn(columnCount + 2).setPreferredWidth(100);
// Set smaller width for attendance columns ("P"/"A")
for (int i = 2; i < columnCount; i++) {
    table3.getColumnModel().getColumn(i).setPreferredWidth(100);
}





        // Set custom renderer for the "Percentage" column to make it bold and colorized
        table3.getColumnModel().getColumn(columnCount + 2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setFont(cell.getFont().deriveFont(Font.BOLD)); // Set the font to bold
                // Colorize based on percentage value
                if (value != null) {
                    String percentageStr = value.toString().replace("%", "").trim();
                    double percentage = Double.parseDouble(percentageStr);
                    if (percentage <= 50.0) {
                        cell.setForeground(Color.RED); // Less than 50% attendance
                    } else {
                        cell.setForeground(new Color(0, 128, 0)); // Green for 50% and above
                    }
                }
                return cell;
            }
        });

        // Set custom renderer for all attendance data ("P" as green, "A" as red)
        for (int i = 2; i < columnCount; i++) { // Assuming attendance columns start from index 2
            table3.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if ("P".equals(value)) {
                        cell.setForeground(new Color(0, 128, 0)); // Green for "P"
//                          cell.setForeground(Color.green);
                    } else if ("A".equals(value)) {
                        cell.setForeground(Color.RED); // Red for "A"
                    } else {
                        cell.setForeground(Color.BLACK); // Default for other values
                    }
                    return cell;
                }
            });
        }

    } catch (SQLException ex) {
        java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
    }

    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        id = new javax.swing.JTextField();
        name = new javax.swing.JTextField();
        birth = new com.toedter.calendar.JDateChooser();
        gender = new javax.swing.JComboBox<>();
        blood = new javax.swing.JComboBox<>();
        phone = new javax.swing.JTextField();
        email = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        cleartxt = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        search = new javax.swing.JButton();
        refresh = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        jPanel7 = new javax.swing.JPanel();
        clearsheet = new javax.swing.JButton();
        update = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        print = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        submitatn = new javax.swing.JButton();
        comboatn = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        date = new com.toedter.calendar.JDateChooser();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        table2 = new javax.swing.JTable();
        jPanel15 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        roll = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jComboBox4 = new javax.swing.JComboBox<>();
        individualReport = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        speceficPeriod = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        ID = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jComboBox5 = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jDateChooser3 = new com.toedter.calendar.JDateChooser();
        jLabel18 = new javax.swing.JLabel();
        jDateChooser4 = new com.toedter.calendar.JDateChooser();
        jPanel20 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        showfullreport = new javax.swing.JButton();
        printReady = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        printIndividual = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        rroll = new javax.swing.JTextField();
        searchh = new javax.swing.JButton();
        jPanel19 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        table3 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));

        jPanel2.setBackground(new java.awt.Color(204, 225, 218));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setText("Attendance System");
        jLabel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 344, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(505, 505, 505))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel1)
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jTabbedPane1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N

        jPanel3.setBackground(new java.awt.Color(204, 204, 255));

        jPanel4.setBackground(new java.awt.Color(204, 225, 218));
        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setText("Enter Student Details");
        jLabel3.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel4.setText("Student ID:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel5.setText("Student's Name:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setText("Date Of Birth:");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel7.setText("Gender:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel8.setText("Blood Group:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel9.setText("Phone:");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel10.setText("Email:");

        id.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        gender.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        gender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Male", "Female" }));

        blood.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        blood.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-" }));

        phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jButton6.setBackground(new java.awt.Color(204, 255, 255));
        jButton6.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jButton6.setText("Submit");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        cleartxt.setBackground(new java.awt.Color(255, 204, 204));
        cleartxt.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        cleartxt.setText("Clear");
        cleartxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cleartxtActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(293, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addGap(73, 73, 73))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(id)
                    .addComponent(name)
                    .addComponent(birth, javax.swing.GroupLayout.DEFAULT_SIZE, 195, Short.MAX_VALUE)
                    .addComponent(gender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(blood, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(phone)
                    .addComponent(email))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jButton6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(cleartxt)
                .addGap(63, 63, 63))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(41, 41, 41)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(birth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(gender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(blood, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(phone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(email, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(69, 69, 69)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton6)
                    .addComponent(cleartxt))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(204, 225, 218));

        jPanel5.setBackground(new java.awt.Color(204, 225, 218));
        jPanel5.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 30)); // NOI18N
        jLabel2.setText("Search Student:");

        search.setBackground(new java.awt.Color(204, 255, 255));
        search.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        search.setText("Search");
        search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchActionPerformed(evt);
            }
        });

        refresh.setBackground(new java.awt.Color(204, 255, 255));
        refresh.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        refresh.setText("Refresh");
        refresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43)
                .addComponent(search)
                .addGap(97, 97, 97)
                .addComponent(refresh)
                .addContainerGap(116, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(search)
                    .addComponent(refresh))
                .addContainerGap(28, Short.MAX_VALUE))
        );

        jPanel6.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        table.setBackground(new java.awt.Color(255, 204, 153));
        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Date Of Birth", "Gender", "Blood Group", "Phone", "Email"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(table);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 437, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(204, 225, 218));
        jPanel7.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        clearsheet.setBackground(new java.awt.Color(204, 255, 255));
        clearsheet.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        clearsheet.setText("Clear Sheet");
        clearsheet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearsheetActionPerformed(evt);
            }
        });

        update.setBackground(new java.awt.Color(204, 255, 255));
        update.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        update.setText("Update");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });

        delete.setBackground(new java.awt.Color(204, 255, 255));
        delete.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        delete.setText("Delete");
        delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteActionPerformed(evt);
            }
        });

        print.setBackground(new java.awt.Color(204, 255, 255));
        print.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        print.setText("Print");
        print.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                printActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(update)
                .addGap(176, 176, 176)
                .addComponent(delete)
                .addGap(133, 133, 133)
                .addComponent(print)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(clearsheet)
                .addGap(55, 55, 55))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(clearsheet)
                    .addComponent(update)
                    .addComponent(delete)
                    .addComponent(print))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Student", jPanel3);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));

        jPanel12.setBackground(java.awt.SystemColor.control);
        jPanel12.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(204, 204, 204), 4, true));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel19.setText("Course Code:");

        submitatn.setBackground(new java.awt.Color(204, 255, 255));
        submitatn.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        submitatn.setText("Submit");
        submitatn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                submitatnActionPerformed(evt);
            }
        });

        comboatn.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ICT-1201", "ICT-1202", "ICT-1203", "ICT-1204", "ICT-1205", "ICT-1207", "ICT-1209" }));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel11.setText("Date:");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(154, 154, 154)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(date, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(239, 239, 239)
                .addComponent(jLabel19)
                .addGap(18, 18, 18)
                .addComponent(comboatn, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 534, Short.MAX_VALUE)
                .addComponent(submitatn)
                .addGap(105, 105, 105))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(submitatn)
                .addGap(19, 19, 19))
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(comboatn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel12Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11)
                            .addComponent(date, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel19))))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(204, 204, 204), 4, true));

        table2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.String.class, java.lang.Boolean.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(table2);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 535, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Attendance", jPanel9);

        jPanel15.setBackground(new java.awt.Color(204, 204, 255));

        jPanel16.setBackground(new java.awt.Color(204, 204, 255));
        jPanel16.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        jPanel13.setBackground(new java.awt.Color(204, 225, 218));
        jPanel13.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 2, true));

        jLabel20.setFont(new java.awt.Font("Bell MT", 1, 20)); // NOI18N
        jLabel20.setText("For Individual Report");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel12.setText("Student ID:");

        roll.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel13.setText("Course Code:");

        jComboBox4.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ICT-1201", "ICT-1202", "ICT-1203", "ICT-1204", "ICT-1205", "ICT-1207", "ICT-1209" }));

        individualReport.setBackground(new java.awt.Color(204, 255, 255));
        individualReport.setFont(new java.awt.Font("Times New Roman", 1, 22)); // NOI18N
        individualReport.setText("Show");
        individualReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                individualReportActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(roll, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49))
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGap(146, 146, 146)
                        .addComponent(jLabel20))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGap(199, 199, 199)
                        .addComponent(individualReport, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20)
                .addGap(34, 34, 34)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(roll, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(44, 44, 44)
                .addComponent(individualReport)
                .addContainerGap(50, Short.MAX_VALUE))
        );

        jPanel14.setBackground(new java.awt.Color(204, 225, 218));
        jPanel14.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 2, true));

        speceficPeriod.setBackground(new java.awt.Color(204, 255, 255));
        speceficPeriod.setFont(new java.awt.Font("Times New Roman", 1, 22)); // NOI18N
        speceficPeriod.setText("Show");
        speceficPeriod.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                speceficPeriodActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Bell MT", 1, 20)); // NOI18N
        jLabel14.setText("For Specefic Period");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel15.setText("Student ID:");

        ID.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                IDActionPerformed(evt);
            }
        });

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel16.setText("Course Code:");

        jComboBox5.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ICT-1201", "ICT-1202", "ICT-1203", "ICT-1204", "ICT-1205", "ICT-1207", "ICT-1209" }));
        jComboBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox5ActionPerformed(evt);
            }
        });

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel17.setText("From:");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel18.setText("To");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ID, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(jLabel17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jDateChooser3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jDateChooser4, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(180, 180, 180)
                        .addComponent(jLabel14))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(212, 212, 212)
                        .addComponent(speceficPeriod)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel14)
                .addGap(21, 21, 21)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(ID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16)
                    .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(37, 37, 37)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jDateChooser4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17)
                    .addComponent(jDateChooser3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addComponent(speceficPeriod)
                .addGap(26, 26, 26))
        );

        jPanel20.setBackground(new java.awt.Color(204, 225, 218));
        jPanel20.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 2, true));

        jLabel21.setFont(new java.awt.Font("Bell MT", 1, 22)); // NOI18N
        jLabel21.setText("Full Report");

        showfullreport.setBackground(new java.awt.Color(204, 255, 255));
        showfullreport.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        showfullreport.setText("Show Full Report");
        showfullreport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showfullreportActionPerformed(evt);
            }
        });

        printReady.setBackground(new java.awt.Color(204, 255, 255));
        printReady.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        printReady.setText("For Printing");
        printReady.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                printReadyActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel20Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(printReady)
                .addGap(24, 24, 24))
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addGap(169, 169, 169)
                        .addComponent(showfullreport, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addGap(198, 198, 198)
                        .addComponent(jLabel21)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(printReady, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(showfullreport, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(73, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel14, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, 511, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel17.setBackground(new java.awt.Color(204, 225, 218));

        jPanel18.setBackground(new java.awt.Color(204, 225, 218));
        jPanel18.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        jLabel28.setFont(new java.awt.Font("Times New Roman", 0, 32)); // NOI18N
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("Report Section");

        printIndividual.setBackground(new java.awt.Color(204, 255, 255));
        printIndividual.setFont(new java.awt.Font("Times New Roman", 1, 22)); // NOI18N
        printIndividual.setText("Print");
        printIndividual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                printIndividualActionPerformed(evt);
            }
        });

        jLabel22.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        jLabel22.setText("Enter ID:");

        rroll.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        rroll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rrollActionPerformed(evt);
            }
        });

        searchh.setBackground(new java.awt.Color(204, 255, 255));
        searchh.setFont(new java.awt.Font("Times New Roman", 1, 20)); // NOI18N
        searchh.setText("Search");
        searchh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchhActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rroll, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchh)
                .addGap(37, 37, 37)
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(printIndividual, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(60, 60, 60))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(jLabel22)
                    .addComponent(rroll, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchh)
                    .addComponent(printIndividual))
                .addGap(25, 25, 25))
        );

        jPanel19.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 204, 255), 4, true));

        table3.setBackground(java.awt.SystemColor.control);
        table3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane3.setViewportView(table3);

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 858, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                .addGap(0, 11, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 539, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, 678, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Report", jPanel15);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchActionPerformed
        // TODO add your handling code here:
        try {
        String searchID = searchField.getText().trim(); // Replace 'searchField' with your text field variable name

        // Check if the user provided an ID
        if (searchID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an ID to search.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Query to search for the record by ID
        String sql = "SELECT * FROM stu_info WHERE ID = ?";
        pst = con.prepareStatement(sql);
        pst.setString(1, searchID);
        ResultSet rs = pst.executeQuery();

        // Clear the table before showing the search result
        DefaultTableModel model = (DefaultTableModel) table.getModel(); // Replace 'table' with your JTable variable name
        model.setRowCount(0);

        // Check if a record was found and display it
        if (rs.next()) {
            ResultSetMetaData rsMetaData = rs.getMetaData();
            int columnCount = rsMetaData.getColumnCount();

            Object[] row = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }
            model.addRow(row);
        } else {
            JOptionPane.showMessageDialog(this, "No record found with ID: " + searchID, "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error searching record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
    }//GEN-LAST:event_searchActionPerformed

    private void submitatnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_submitatnActionPerformed
        // TODO add your handling code here:
       String dateString;
        if (date.getDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy_MM_dd"); // Use a format that's safe for SQL column names
            dateString = sdf.format(date.getDate());
        } else {
            JOptionPane.showMessageDialog(null, "Date not selected");
            return;
        }

        try {
            DatabaseMetaData dbMeta = con.getMetaData();
            ResultSet columns = dbMeta.getColumns(null, null, "stu_atten", dateString);

            // Add a new column if it doesn't exist
            if (!columns.next()) {
                String addColumnSQL = "ALTER TABLE stu_atten ADD " + dateString + " INT DEFAULT 0";  // Use backticks around the column name
                pst = con.prepareStatement(addColumnSQL);
                pst.executeUpdate();
            }

            // Get the last column index for the attendance checkboxes
            int checkboxColumnIndex = table2.getColumnCount() - 1;

            // If the table is empty, show an error message
            if (table2.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "No students to update attendance for.");
                return;
            }
//            table3.setFont(new Font("Arial", Font.PLAIN, 28));  // Increase table font size
//table3.setRowHeight(30);  // Increase row height for better readability
//
//JTableHeader header = table3.getTableHeader();
//header.setFont(new Font("Arial", Font.BOLD, 29)); // Larger header font

            // Loop through the rows of the table and update attendance
            for (int row = 0; row < table2.getRowCount(); row++) {
                // Cast the value to Boolean
                Object value = table2.getValueAt(row, checkboxColumnIndex);
                Boolean isChecked = (value instanceof Boolean) ? (Boolean) value : Boolean.FALSE;
                int attendanceValue = isChecked ? 1 : 0;

                String iid = (String) table2.getValueAt(row, 0);  // ID
                String nname = (String) table2.getValueAt(row, 1); // Name

                // SQL to insert or update attendance data for the student
                String insertOrUpdateSQL = "INSERT INTO stu_atten (ID, Name, " + dateString + ") "
                        + "VALUES (?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE " + dateString + " = ?";
                pst = con.prepareStatement(insertOrUpdateSQL);
                pst.setString(1, iid);
                pst.setString(2, nname);
                pst.setInt(3, attendanceValue);
                pst.setInt(4, attendanceValue);
                pst.executeUpdate();
            }

            // Inform the user that attendance has been successfully updated
            JOptionPane.showMessageDialog(null, "Attendance updated successfully for " + dateString);

        } catch (SQLException ex) {
            // Log the error and show a message to the user
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(null, "Error updating attendance: " + ex.getMessage());
        }
//        loadAttendanceData();


    }//GEN-LAST:event_submitatnActionPerformed

    private void speceficPeriodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_speceficPeriodActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_speceficPeriodActionPerformed

    private void IDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_IDActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_IDActionPerformed

    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        String iid, nname, bbirth, ggender, bblood, pphone, eemail;
        iid = id.getText();
        nname = name.getText();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
        bbirth = sdf.format(birth.getDate());

        ggender = gender.getSelectedItem().toString();
        bblood = blood.getSelectedItem().toString();
        pphone = phone.getText();
        eemail = email.getText();

        try {
            pst = con.prepareStatement("INSERT INTO stu_info (`ID`, `Name`, `Date Of Birth`, `Gender`, `Blood Group`, `Phone`, `Email`) VALUES (?, ?, ?, ?, ?, ?, ?)");
            pst.setString(1, iid);
            pst.setString(2, nname);
            pst.setString(3, bbirth);
            pst.setString(4, ggender);
            pst.setString(5, bblood);
            pst.setString(6, pphone);
            pst.setString(7, eemail);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Saved");

            // Clear input fields
            id.setText("");
            name.setText("");
            birth.setDate(null);
            gender.setSelectedIndex(0);
            blood.setSelectedIndex(0);
            phone.setText("");
            email.setText("");
            id.requestFocus();
            table_input();
            table_input2();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage());
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void deleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteActionPerformed
        // TODO add your handling code here:
       String password = JOptionPane.showInputDialog(this, "Enter Password to Delete Record:", "Authorization Required", JOptionPane.WARNING_MESSAGE);

// Check if the user canceled the input
if (password == null) {
    return; // Do nothing if the user cancels
}

// Validate password (replace "admindelete" with your actual password)
if (password.equals("admindelete")) {
    // Get the selected row
    int selectedRow = table.getSelectedRow(); // Replace 'table' with your table variable name
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a row to delete");
        return;
    }

    // Get the ID from the selected row
    DefaultTableModel dtm = (DefaultTableModel) table.getModel(); // Replace 'table' with your table variable name
    String id = dtm.getValueAt(selectedRow, 0).toString(); // Assuming ID is in the first column

    // Confirm deletion
    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    try {
        // Delete the record from `stu_info`
        pst = con.prepareStatement("DELETE FROM stu_info WHERE ID = ?");
        pst.setString(1, id);
        int rowsAffected1 = pst.executeUpdate();

        // Delete the record from `stu_attend`
        pst = con.prepareStatement("DELETE FROM stu_atten WHERE ID = ?");
        pst.setString(1, id);
        int rowsAffected2 = pst.executeUpdate();

        if (rowsAffected1 > 0 || rowsAffected2 > 0) {
            JOptionPane.showMessageDialog(this, "Record deleted successfully from both databases");
            dtm.removeRow(selectedRow); // Remove the row from the table
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete the record from one or both databases");
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error deleting record: " + ex.getMessage());
    }
} else {
    // Show error if the password is incorrect
    JOptionPane.showMessageDialog(this, "Incorrect Password! Access Denied.", "Error", JOptionPane.ERROR_MESSAGE);
}

// Refresh the table data
table_input2();
// Optionally refresh attendance data
// loadAttendanceData();
       
    }//GEN-LAST:event_deleteActionPerformed

    private void printActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_printActionPerformed
        // TODO add your handling code here:
        JTable printTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(printTable);
        JPanel printPanel = new JPanel();
        printPanel.setLayout(new BorderLayout());
        printPanel.add(scrollPane, BorderLayout.CENTER);

        // Get the model of the current table (e.g., 'table')
        DefaultTableModel sourceModel = (DefaultTableModel) table.getModel();

        // Create a model for the new JTable
        DefaultTableModel targetModel = new DefaultTableModel();

        // Copy columns from source table to target table
        for (int col = 0; col < sourceModel.getColumnCount(); col++) {
            targetModel.addColumn(sourceModel.getColumnName(col));
        }

        // Copy rows from source table to target table
        for (int row = 0; row < sourceModel.getRowCount(); row++) {
            Vector rowData = new Vector();
            for (int col = 0; col < sourceModel.getColumnCount(); col++) {
                rowData.add(sourceModel.getValueAt(row, col));
            }
            targetModel.addRow(rowData);
        }

        // Set the target model to the new JTable
        printTable.setModel(targetModel);

        // Display the JPanel with the printed table in a dialog
        JFrame printFrame = new JFrame("Printed Table");
        printFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        printFrame.setSize(800, 600); // Adjust the size as needed
        printFrame.add(printPanel);
        printFrame.setVisible(true);

    }//GEN-LAST:event_printActionPerformed

    private void clearsheetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearsheetActionPerformed
       String password = JOptionPane.showInputDialog(this, "Enter Password to Clear Table Permanently:", "Authorization Required", JOptionPane.WARNING_MESSAGE);

// Check if the user canceled the input
if (password == null) {
    return; // Do nothing if the user cancels
}

// Validate password (replace "adminclear" with your actual password)
if (password.equals("adminclear")) {
    // Confirm clearing the entire table permanently
    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to permanently clear the table? This action cannot be undone.", "Confirm Clear", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) {
        return; // Exit if user chooses "No"
    }

    try {
        // Delete all rows from `stu_info`
        pst = con.prepareStatement("DELETE FROM stu_info");
        int rowsAffected1 = pst.executeUpdate();

        // Delete all rows from `stu_attend`
        pst = con.prepareStatement("DELETE FROM stu_atten");
        int rowsAffected2 = pst.executeUpdate();

        if (rowsAffected1 > 0 || rowsAffected2 > 0) {
            // Clear the table from the UI
            DefaultTableModel dtm = (DefaultTableModel) table.getModel(); // Replace 'table' with your table variable name
            dtm.setRowCount(0); // Clear all rows in the table

            JOptionPane.showMessageDialog(this, "Both tables cleared permanently. All records have been deleted.");
        } else {
            JOptionPane.showMessageDialog(this, "Both tables are already empty.");
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error clearing tables: " + ex.getMessage());
    }
} else {
    // Show error if the password is incorrect
    JOptionPane.showMessageDialog(this, "Incorrect Password! Access Denied.", "Error", JOptionPane.ERROR_MESSAGE);
}

// Refresh the table data
table_input2();

    }//GEN-LAST:event_clearsheetActionPerformed

    private void updateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateActionPerformed
        // TODO add your handling code here:
        int selectedRow = table.getSelectedRow();

        // If no row is selected, show a message and return
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to update!");
            return;  // Exit method if no row is selected
        }

        // Get the updated values from the input fields
        String idd = id.getText();
        String namee = name.getText();

        // Get the Date of Birth from the JDateChooser component
        java.util.Date dobDate = birth.getDate();  // JDateChooser for Date of Birth
        String dob = dobDate != null ? new java.text.SimpleDateFormat("dd MMM yyyy").format(dobDate) : ""; // Format to string

        // Get the selected Gender and Blood Group from JComboBox
        String genderr = gender.getSelectedItem().toString();  // JComboBox for Gender
        String bloodGrp = blood.getSelectedItem().toString();  // JComboBox for Blood Group

        // Get the Phone and Email from text fields
        int phone_numm = Integer.parseInt(phone.getText());
        String emaill = email.getText();

        // Get the ID of the selected row (assuming ID is the first column in JTable)
        DefaultTableModel dtm = (DefaultTableModel) table.getModel();
        String selectedId = dtm.getValueAt(selectedRow, 0).toString();

        // SQL UPDATE query to update data in the database
        String sql = "UPDATE stu_info SET ID = ?, Name = ?, `Date of Birth` = ?, Gender = ?, `Blood Group` = ?, Phone = ?, Email = ? WHERE ID = ?";

        try {
            // Prepare the SQL statement with parameters
            PreparedStatement pst = con.prepareStatement(sql);

            // Set the values in the SQL statement
            pst.setString(1, idd);
            pst.setString(2, namee);
            pst.setString(3, dob);  // Use formatted date string
            pst.setString(4, genderr);
            pst.setString(5, bloodGrp);
            pst.setInt(6, phone_numm);
            pst.setString(7, emaill);
            pst.setString(8, selectedId);  // ID condition for WHERE clause

            // Execute the UPDATE query
            pst.executeUpdate();

            // Show success message
            JOptionPane.showMessageDialog(this, "Record updated successfully!");

            // Update the JTable row with new values
            dtm.setValueAt(idd, selectedRow, 0);   // Update ID column
            dtm.setValueAt(namee, selectedRow, 1);  // Update Name column
            dtm.setValueAt(dob, selectedRow, 2);    // Update Date of Birth column
            dtm.setValueAt(genderr, selectedRow, 3); // Update Gender column
            dtm.setValueAt(bloodGrp, selectedRow, 4); // Update Blood Group column
            dtm.setValueAt(phone_numm, selectedRow, 5); // Update Phone column
            dtm.setValueAt(emaill, selectedRow, 6);   // Update Email column

            // Optionally, clear input fields after updating
            id.setText("");
            name.setText("");
            birth.setDate(null);  // Clear the Date of Birth JDateChooser
            gender.setSelectedIndex(0);  // Reset Gender JComboBox selection
            blood.setSelectedIndex(0);  // Reset Blood Group JComboBox selection
            phone.setText("");          // Clear Phone field
            email.setText("");          // Clear Email field

            // Set focus back to the ID field
            id.requestFocus();
            table_input2();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + ex.getMessage());
        }
    }//GEN-LAST:event_updateActionPerformed

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        // TODO add your handling code here:
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int selectedIndex = table.getSelectedRow();
        id.setText(model.getValueAt(selectedIndex, 0).toString());
        name.setText(model.getValueAt(selectedIndex, 1).toString());

        String dobString = model.getValueAt(selectedIndex, 2).toString();
        try {
            java.util.Date dob = new java.text.SimpleDateFormat("dd MMM yyyy").parse(dobString);
            birth.setDate(dob);  // Set the date in the JDateChooser
        } catch (ParseException e) {
            e.printStackTrace();
        }

        gender.setSelectedItem(model.getValueAt(selectedIndex, 3).toString());
        blood.setSelectedItem(model.getValueAt(selectedIndex, 4).toString());
        phone.setText(model.getValueAt(selectedIndex, 5).toString());
        email.setText(model.getValueAt(selectedIndex, 6).toString());
    }//GEN-LAST:event_tableMouseClicked

    private void cleartxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cleartxtActionPerformed
        // TODO add your handling code here:
        id.setText("");
        name.setText("");
        birth.setDate(null);
        gender.setSelectedIndex(0);  // Reset Gender JComboBox to default (first item)
        blood.setSelectedIndex(0);
        phone.setText("");          // Clear Phone field
        email.setText("");
    }//GEN-LAST:event_cleartxtActionPerformed

    private void showfullreportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showfullreportActionPerformed
        // TODO add your handling code here:
        loadAttendanceData();
    }//GEN-LAST:event_showfullreportActionPerformed

    private void refreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshActionPerformed
        // TODO add your handling code here:
       try {
        // Clear the table model
        DefaultTableModel model = (DefaultTableModel) table.getModel(); // Replace 'table' with your JTable variable name
        model.setRowCount(0); // Remove all existing rows

        // Reload the data into the table
        String sql = "SELECT * FROM stu_info"; // Query to fetch all data from stu_info
        pst = con.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        ResultSetMetaData rsMetaData = rs.getMetaData();
        int columnCount = rsMetaData.getColumnCount();

        // Add data to the table model
        while (rs.next()) {
            Object[] row = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }
            model.addRow(row);
        }

        // Show a short message on the UI
        JLabel refreshLabel = new JLabel("Table Refreshed!");
        refreshLabel.setHorizontalAlignment(SwingConstants.CENTER);
        refreshLabel.setFont(new Font("Arial", Font.BOLD, 14));
        refreshLabel.setForeground(Color.BLUE);

        JOptionPane optionPane = new JOptionPane(refreshLabel, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog("Refreshing");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Set a timer to hide the dialog automatically after 1 second
        new Timer(800, e -> dialog.setVisible(false)).start();
        dialog.setVisible(true);

    } catch (SQLException ex) {
        // Handle any SQL exception quietly
        ex.printStackTrace();
    }
    }//GEN-LAST:event_refreshActionPerformed

    // Call this method after setting the table model for individual report
private void adjustIndividualTableColumns(JTable table) {
    SwingUtilities.invokeLater(() -> {
        if (table.getParent() instanceof JViewport) {
            int tableWidth = ((JViewport) table.getParent()).getWidth(); // get viewport width
            if (tableWidth > 0) {
                table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
                table.getColumnModel().getColumn(0).setPreferredWidth(tableWidth / 4); // ID = 25%
                table.getColumnModel().getColumn(1).setPreferredWidth(tableWidth / 2); // Name = 50%
                table.getColumnModel().getColumn(2).setPreferredWidth(tableWidth / 4); // Percentage = 25%
            }
        }
    });
}


    private void individualReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_individualReportActionPerformed
        // TODO add your handling code here:
        
       
        
       try {
    String rollNumber = roll.getText().trim(); // Replace 'roll' with your text field variable name

    // Check if the roll number is provided
    if (rollNumber.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a roll number to search.", "Input Required", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Query to fetch all columns for the specific student
    String sql = "SELECT * FROM stu_atten WHERE ID = ?";
    pst = con.prepareStatement(sql);
    pst.setString(1, rollNumber);
    ResultSet rs = pst.executeQuery();

    ResultSetMetaData rsMetaData = rs.getMetaData();
    int columnCount = rsMetaData.getColumnCount();

    // Clear the table before showing the report
    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("ID");
    model.addColumn("Name");
    model.addColumn("Percentage");

    // Process the result set
    while (rs.next()) {
        String studentId = rs.getString("ID");
        String studentName = rs.getString("Name");

        int countOnes = 0;  // Counter for 'Present' (1)
        int countZeros = 0; // Counter for 'Absent' (0)

        // Iterate over attendance columns (from column 3 onward)
        for (int i = 3; i <= columnCount; i++) {
            Object value = rs.getObject(i);

            if (value instanceof Integer) {
                int intValue = (int) value;
                if (intValue == 1) {
                    countOnes++;
                } else if (intValue == 0) {
                    countZeros++;
                }
            }
        }

        // Calculate attendance percentage
        double percentage = (countOnes + countZeros > 0)
                ? ((double) countOnes / (countOnes + countZeros)) * 100
                : 0.0;

        // Add the row to the table model
        model.addRow(new Object[]{studentId, studentName, String.format("%.2f", percentage) + " %"});
    }

    // Set the model to the table
    table3.setModel(model);
    adjustIndividualTableColumns(table3);

    // Set custom renderer for the "Percentage" column to color it
    table3.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            cell.setFont(cell.getFont().deriveFont(Font.BOLD)); // Make text bold

            // Check the percentage value and set the text color
            if (value != null) {
                String percentageStr = value.toString().replace("%", "").trim();
                double percentage = Double.parseDouble(percentageStr);
                if (percentage <= 50.0) {
                    cell.setForeground(Color.RED); // Less than 50% attendance
                } else {
                    cell.setForeground(new Color(0, 128, 0)); // Green for 50% and above
                }
            }

            return cell;
        }
    });

    // Display success message
//    JOptionPane.showMessageDialog(this, "Individual report loaded successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

        JLabel successLabel = new JLabel("Individual report loaded successfully!");
        successLabel.setHorizontalAlignment(SwingConstants.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 14));
        successLabel.setForeground(new Color(0, 128, 0)); // Green for success

        JOptionPane optionPane = new JOptionPane(successLabel, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(this, "Success");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Timer to close the dialog automatically after 1.5 seconds
        new Timer(700, e -> dialog.dispose()).start();

        dialog.setVisible(true);

    

} catch (SQLException ex) {
    JOptionPane.showMessageDialog(this, "Error loading individual report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    ex.printStackTrace();
}

        
    }//GEN-LAST:event_individualReportActionPerformed

    private void printIndividualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_printIndividualActionPerformed
        // TODO add your handling code here:
        
       try {
        if (table3.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data available to print!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        PrinterJob printerJob = PrinterJob.getPrinterJob();

        printerJob.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            // Page width
            double pageWidth = pageFormat.getImageableWidth();

            // Header: Attendance Report
            String headerText = "Attendance Report";
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            int headerX = (int) ((pageWidth - fm.stringWidth(headerText)) / 2);
            g2d.drawString(headerText, headerX, 20);

            // Date in dd-MM-yyyy format
            java.time.LocalDate now = java.time.LocalDate.now();
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy");
            String dateText = "Date: " + now.format(formatter);

            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            fm = g2d.getFontMetrics();
            int dateX = (int) ((pageWidth - fm.stringWidth(dateText)) / 2);
            g2d.drawString(dateText, dateX, 40);

            // Offset table below header
            g2d.translate(0, 50);

            // Scale table to fit page
            double scaleX = pageFormat.getImageableWidth() / table3.getWidth();
            double scaleY = pageFormat.getImageableHeight() / (table3.getHeight() + 50); // account for header space
            double scale = Math.min(scaleX, scaleY);
            g2d.scale(scale, scale);

            // Print table
            table3.printAll(g2d);

            return Printable.PAGE_EXISTS;
        });

        if (printerJob.printDialog()) {
            printerJob.print();
        } else {
            JOptionPane.showMessageDialog(this, "Printing cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }

    } catch (PrinterException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error while printing: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_printIndividualActionPerformed

    private void rrollActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rrollActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rrollActionPerformed

    private void searchhActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchhActionPerformed
        // TODO add your handling code here:
        
        try {
        String rollNumber = rroll.getText().trim(); // Replace 'roll' with your text field variable name

        // Check if the roll number is provided
        if (rollNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a roll number to search.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Query to fetch the student's individual report based on the roll number
        String sql = "SELECT * FROM stu_atten WHERE ID = ?";
        pst = con.prepareStatement(sql);
        pst.setString(1, rollNumber);
        ResultSet rs = pst.executeQuery();

        ResultSetMetaData rsMetaData = rs.getMetaData();
        int columnCount = rsMetaData.getColumnCount();

        // Clear the table before showing the report
        DefaultTableModel model = new DefaultTableModel();

        // Add column names to the model
        for (int i = 1; i <= columnCount; i++) {
            model.addColumn(rsMetaData.getColumnName(i));
        }
        model.addColumn("TP"); // Total Present
        model.addColumn("TA"); // Total Absent
        model.addColumn("Percentage");

        // Process the result set
        while (rs.next()) {
            Object[] row = new Object[columnCount + 3];
            int countOnes = 0;  // Counter for 1s
            int countZeros = 0; // Counter for 0s

            for (int i = 1; i <= columnCount; i++) {
                Object value = rs.getObject(i);

                // Check for "P" and "A"
                if (value instanceof Integer) {
                    int intValue = (int) value;
                    if (intValue == 1) {
                        value = "P";
                        countOnes++;
                    } else if (intValue == 0) {
                        value = "A";
                        countZeros++;
                    }
                }
                row[i - 1] = value;
            }

            // Calculate attendance percentage
            double percentage = ((double) countOnes / (countOnes + countZeros)) * 100;

            row[columnCount] = countOnes; // Total Present
            row[columnCount + 1] = countZeros; // Total Absent
            row[columnCount + 2] = String.format("%.2f", percentage) + " %"; // Percentage

            model.addRow(row);
        }

        // Set the model to the table
        table3.setModel(model); // Replace 'table3' with your JTable variable for the individual report

        // Adjust column widths for better readability
        for (int i = 0; i < columnCount + 3; i++) {
            table3.getColumnModel().getColumn(i).setPreferredWidth(100);
        }

        // Set custom renderer for the "Percentage" column
        table3.getColumnModel().getColumn(columnCount + 2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setFont(cell.getFont().deriveFont(Font.BOLD)); // Make text bold

                // Check the percentage value and set the text color
                if (value != null) {
                    String percentageStr = value.toString().replace("%", "").trim();
                    double percentage = Double.parseDouble(percentageStr);
                    if (percentage <= 50.0) {
                        cell.setForeground(Color.RED); // Less than 50% attendance
                    } else {
                        cell.setForeground(new Color(0, 128, 0)); // Green for 50% and above
                    }
                }

                return cell;
            }
        });
        
        // colloring A and P
        for (int i = 2; i < columnCount; i++) { // Assuming attendance columns start from index 2
            table3.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                               boolean hasFocus, int row, int column) {
                    Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if ("P".equals(value)) {
                        cell.setForeground(new Color(0, 128, 0)); // Green for "P"
//                          cell.setForeground(Color.green);
                    } else if ("A".equals(value)) {
                        cell.setForeground(Color.RED); // Red for "A"
                    } else {
                        cell.setForeground(Color.BLACK); // Default for other values
                    }
                    return cell;
                }
            });
        }

        // Display success message
        JLabel refreshLabel = new JLabel("Individual report loaded!");
        refreshLabel.setHorizontalAlignment(SwingConstants.CENTER);
        refreshLabel.setFont(new Font("Arial", Font.BOLD, 14));
        refreshLabel.setForeground(Color.BLUE);

        JOptionPane optionPane = new JOptionPane(refreshLabel, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog("Refreshing");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Set a timer to automatically close the dialog after 1 second
        new Timer(700, e -> dialog.setVisible(false)).start();

        dialog.setVisible(true);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error loading individual report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
        
    }//GEN-LAST:event_searchhActionPerformed

    private void printReadyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_printReadyActionPerformed
        // TODO add your handling code here:
         try {
        // Query all students
        String sql = "SELECT * FROM stu_atten";
        pst = con.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        ResultSetMetaData rsMetaData = rs.getMetaData();
        int columnCount = rsMetaData.getColumnCount();

        // Create table model with only 3 columns
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Percentage");

        // Process each student
        while (rs.next()) {
            String studentId = rs.getString("ID");
            String studentName = rs.getString("Name");

            int countOnes = 0;  // Present
            int countZeros = 0; // Absent

            // Iterate over attendance columns (from column 3 onward)
            for (int i = 3; i <= columnCount; i++) {
                Object value = rs.getObject(i);
                if (value instanceof Integer) {
                    int intValue = (int) value;
                    if (intValue == 1) {
                        countOnes++;
                    } else if (intValue == 0) {
                        countZeros++;
                    }
                }
            }

            // Calculate percentage
            double percentage = (countOnes + countZeros > 0)
                    ? ((double) countOnes / (countOnes + countZeros)) * 100
                    : 0.0;

            model.addRow(new Object[]{studentId, studentName, String.format("%.2f", percentage) + " %"});
        }

        // Set model to table
        table3.setModel(model);

        // Adjust columns for 3-column table
        adjustIndividualTableColumns(table3);

        // Set renderer for Percentage column
        table3.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setFont(cell.getFont().deriveFont(Font.BOLD));
                if (value != null) {
                    String percentageStr = value.toString().replace("%", "").trim();
                    double perc = Double.parseDouble(percentageStr);
                    if (perc <= 50.0) {
                        cell.setForeground(Color.RED);
                    } else {
                        cell.setForeground(new Color(0, 128, 0));
                    }
                }
                return cell;
            }
        });

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error loading students data: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
    }//GEN-LAST:event_printReadyActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(sheet.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new sheet().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField ID;
    private com.toedter.calendar.JDateChooser birth;
    private javax.swing.JComboBox<String> blood;
    private javax.swing.JButton clearsheet;
    private javax.swing.JButton cleartxt;
    private javax.swing.JComboBox<String> comboatn;
    private com.toedter.calendar.JDateChooser date;
    private javax.swing.JButton delete;
    private javax.swing.JTextField email;
    private javax.swing.JComboBox<String> gender;
    private javax.swing.JTextField id;
    private javax.swing.JButton individualReport;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private com.toedter.calendar.JDateChooser jDateChooser3;
    private com.toedter.calendar.JDateChooser jDateChooser4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField name;
    private javax.swing.JTextField phone;
    private javax.swing.JButton print;
    private javax.swing.JButton printIndividual;
    private javax.swing.JButton printReady;
    private javax.swing.JButton refresh;
    private javax.swing.JTextField roll;
    private javax.swing.JTextField rroll;
    private javax.swing.JButton search;
    private javax.swing.JTextField searchField;
    private javax.swing.JButton searchh;
    private javax.swing.JButton showfullreport;
    private javax.swing.JButton speceficPeriod;
    private javax.swing.JButton submitatn;
    private javax.swing.JTable table;
    private javax.swing.JTable table2;
    private javax.swing.JTable table3;
    private javax.swing.JButton update;
    // End of variables declaration//GEN-END:variables
}
