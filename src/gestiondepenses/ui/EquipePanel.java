package gestiondepenses.ui;
import gestiondepenses.app.MainFrame;
import javax.swing.*;
import java.awt.*;
public class EquipePanel extends JPanel {
    public EquipePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton home = new JButton("Home");
        JButton about = new JButton("About");
        JButton contact = new JButton("Contact");
        JButton login = new JButton("Login");
        top.add(home); top.add(about); top.add(contact); top.add(login);
        home.addActionListener(e -> frame.showPage(MainFrame.INTRO));
        about.addActionListener(e -> frame.showPage(MainFrame.ABOUT));
        contact.addActionListener(e -> frame.showPage(MainFrame.CONTACT));
        login.addActionListener(e -> frame.showPage(MainFrame.LOGIN));
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setText("""
Equipe
Projet réalisé à deux.
""");
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
    }
}