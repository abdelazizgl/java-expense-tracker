package gestiondepenses.ui;
import gestiondepenses.app.MainFrame;
import javax.swing.*;
import java.awt.*;
public class ContactPanel extends JPanel {
    public ContactPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton home = new JButton("Home");
        JButton about = new JButton("About");
        JButton equipe = new JButton("Equipe");
        JButton login = new JButton("Login");
        top.add(home); top.add(about); top.add(equipe); top.add(login);
        home.addActionListener(e -> frame.showPage(MainFrame.INTRO));
        about.addActionListener(e -> frame.showPage(MainFrame.ABOUT));
        equipe.addActionListener(e -> frame.showPage(MainFrame.EQUIPE));
        login.addActionListener(e -> frame.showPage(MainFrame.LOGIN));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.WEST;
        JTextField tfName = new JTextField(20);
        JTextField tfEmail = new JTextField(20);
        JTextArea taMsg = new JTextArea(6, 20);
        JButton btnSend = new JButton("Send");
        c.gridx=0; c.gridy=0; form.add(new JLabel("Name:"), c);
        c.gridx=1; form.add(tfName, c);
        c.gridx=0; c.gridy=1; form.add(new JLabel("Email:"), c);
        c.gridx=1; form.add(tfEmail, c);
        c.gridx=0; c.gridy=2; form.add(new JLabel("Message:"), c);
        c.gridx=1; form.add(new JScrollPane(taMsg), c);
        c.gridx=1; c.gridy=3; form.add(btnSend, c);
        btnSend.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Message sent (demo).")
        );
        add(top, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
    }
}