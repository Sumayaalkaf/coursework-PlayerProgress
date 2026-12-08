import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class PlayerProgressApp {
    JScrollPane scrollPane;
    JTable table;
    
    String connectionUrl =
        "jdbc:sqlserver://localhost:1433;"
        + "DatabaseName=ebookshop;encrypt=true;"
        + "trustServerCertificate=true;user=sa;password=infdb@dm1n";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar;
        JMenu menu;
        JMenuItem menuItem;

        // Create the menu bar.
        menuBar = new JMenuBar();

        // Build the first menu.
        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        // a JMenuItem
        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Build the second menu.
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        // a group of JMenuItems
        menuItem = new JMenuItem("Add player record", KeyEvent.VK_A);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);
        
        menuItem = new JMenuItem("Delete selected record", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);
        
        menuItem = new JMenuItem("Show all records", KeyEvent.VK_S);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        // Create the content-pane-to-be.
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        // Create a table.
        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(500, 100));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        // Add the table to the content pane.
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    /**
     * Refresh the table.
     */
    private TableModel selectData() {
        try {
            // Step 1: Construct a database 'Connection' object called 'conn'
            Connection conn = DriverManager.getConnection(connectionUrl);

            // Step 2: Construct a 'Statement' object called 'stmt' inside the Connection created
            Statement stmt = conn.createStatement();

            // Step 3: Write a SQL query string. Execute the SQL query via the 'Statement'.
            String strSelect = "select * from PlayerProgress order by player_id";
            ResultSet rset = stmt.executeQuery(strSelect);

            // Init collection for column names
            Vector<String> columnNames = new Vector<>();
            columnNames.add("Player ID");
            columnNames.add("Player");
            columnNames.add("Game");
            columnNames.add("Level");
            columnNames.add("Highest Score");

            // Init collection for rows data
            Vector<Vector<String>> data = new Vector<>();

            // Step 4: Process the 'ResultSet'
            while (rset.next()) {
                int playerId = rset.getInt("player_id");
                String playerName = rset.getString("player_name");
                String gameName = rset.getString("game_name");
                int level = rset.getInt("player_level");
                int highestScore = rset.getInt("highest_score");

                // Init collection for the current row
                Vector<String> currentRow = new Vector<>();
                currentRow.add(playerId + "");
                currentRow.add(playerName);
                currentRow.add(gameName);
                currentRow.add(level + "");
                currentRow.add(highestScore + "");

                data.add(currentRow);
            }
            return new DefaultTableModel(data, columnNames);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return null;
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        JFrame frame = new JFrame("Create new");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel contentPane = new JPanel(new FlowLayout());
        contentPane.add(new JLabel("Player ID"));
        JTextField tfId = new JTextField(2);
        contentPane.add(tfId);
        
        contentPane.add(new JLabel("Player"));
        JTextField tfPlayer = new JTextField(20);
        contentPane.add(tfPlayer);
        
        contentPane.add(new JLabel("Game"));
        JTextField tfGame = new JTextField(20);
        contentPane.add(tfGame);
        
        contentPane.add(new JLabel("Level"));
        JTextField tfLevel = new JTextField(4);
        contentPane.add(tfLevel);
        
        contentPane.add(new JLabel("Highest Score"));
        JTextField tfScore = new JTextField(10);
        contentPane.add(tfScore);
        
        Button bInsert = new Button("Insert");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    if (insertData(Integer.parseInt(tfId.getText()),
                            tfPlayer.getText(), tfGame.getText(), 
                            Integer.parseInt(tfLevel.getText()), 
                            Integer.parseInt(tfScore.getText()))) {
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(scrollPane, ex.toString());
                }
            }
        });
        contentPane.add(bInsert);
        frame.add(contentPane);
        frame.pack();
        frame.setVisible(true);
    }

    private void deleteRow() {
        try {
            Connection conn = DriverManager.getConnection(connectionUrl);
            String sqlDelete = "delete from PlayerProgress where player_id=?";
            
            int row = table.getSelectedRow();
            int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());
            
            PreparedStatement pstmt = conn.prepareStatement(sqlDelete);
            pstmt.setInt(1, id);
            pstmt.execute();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    private boolean insertData(int id, String player, String game, int level, int score) {
        try {
            Connection conn = DriverManager.getConnection(connectionUrl);
            String sqlInsert = "insert into PlayerProgress (player_id, player_name, game_name, player_level, highest_score)"
                    + " values (?, ?, ?, ?, ?)";
            
            PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
            pstmt.setInt(1, id);
            pstmt.setString(2, player);
            pstmt.setString(3, game);
            pstmt.setInt(4, level);
            pstmt.setInt(5, score);
            
            pstmt.execute();
            pstmt.close();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Player Progress Tracker - Sumaya Alkaf-24180283");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PlayerProgressApp demo = new PlayerProgressApp();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}