package gestiondepenses.ui;
import gestiondepenses.app.MainFrame;
import javax.swing.*;
import java.awt.*;
public class IntroPanel extends JPanel {
    public IntroPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        // Top menu buttons
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton about = new JButton("About");
        JButton contact = new JButton("Contact");
        JButton equipe = new JButton("Equipe");
        JButton login = new JButton("Login");
        top.add(about); top.add(contact); top.add(equipe); top.add(login);
        about.addActionListener(e -> frame.showPage(MainFrame.ABOUT));
        contact.addActionListener(e -> frame.showPage(MainFrame.CONTACT));
        equipe.addActionListener(e -> frame.showPage(MainFrame.EQUIPE));
        login.addActionListener(e -> frame.showPage(MainFrame.LOGIN));
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setText("""
Bienvenue dans l'application Gestion des Dépenses Personnelles.
Fonctionnalités :
- Enregistrer revenus et dépenses
- Catégoriser les opérations
- Statistiques (totaux)
- Export PDF (extension)
- graph
Clique sur Login pour accéder au Dashboard.
""");
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}