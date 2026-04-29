import java.awt.*;
import javax.swing.*;

public class CustomUI extends JFrame {
    JComboBox<String> src, dest, mode, hotel;
    JTextField people, nights;
    JLabel distance;
    Backend.TravelPackage pkg = new Backend.TravelPackage();
    String currentSource = null;

    public CustomUI(){
        setTitle("Welcome to Easy Travels");
        setSize(450, 500);
        setLocationRelativeTo(null);
        UITheme.styleFrame(this);
        setLayout(new GridLayout(11, 2, 10, 10));

        src = new JComboBox<>(Backend.locations);
        src.setEditable(true); // Allows user to type custom source
        
        dest = new JComboBox<>(Backend.locations);
        dest.setEditable(true); // Allows user to type custom destination
        
        mode = new JComboBox<>(Backend.transportModes);
        hotel = new JComboBox<>(Backend.hotels);
        people = new JTextField("1");
        nights = new JTextField("1");
        distance = new JLabel("Distance: --");

        JButton addSeg = new JButton("Add Another Segment");
        JButton bill = new JButton("Generate Bill");

        add(new JLabel("Source:")); add(src);
        add(new JLabel("Destination:")); add(dest);
        add(new JLabel("Transport:")); add(mode);
        add(new JLabel("Distance:")); add(distance);
        add(new JLabel("People:")); add(people);
        add(new JLabel("Nights:")); add(nights);
        add(new JLabel("Hotel:")); add(hotel);
        add(addSeg); add(bill);

        src.addActionListener(e -> updateDistance());
        dest.addActionListener(e -> updateDistance());
        addSeg.addActionListener(e -> addCurrentSegment());

        bill.addActionListener(e -> {
            try {
                String s = (currentSource == null) ? src.getSelectedItem().toString() : currentSource;
                String d = dest.getSelectedItem().toString();
                double dist = Backend.getDistance(s, d);

                if (!s.equals(d) && dist != -1) {
                    pkg.trip.add(new Backend.TripSegment(s, d, dist, mode.getSelectedItem().toString()));
                }

                if(pkg.trip.isEmpty()){
                    JOptionPane.showMessageDialog(this, "Select a valid travel route first.");
                    return;
                }

                pkg.people = Integer.parseInt(people.getText());
                pkg.nights = Integer.parseInt(nights.getText());
                pkg.hotel = hotel.getSelectedItem().toString();

                Backend.addPackage(pkg); // DB Update Call
                showBill(pkg);
                dispose(); 
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for people/nights.");
            }
        });

        setVisible(true);
    }

    void addCurrentSegment() {
        String s = (currentSource == null) ? src.getSelectedItem().toString() : currentSource;
        String d = dest.getSelectedItem().toString();
        double dist = Backend.getDistance(s, d);

        if(s.equals(d) || dist == -1) return;

        pkg.trip.add(new Backend.TripSegment(s, d, dist, mode.getSelectedItem().toString()));
        currentSource = d;
        src.setSelectedItem(d);
        updateDistance();
    }

    void updateDistance(){
        String s = (currentSource == null) ? src.getSelectedItem().toString() : currentSource;
        String d = dest.getSelectedItem().toString();
        double dist = Backend.getDistance(s, d);
        distance.setText(dist == -1 ? "N/A" : dist + " km");
    }

    void showBill(Backend.TravelPackage p){
        StringBuilder sb = new StringBuilder("--- TRIP RECEIPT ---\n");
        double transportCost = 0;

        for(Backend.TripSegment t : p.trip){
            double cost = t.distance * Backend.rate(t.mode);
            transportCost += cost;
            sb.append(t.src).append(" -> ").append(t.dest)
              .append(": ₹").append(cost).append("\n");
        }

        double hotelCost = p.nights * Backend.hotelRate(p.hotel);
        double total = (transportCost + hotelCost) * p.people;

        sb.append("\nHotel: ₹").append(hotelCost);
        sb.append("\nTotal for ").append(p.people)
          .append(" people: ₹").append(total);

        JOptionPane.showMessageDialog(this, sb.toString());
    }
}