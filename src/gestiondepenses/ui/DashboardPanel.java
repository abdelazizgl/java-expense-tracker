package gestiondepenses.ui;

import gestiondepenses.app.MainFrame;
import gestiondepenses.model.*;
import gestiondepenses.service.PdfExportService;
import gestiondepenses.service.StorageService;
import gestiondepenses.service.StatsService;
import gestiondepenses.util.AppSession;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardPanel extends JPanel {

    private final StorageService storage = new StorageService();
    private final StatsService stats = new StatsService();
    private final PdfExportService pdfExport = new PdfExportService();

    private final JTextField tfDate = new JTextField(12);
    private final JComboBox<OperationType> cbType = new JComboBox<>(OperationType.values());
    private final JComboBox<Category> cbCategory = new JComboBox<>(Category.values());
    private final JTextField tfAmount = new JTextField(12);
    private final JTextField tfNote = new JTextField(28);

    private final JTextField tfFrom = new JTextField(12);
    private final JTextField tfTo = new JTextField(12);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Type", "Catégorie", "Montant", "Note"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable table = new JTable(tableModel);

    private final JLabel lbUser = new JLabel("User: -");
    private final JLabel lbRevenus = new JLabel("0.0");
    private final JLabel lbDepenses = new JLabel("0.0");
    private final JLabel lbSolde = new JLabel("0.0");

    private final ChartsPanel chartsPanel = new ChartsPanel();
    private final JTabbedPane tabs = new JTabbedPane();

    // ✅ keep operations list in same order as the table (for edit/delete)
    private List<Operation> currentOps = List.of();

    // Theme
    private static final Color BG_APP = new Color(248, 250, 252);
    private static final Color DARK_BLUE = new Color(51, 65, 85);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);

    public DashboardPanel(MainFrame frame) {
        super(new BorderLayout(15, 15));
        setBackground(BG_APP);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        styleInputs();

        JPanel top = createTopPanel(frame);
        JPanel statsPanel = createStatsPanel();

        table.setRowHeight(32);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        styleTable();

        JPanel bottom = createBottomPanel();

        JPanel operationsTab = new JPanel(new BorderLayout(15, 15));
        operationsTab.setBackground(BG_APP);
        operationsTab.add(statsPanel, BorderLayout.NORTH);
        operationsTab.add(scroll, BorderLayout.CENTER);
        operationsTab.add(bottom, BorderLayout.SOUTH);

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Opérations", operationsTab);
        tabs.addTab("Graphiques", chartsPanel);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        tfDate.setText(LocalDate.now().toString());
        tfFrom.setText(LocalDate.now().withDayOfMonth(1).toString());
        tfTo.setText(LocalDate.now().toString());

        tfAmount.addActionListener(e -> onAdd());

        reload();
        SwingUtilities.invokeLater(() -> tfAmount.requestFocusInWindow());
    }

    // ---------------- INPUT STYLING ----------------
    private void styleInputs() {
        styleTextField(tfDate);
        styleTextField(tfAmount);
        styleTextField(tfNote);
        styleTextField(tfFrom);
        styleTextField(tfTo);

        styleComboBox(cbType);
        styleComboBox(cbCategory);
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(Color.WHITE);
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(TEXT_DARK);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private void styleComboBox(JComboBox<?> cb) {
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_DARK);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(BORDER));

        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                l.setForeground(isSelected ? Color.WHITE : TEXT_DARK);
                l.setBackground(isSelected ? DARK_BLUE : Color.WHITE);
                l.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return l;
            }
        });
    }

    // ---------------- TOP ----------------
    private JPanel createTopPanel(MainFrame frame) {
        JPanel top = new JPanel(new BorderLayout(15, 0));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_DARK);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        lbUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbUser.setForeground(new Color(100, 116, 139));

        JButton btnRefresh = createStyledButton("Actualiser", new Color(59, 130, 246));
        btnRefresh.addActionListener(e -> reload());

        JButton btnLogout = createStyledButton("Déconnexion", new Color(239, 68, 68));
        btnLogout.addActionListener(e -> {
            AppSession.clear();
            frame.showPage(MainFrame.INTRO);
        });

        right.add(lbUser);
        right.add(btnRefresh);
        right.add(btnLogout);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    // ---------------- STATS ----------------
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 110));

        panel.add(createStatCard("Revenus Totaux", lbRevenus, new Color(34, 197, 94)));
        panel.add(createStatCard("Dépenses Totales", lbDepenses, new Color(239, 68, 68)));
        panel.add(createStatCard("Solde Net", lbSolde, new Color(59, 130, 246)));

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(15, 20, 15, 20)
                )
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(valueLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ---------------- BOTTOM ----------------
    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        bottom.add(createAddPanelTwoRows());
        bottom.add(Box.createVerticalStrut(15));
        bottom.add(createExportPanel());

        return bottom;
    }

    private JPanel createAddPanelTwoRows() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel title = new JLabel("Nouvelle Transaction");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_DARK);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        row1.setOpaque(false);
        row1.add(createFormLabel("Date"));
        row1.add(tfDate);
        row1.add(createFormLabel("Type"));
        row1.add(cbType);
        row1.add(createFormLabel("Catégorie"));
        row1.add(cbCategory);
        row1.add(createFormLabel("Montant"));
        row1.add(tfAmount);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        row2.setOpaque(false);
        row2.add(createFormLabel("Note"));
        row2.add(tfNote);

        JButton btnAdd = createStyledButton("Ajouter", new Color(34, 197, 94));
        btnAdd.addActionListener(e -> onAdd());
        row2.add(btnAdd);

        rows.add(row1);
        rows.add(row2);

        panel.add(title, BorderLayout.NORTH);
        panel.add(rows, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createExportPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("Export PDF");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);

        panel.add(title);
        panel.add(createFormLabel("Du"));
        panel.add(tfFrom);
        panel.add(createFormLabel("Au"));
        panel.add(tfTo);

        JButton btnExport = createStyledButton("Exporter", new Color(168, 85, 247));
        btnExport.addActionListener(e -> onExportPdf());
        panel.add(btnExport);

        // ✅ NEW: Edit / Delete actions
        JButton btnEdit = createStyledButton("Modifier", new Color(245, 158, 11));
        btnEdit.addActionListener(e -> onEdit());
        panel.add(btnEdit);

        JButton btnDelete = createStyledButton("Supprimer", new Color(239, 68, 68));
        btnDelete.addActionListener(e -> onDelete());
        panel.add(btnDelete);

        return panel;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setOpaque(true);
        label.setBackground(DARK_BLUE);
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return label;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private void styleTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
        header.setOpaque(true);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setOpaque(true);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setBackground(DARK_BLUE);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 13));

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setOpaque(true);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void onAdd() {
        String dateTxt = tfDate.getText().trim();
        String amountTxt = tfAmount.getText().trim();
        String note = tfNote.getText().trim();

        try {
            if (dateTxt.isEmpty() || amountTxt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Date et montant obligatoires!");
                return;
            }

            amountTxt = amountTxt.replace(',', '.');
            LocalDate date = LocalDate.parse(dateTxt);
            double amount = Double.parseDouble(amountTxt);

            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant doit être > 0");
                return;
            }

            OperationType type = (OperationType) cbType.getSelectedItem();
            Category cat = (Category) cbCategory.getSelectedItem();

            storage.add(new Operation(date, type, cat, amount, note));

            tfAmount.setText("");
            tfNote.setText("");
            tfAmount.requestFocusInWindow();

            reload();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void onExportPdf() {
        try {
            LocalDate from = LocalDate.parse(tfFrom.getText().trim());
            LocalDate to = LocalDate.parse(tfTo.getText().trim());

            if (to.isBefore(from)) {
                JOptionPane.showMessageDialog(this, "La date 'Au' doit être >= 'Du'");
                return;
            }

            List<Operation> filtered = currentOps.stream()
                    .filter(o -> !o.getDate().isBefore(from) && !o.getDate().isAfter(to))
                    .collect(Collectors.toList());

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Enregistrer le PDF");
            chooser.setSelectedFile(new File("Rapport_Financier_" + from + "_a_" + to + ".pdf"));

            int result = chooser.showSaveDialog(this);
            if (result != JFileChooser.APPROVE_OPTION) return;

            File out = chooser.getSelectedFile();
            pdfExport.exportOperations(out, AppSession.getUsername(), from, to, filtered);

            JOptionPane.showMessageDialog(this, "PDF exporté:\n" + out.getAbsolutePath());

        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    // ✅ DELETE selected row
    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne une transaction d'abord.");
            return;
        }

        Operation selected = currentOps.get(row);

        int ok = JOptionPane.showConfirmDialog(
                this,
                "Supprimer cette transaction ?\n" +
                        selected.getDate() + " | " + selected.getType() + " | " + selected.getAmount(),
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (ok != JOptionPane.YES_OPTION) return;

        storage.deleteById(selected.getId());
        reload();
    }

    // ✅ EDIT selected row
    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne une transaction d'abord.");
            return;
        }

        Operation selected = currentOps.get(row);

        JTextField edDate = new JTextField(selected.getDate().toString(), 12);
        JComboBox<OperationType> edType = new JComboBox<>(OperationType.values());
        edType.setSelectedItem(selected.getType());
        JComboBox<Category> edCat = new JComboBox<>(Category.values());
        edCat.setSelectedItem(selected.getCategory());
        JTextField edAmount = new JTextField(String.valueOf(selected.getAmount()), 12);
        JTextField edNote = new JTextField(selected.getNote() == null ? "" : selected.getNote(), 20);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Date (yyyy-mm-dd):"));
        form.add(edDate);
        form.add(new JLabel("Type:"));
        form.add(edType);
        form.add(new JLabel("Catégorie:"));
        form.add(edCat);
        form.add(new JLabel("Montant:"));
        form.add(edAmount);
        form.add(new JLabel("Note:"));
        form.add(edNote);

        int ok = JOptionPane.showConfirmDialog(this, form, "Modifier transaction", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            LocalDate d = LocalDate.parse(edDate.getText().trim());
            double a = Double.parseDouble(edAmount.getText().trim().replace(',', '.'));
            if (a <= 0) {
                JOptionPane.showMessageDialog(this, "Montant doit être > 0");
                return;
            }

            selected.setDate(d);
            selected.setType((OperationType) edType.getSelectedItem());
            selected.setCategory((Category) edCat.getSelectedItem());
            selected.setAmount(a);
            selected.setNote(edNote.getText().trim());

            storage.update(selected);
            reload();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }

    private void reload() {
        String u = AppSession.getUsername();
        lbUser.setText("User: " + (u == null ? "-" : u));

        tableModel.setRowCount(0);

        // ✅ keep list in same order as table
        currentOps = storage.loadAll();

        for (Operation o : currentOps) {
            tableModel.addRow(new Object[]{
                    o.getDate(),
                    o.getType().toString(),
                    o.getCategory().name(),
                    String.format("%.2f", o.getAmount()),
                    o.getNote()
            });
        }

        lbRevenus.setText(String.format("%.2f DH", stats.totalRevenus(currentOps)));
        lbDepenses.setText(String.format("%.2f DH", stats.totalDepenses(currentOps)));
        lbSolde.setText(String.format("%.2f DH", stats.solde(currentOps)));

        chartsPanel.setOperations(currentOps);
    }
}
