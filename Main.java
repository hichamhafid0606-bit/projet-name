import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class Main extends JFrame {

    // ===== Couleurs =====
    private final Color BG_MAIN = new Color(245, 248, 250);
    private final Color BG_FORM = new Color(230, 242, 255);
    private final Color BG_TABLE_HEADER = new Color(0, 123, 167);

    private final Color BLUE = new Color(0, 102, 204);    // Ajouter
    private final Color GREEN = new Color(0, 153, 76);    // Modifier
    private final Color RED = new Color(204, 0, 0);       // Supprimer

    // ===== Champs =====
    private JTextField txtNom, txtAge, txtTel, txtCIN;
    private JComboBox<String> comboMaladie;
    private JComboBox<Integer> comboJour, comboMois, comboAnnee;
    private JTable table;
    private DefaultTableModel model;

    public Main() {
        setTitle("🏥 Gestion Cabinet Médical");
        setSize(950, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_MAIN);

        initFormulaire();
        initTable();
        initBoutons();
    }

    // ===== Formulaire =====
    private void initFormulaire() {
        JPanel panelForm = new JPanel(new GridLayout(6, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createTitledBorder("📋 Enregistrement Patient / RDV"));
        panelForm.setBackground(BG_FORM);

        txtNom = new JTextField();
        txtAge = new JTextField();
        txtTel = new JTextField();
        txtCIN = new JTextField();

        comboMaladie = new JComboBox<>(new String[]{
                "Hypertension", "Diabète", "Asthme", "Infarctus",
                "Arythmie", "Insuffisance cardiaque", "Grippe",
                "COVID-19", "Pneumonie", "Allergie", "Migraine",
                "Anxiété", "Dépression", "Cancer"
        });

        comboJour = new JComboBox<>();
        comboMois = new JComboBox<>();
        comboAnnee = new JComboBox<>();
        for (int i = 1; i <= 31; i++) comboJour.addItem(i);
        for (int i = 1; i <= 12; i++) comboMois.addItem(i);
        for (int i = 2023; i <= 2035; i++) comboAnnee.addItem(i);

        JPanel panelDate = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelDate.setBackground(BG_FORM);
        panelDate.add(comboJour);
        panelDate.add(comboMois);
        panelDate.add(comboAnnee);

        panelForm.add(new JLabel("Nom:")); panelForm.add(txtNom);
        panelForm.add(new JLabel("Âge:")); panelForm.add(txtAge);
        panelForm.add(new JLabel("Téléphone:")); panelForm.add(txtTel);
        panelForm.add(new JLabel("CIN:")); panelForm.add(txtCIN);
        panelForm.add(new JLabel("Maladie:")); panelForm.add(comboMaladie);
        panelForm.add(new JLabel("Date RDV:")); panelForm.add(panelDate);

        add(panelForm, BorderLayout.NORTH);
    }

    // ===== Tableau =====
    private void initTable() {
        model = new DefaultTableModel(
                new String[]{"Nom", "Âge", "Téléphone", "CIN", "Maladie", "Date RDV"}, 0
        );

        table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setBackground(BG_TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // RDV passés en rouge
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                c.setForeground(isRdvPasse(row) ? RED : Color.BLACK);
                c.setBackground(isSelected ? new Color(200, 230, 255) : Color.WHITE);
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> remplirFormulaire());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📅 Liste des Patients / RDV"));
        add(scrollPane, BorderLayout.CENTER);
    }

    // ===== Boutons =====
    private void initBoutons() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_MAIN);

        JButton btnAjouter = createButton("➕ Ajouter", BLUE);
        JButton btnModifier = createButton("✏ Modifier", GREEN);
        JButton btnSupprimer = createButton("🗑 Supprimer", RED);

        btnAjouter.addActionListener(e -> ajouterPatient());
        btnModifier.addActionListener(e -> modifierPatient());
        btnSupprimer.addActionListener(e -> supprimerPatient());

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);

        add(panel, BorderLayout.SOUTH);
    }

    private JButton createButton(String texte, Color couleur) {
        JButton btn = new JButton(texte);
        btn.setBackground(couleur);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }

    // ===== Fonctions Métier =====
    private void ajouterPatient() {
        if (!champsValides()) return;
        model.addRow(new Object[]{
                txtNom.getText().trim(),
                txtAge.getText().trim(),
                txtTel.getText().trim(),
                txtCIN.getText().trim(),
                comboMaladie.getSelectedItem(),
                getDateRDV()
        });
        viderFormulaire();
    }

    private void modifierPatient() {
        int row = table.getSelectedRow();
        if (row == -1) { messageErreur("Sélectionner un patient"); return; }
        if (!champsValides()) return;

        model.setValueAt(txtNom.getText().trim(), row, 0);
        model.setValueAt(txtAge.getText().trim(), row, 1);
        model.setValueAt(txtTel.getText().trim(), row, 2);
        model.setValueAt(txtCIN.getText().trim(), row, 3);
        model.setValueAt(comboMaladie.getSelectedItem(), row, 4);
        model.setValueAt(getDateRDV(), row, 5);
    }

    private void supprimerPatient() {
        int row = table.getSelectedRow();
        if (row == -1) { messageErreur("Sélectionner un patient"); return; }
        model.removeRow(row);
        viderFormulaire();
    }

    // ===== Validation =====
    private boolean champsValides() {
        if (txtNom.getText().trim().isEmpty() ||
                txtAge.getText().trim().isEmpty() ||
                txtTel.getText().trim().isEmpty() ||
                txtCIN.getText().trim().isEmpty()) {
            messageErreur("Tous les champs doivent être remplis !");
            return false;
        }
        if (!txtAge.getText().matches("\\d+")) { messageErreur("L'âge doit être numérique"); return false; }
        if (!txtTel.getText().matches("\\d+")) { messageErreur("Le téléphone doit être numérique"); return false; }
        return true;
    }

    private String getDateRDV() {
        return String.format("%02d/%02d/%d",
                comboJour.getSelectedItem(),
                comboMois.getSelectedItem(),
                comboAnnee.getSelectedItem());
    }

    private boolean isRdvPasse(int row) {
        try {
            String[] d = model.getValueAt(row, 5).toString().split("/");
            LocalDate rdv = LocalDate.of(Integer.parseInt(d[2]), Integer.parseInt(d[1]), Integer.parseInt(d[0]));
            return rdv.isBefore(LocalDate.now());
        } catch (Exception e) { return false; }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        txtNom.setText(model.getValueAt(row, 0).toString());
        txtAge.setText(model.getValueAt(row, 1).toString());
        txtTel.setText(model.getValueAt(row, 2).toString());
        txtCIN.setText(model.getValueAt(row, 3).toString());
        comboMaladie.setSelectedItem(model.getValueAt(row, 4));

        String[] d = model.getValueAt(row, 5).toString().split("/");
        comboJour.setSelectedItem(Integer.parseInt(d[0]));
        comboMois.setSelectedItem(Integer.parseInt(d[1]));
        comboAnnee.setSelectedItem(Integer.parseInt(d[2]));
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtAge.setText("");
        txtTel.setText("");
        txtCIN.setText("");
    }

    private void messageErreur(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
I