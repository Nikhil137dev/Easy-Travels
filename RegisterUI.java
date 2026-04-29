import java.awt.*;
import javax.swing.*;

public class RegisterUI extends JFrame {

    public RegisterUI(){

        setTitle("Welcome to Easy Travels");
        setSize(350,350);
        setLayout(new GridLayout(6,2,10,10));
        setLocationRelativeTo(null);

        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JPasswordField pass = new JPasswordField();

        JComboBox<String> gender = new JComboBox<>(
            new String[]{"Male","Female","Others"}
        );

        JButton reg = new JButton("Register");

        add(new JLabel("Name")); add(name);
        add(new JLabel("Email")); add(email);
        add(new JLabel("Phone")); add(phone);
        add(new JLabel("Password")); add(pass);
        add(new JLabel("Gender")); add(gender);
        add(reg);

        reg.addActionListener(e -> {

            Backend.User u = new Backend.User(
                name.getText(),
                email.getText(),
                phone.getText(),
                new String(pass.getPassword()),
                gender.getSelectedItem().toString()
            );

            if(Backend.register(u)){
                JOptionPane.showMessageDialog(this,"Success");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,"Invalid Data");
            }
        });

        setVisible(true);
    }
}