import java.awt.*;
import javax.swing.*;

public class PredefinedUI extends JFrame {

    public PredefinedUI(){

        setTitle("Welcome to Easy Travels");
        setSize(350,300);
        setLayout(new GridLayout(6,2,10,10));
        setLocationRelativeTo(null);

        JComboBox<String> transport = new JComboBox<>(Backend.transportModes);
        JTextField people = new JTextField("2");
        JTextField nights = new JTextField("2");

        JButton p1 = new JButton("Delhi → Mussoorie");
        JButton p2 = new JButton("Delhi → Rishikesh");

        add(new JLabel("Transport")); add(transport);
        add(new JLabel("People")); add(people);
        add(new JLabel("Nights")); add(nights);

        add(p1); add(p2);

        p1.addActionListener(e -> createPackage(
            "Mussoorie", transport, people, nights
        ));

        p2.addActionListener(e -> createPackage(
            "Rishikesh", transport, people, nights
        ));

        setVisible(true);
    }

    void createPackage(String type, JComboBox<String> transport,JTextField people, JTextField nights){

        try{
            Backend.TravelPackage p = new Backend.TravelPackage();

            p.people = Integer.parseInt(people.getText());
            p.nights = Integer.parseInt(nights.getText());
            p.hotel = "4-Star";

            if(type.equals("Mussoorie")){
                p.trip.add(new Backend.TripSegment("Delhi","Dehradun",250,transport.getSelectedItem().toString()));
                p.trip.add(new Backend.TripSegment("Dehradun","Mussoorie",35,"Car"));
            }else{
                p.trip.add(new Backend.TripSegment("Delhi","Rishikesh",240,transport.getSelectedItem().toString()));
            }

            Backend.addPackage(p); // DB Update Call

            JOptionPane.showMessageDialog(this,
                "Package Added\nBill: ₹"+Backend.bill(p));

        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Invalid Input");
        }
    }
}