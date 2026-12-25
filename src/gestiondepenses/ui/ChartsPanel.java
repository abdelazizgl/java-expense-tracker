package gestiondepenses.ui;

import gestiondepenses.model.Category;
import gestiondepenses.model.Operation;
import gestiondepenses.model.OperationType;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;

import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ChartsPanel extends JPanel {

    private final JPanel barHolder = new JPanel(new BorderLayout());
    private final JPanel pieHolder = new JPanel(new BorderLayout());

    private final JComboBox<Integer> cbYear = new JComboBox<>();
    private final JComboBox<YearMonth> cbMonth = new JComboBox<>();
    private final JButton btnRefresh = new JButton("Actualiser");

    private List<Operation> operations = List.of();

    // Theme
    private static final Color BG_APP = new Color(248, 250, 252);
    private static final Color DARK_BLUE = new Color(51, 65, 85);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);

    public ChartsPanel() {
        super(new BorderLayout(10, 10));
        setBackground(BG_APP);

        styleControls();

        add(buildTop(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);

        initCombos();
        btnRefresh.addActionListener(e -> refreshCharts());

        refreshCharts();
    }

    private void styleControls() {
        cbYear.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbMonth.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        cbYear.setBackground(Color.WHITE);
        cbMonth.setBackground(Color.WHITE);
        cbYear.setForeground(TEXT_DARK);
        cbMonth.setForeground(TEXT_DARK);

        cbYear.setBorder(BorderFactory.createLineBorder(BORDER));
        cbMonth.setBorder(BorderFactory.createLineBorder(BORDER));

        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setBackground(new Color(59, 130, 246));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    private JComponent buildTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        top.add(makeTag("Année"));
        top.add(cbYear);
        top.add(makeTag("Mois"));
        top.add(cbMonth);
        top.add(btnRefresh);

        return top;
    }

    private JLabel makeTag(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setOpaque(true);
        l.setBackground(DARK_BLUE);
        l.setForeground(Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return l;
    }

    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Revenus vs Dépenses", barHolder);
        tabs.addTab("Dépenses par catégorie", pieHolder);
        return tabs;
    }

    private void initCombos() {
        int y = LocalDate.now().getYear();
        for (int year = y - 3; year <= y + 1; year++) cbYear.addItem(year);
        cbYear.setSelectedItem(y);

        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) cbMonth.addItem(now.minusMonths(i));
        cbMonth.setSelectedItem(now);
    }

    public void setOperations(List<Operation> ops) {
        this.operations = (ops == null) ? List.of() : ops;
        refreshCharts();
    }

    public void refreshCharts() {
        Integer year = (Integer) cbYear.getSelectedItem();
        YearMonth ym = (YearMonth) cbMonth.getSelectedItem();
        if (year == null) year = LocalDate.now().getYear();
        if (ym == null) ym = YearMonth.now();

        buildBarChartForYear(year);
        buildPieChartForMonth(ym);
    }

    private void buildBarChartForYear(int year) {
        double[] revenus = new double[12];
        double[] depenses = new double[12];

        for (Operation o : operations) {
            if (o.getDate() == null) continue;
            if (o.getDate().getYear() != year) continue;

            int m = o.getDate().getMonthValue();
            double val = o.getAmount();

            if (o.getType() == OperationType.REVENU) revenus[m - 1] += val;
            else if (o.getType() == OperationType.DEPENSE) depenses[m - 1] += val;
        }

        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (int m = 1; m <= 12; m++) {
            String label = shortFR(Month.of(m));
            ds.addValue(revenus[m - 1], "Revenus", label);
            ds.addValue(depenses[m - 1], "Dépenses", label);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Revenus vs Dépenses (" + year + ")",
                "Mois",
                "Montant",
                ds,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        styleBarChart(chart);

        barHolder.removeAll();
        barHolder.add(new ChartPanel(chart), BorderLayout.CENTER);
        barHolder.revalidate();
        barHolder.repaint();
    }

    private void styleBarChart(JFreeChart chart) {
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(BORDER);
        plot.setRangeGridlinePaint(BORDER);
        plot.setDomainGridlinePaint(BORDER);

        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private void buildPieChartForMonth(YearMonth ym) {
        Map<Category, Double> totals = new EnumMap<>(Category.class);

        for (Operation o : operations) {
            if (o.getDate() == null) continue;
            if (o.getType() != OperationType.DEPENSE) continue;

            YearMonth opYm = YearMonth.from(o.getDate());
            if (!opYm.equals(ym)) continue;

            Category c = o.getCategory();
            if (c == null) continue;

            totals.put(c, totals.getOrDefault(c, 0.0) + o.getAmount());
        }

        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        if (totals.isEmpty()) ds.setValue("Aucune dépense", 1.0);
        else for (var e : totals.entrySet()) ds.setValue(e.getKey().name(), e.getValue());

        JFreeChart chart = ChartFactory.createPieChart(
                "Dépenses par catégorie (" + ym + ")",
                ds,
                true,
                true,
                false
        );

        stylePieChart(chart);

        pieHolder.removeAll();
        pieHolder.add(new ChartPanel(chart), BorderLayout.CENTER);
        pieHolder.revalidate();
        pieHolder.repaint();
    }

    private void stylePieChart(JFreeChart chart) {
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
        chart.setBackgroundPaint(Color.WHITE);
        chart.getLegend().setItemFont(new Font("Segoe UI", Font.PLAIN, 12));

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(BORDER);
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        plot.setLabelBackgroundPaint(new Color(248, 250, 252));
        plot.setLabelOutlinePaint(BORDER);
        plot.setLabelShadowPaint(null);
    }

    private String shortFR(Month m) {
        return switch (m) {
            case JANUARY -> "Jan";
            case FEBRUARY -> "Fev";
            case MARCH -> "Mar";
            case APRIL -> "Avr";
            case MAY -> "Mai";
            case JUNE -> "Juin";
            case JULY -> "Juil";
            case AUGUST -> "Aou";
            case SEPTEMBER -> "Sep";
            case OCTOBER -> "Oct";
            case NOVEMBER -> "Nov";
            case DECEMBER -> "Dec";
        };
    }
}
