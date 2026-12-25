package gestiondepenses.ui;
import gestiondepenses.app.MainFrame;
import gestiondepenses.service.UserService;
import gestiondepenses.util.AppSession;
import javax.swing.*;
import java.awt.*;
public class LoginPanel extends JPanel {
    private final UserService userService = new UserService();
    public LoginPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton home = new JButton("Home");
        JButton about = new JButton("About");
        JButton contact = new JButton("Contact");
        JButton equipe = new JButton("Equipe");
        top.add(home); top.add(about); top.add(contact); top.add(equipe);
        home.addActionListener(e -> frame.showPage(MainFrame.INTRO));
        about.addActionListener(e -> frame.showPage(MainFrame.ABOUT));
        contact.addActionListener(e -> frame.showPage(MainFrame.CONTACT));
        equipe.addActionListener(e -> frame.showPage(MainFrame.EQUIPE));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.WEST;
        JTextField tfUser = new JTextField(20);
        JPasswordField pfPass = new JPasswordField(20);
        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");
        c.gridx=0; c.gridy=0; form.add(new JLabel("Username:"), c);
        c.gridx=1; form.add(tfUser, c);
        c.gridx=0; c.gridy=1; form.add(new JLabel("Password:"), c);
        c.gridx=1; form.add(pfPass, c);
        c.gridx=1; c.gridy=2;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.add(btnLogin);
        buttons.add(btnRegister);
        form.add(buttons, c);
        btnRegister.addActionListener(e -> {
            String u = tfUser.getText().trim();
            String p = new String(pfPass.getPassword()).trim();
            boolean ok = userService.register(u, p);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Account created! Now you can login.");
            } else {
                JOptionPane.showMessageDialog(this, "Register failed: username exists or invalid input.");
            }
        });
        btnLogin.addActionListener(e -> {
            String u = tfUser.getText().trim();
            String p = new String(pfPass.getPassword()).trim();
            Integer id = userService.login(u, p);
            if (id != null) {
                AppSession.login(id, u);
                frame.showPage(MainFrame.DASHBOARD);
            } else {
                JOptionPane.showMessageDialog(this, "Login incorrect.");
            }
        });
        add(top, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
    }
}