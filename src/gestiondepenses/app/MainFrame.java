package gestiondepenses.app;

import gestiondepenses.ui.*;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public static final String INTRO = "intro";
    public static final String ABOUT = "about";
    public static final String CONTACT = "contact";
    public static final String EQUIPE = "equipe";
    public static final String LOGIN = "login";
    public static final String DASHBOARD = "dashboard";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    // ✅ flag to avoid recreating dashboard
    private boolean dashboardAdded = false;

    public MainFrame() {
        setTitle("FinanceTrack - Gestion Financière");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        getContentPane().setBackground(new Color(248, 250, 252));
        mainPanel.setBackground(new Color(248, 250, 252));

        // Pages BEFORE login (with your original navbar inside them)
        mainPanel.add(new IntroPanel(this), INTRO);
        mainPanel.add(new AboutPanel(this), ABOUT);
        mainPanel.add(new ContactPanel(this), CONTACT);
        mainPanel.add(new EquipePanel(this), EQUIPE);
        mainPanel.add(new LoginPanel(this), LOGIN);

        add(mainPanel);
        showPage(INTRO);
    }

    public void showPage(String page) {

        // ✅ ADD DASHBOARD ONLY ONCE
        if (page.equals(DASHBOARD) && !dashboardAdded) {
            mainPanel.add(new DashboardPanel(this), DASHBOARD);
            dashboardAdded = true;
        }

        cardLayout.show(mainPanel, page);
    }
}
