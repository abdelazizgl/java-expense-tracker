package gestiondepenses.ui;
import gestiondepenses.app.MainFrame;
import javax.swing.*;
import java.awt.*;
public class AboutPanel extends JPanel {
    public AboutPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton home = new JButton("Home");
        JButton contact = new JButton("Contact");
        JButton equipe = new JButton("Equipe");
        JButton login = new JButton("Login");
        top.add(home); top.add(contact); top.add(equipe); top.add(login);
        home.addActionListener(e -> frame.showPage(MainFrame.INTRO));
        contact.addActionListener(e -> frame.showPage(MainFrame.CONTACT));
        equipe.addActionListener(e -> frame.showPage(MainFrame.EQUIPE));
        login.addActionListener(e -> frame.showPage(MainFrame.LOGIN));
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setText("""
About Us
Application desktop Java (Swing) pour gérer les dépenses personnelles.
- Suivi des revenus et dépenses
- Catégories
- Statistiques
""");
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}