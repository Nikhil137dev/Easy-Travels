import java.awt.*;
import javax.swing.*;

public class DashboardUI extends JFrame {

    public DashboardUI(){

        setTitle("Welcome to Easy Travels");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new GridLayout(6,1,5,5));
        sidebar.setBackground(UITheme.sidebar);
        sidebar.setPreferredSize(new Dimension(180,0));

        HoverButton pre = new HoverButton("Predefined");
        HoverButton custom = new HoverButton("Custom");
        HoverButton user = new HoverButton("User Details");
        HoverButton pkg = new HoverButton("Packages");
        HoverButton logout = new HoverButton("Logout");
        HoverButton exit = new HoverButton("Exit");

        sidebar.add(pre);
        sidebar.add(custom);
        sidebar.add(user);
        sidebar.add(pkg);
        sidebar.add(logout);
        sidebar.add(exit);

        add(sidebar, BorderLayout.WEST);
        JPanel content = new JPanel() {

            Image bgImage = null;

            {

                String path = "D:\\Project Pbl\\JAVA\\test\\Image.jpg";
                ImageIcon icon = new ImageIcon(path);

                if (icon.getIconWidth() != -1) {
                    bgImage = icon.getImage();
                } 
                else {
                    try {
                        icon = new ImageIcon(getClass().getResource("plane.jpg"));
                        bgImage = icon.getImage();
                    } catch (Exception e) {
                        bgImage = null;
                    }
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

                    g.setColor(new Color(0, 0, 0, 100));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        content.setLayout(new BorderLayout());

        JLabel welcome = new JLabel("Welcome " + Backend.currentUser.name, JLabel.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 20));
        welcome.setForeground(Color.WHITE);
        welcome.setBorder(BorderFactory.createEmptyBorder(15,10,15,10));

        content.add(welcome, BorderLayout.NORTH);

        add(content, BorderLayout.CENTER);

        pre.addActionListener(e -> new PredefinedUI());
        custom.addActionListener(e -> new CustomUI());

        user.addActionListener(e -> {
            Backend.User u = Backend.currentUser;

            String msg =
                "Name: " + u.name +
                "\nEmail: " + u.email +
                "\nPhone: " + u.phone +
                "\nGender: " + u.gender +
                "\nTotal Packages: " + Backend.userPackages.size();

            JOptionPane.showMessageDialog(this, msg);
        });

        pkg.addActionListener(e -> {

            if(Backend.userPackages.isEmpty()){
                JOptionPane.showMessageDialog(this,"No Packages Selected");
                return;
            }

            StringBuilder sb = new StringBuilder();
            int count = 1;

            for(Backend.TravelPackage p : Backend.userPackages){

                sb.append("Package ").append(count++).append("\n");
                sb.append("People: ").append(p.people)
                  .append(" Nights: ").append(p.nights)
                  .append(" Hotel: ").append(p.hotel).append("\n");

                for(Backend.TripSegment t : p.trip){
                    sb.append(t.src).append(" → ").append(t.dest)
                      .append(" (").append(t.mode).append(")\n");
                }

                sb.append("Bill: ₹").append(Backend.bill(p));
                sb.append("\n-----------------\n");
            }

            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);

            JOptionPane.showMessageDialog(this,new JScrollPane(area));
        });

        logout.addActionListener(e -> {
            Backend.logout();
            new LoginUI();
            dispose();
        });

        exit.addActionListener(e -> System.exit(0));

        revalidate();
        repaint();

        setVisible(true);
    }
}