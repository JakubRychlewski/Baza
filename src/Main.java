import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Main extends JFrame {
    private static final String URL = "jdbc:mysql://localhost:3306/sklep";
    private static final String USER = "root";
    private static final String PASS = "";

    private JTable table;
    private DefaultTableModel model;
    private JTextField tytulField = new JTextField(10);
    private JTextField autorField = new JTextField(10);
    private JTextField rokField = new JTextField(5);

    public Main() {
        setTitle("Księgozbiór");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Tabela
        model = new DefaultTableModel(new String[]{"ID", "Tytuł", "Autor", "Rok"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel dolny
        JPanel panel = new JPanel();
        panel.add(new JLabel("Tytuł:")); panel.add(tytulField);
        panel.add(new JLabel("Autor:")); panel.add(autorField);
        panel.add(new JLabel("Rok:")); panel.add(rokField);

        JButton dodajBtn = new JButton("Dodaj");
        JButton usunBtn = new JButton("Usuń");
        JButton aktualizujBtn = new JButton("Aktualizuj");

        panel.add(dodajBtn);
        panel.add(usunBtn);
        panel.add(aktualizujBtn);

        add(panel, BorderLayout.SOUTH);

        // Akcje przycisków
        dodajBtn.addActionListener(e -> dodaj());
        usunBtn.addActionListener(e -> usun());
        aktualizujBtn.addActionListener(e -> aktualizuj());

        odswiez();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private Connection polacz() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void odswiez() {
        model.setRowCount(0);
        try (Connection conn = polacz();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM ksiazki")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void dodaj() {
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        int rok = Integer.parseInt(rokField.getText());
        String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";
        try (Connection conn = polacz(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tytul);
            ps.setString(2, autor);
            ps.setInt(3, rok);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        odswiez();
    }

    private void usun() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = polacz();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM ksiazki WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        odswiez();
    }

    private void aktualizuj() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        int rok = Integer.parseInt(rokField.getText());
        try (Connection conn = polacz();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE ksiazki SET tytul=?, autor=?, rok_wydania=? WHERE id=?")) {
            ps.setString(1, tytul);
            ps.setString(2, autor);
            ps.setInt(3, rok);
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        odswiez();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
