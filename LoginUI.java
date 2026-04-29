import java.awt.*;
import javax.swing.*;

public class LoginUI extends JFrame {

    public LoginUI(){

        setTitle("Welcome to Easy Travels");
        setSize(350,300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6,1,10,10));
        panel.setBackground(UITheme.bg);

        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();

        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        JButton exit = new JButton("Exit");

        panel.add(new JLabel("Email"));
        panel.add(email);
        panel.add(new JLabel("Password"));
        panel.add(pass);
        panel.add(login);
        panel.add(register);
        panel.add(exit);

        add(panel);

        login.addActionListener(e -> {

            if(email.getText().isEmpty() || pass.getPassword().length==0){
                JOptionPane.showMessageDialog(this,"Fill all fields");
                return;
            }

            Backend.User u = Backend.login(
                email.getText(),
                new String(pass.getPassword())
            );

            if(u != null){
                Backend.currentUser = u;
                new DashboardUI();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,"Invalid Login");
            }
        });

        register.addActionListener(e -> new RegisterUI());

        exit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }
}