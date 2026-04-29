import java.sql.*;
import java.util.*;

public class Backend {

    static class User {
        String name, email, phone, password, gender;
        User(String n, String e, String p, String pass, String g) {
            name=n; email=e; phone=p; password=pass; gender=g;
        }
    }

    static User currentUser = null;

    static class TripSegment {
        String src, dest, mode;
        double distance;
        TripSegment(String s, String d, double dist, String m) {
            src=s; dest=d; distance=dist; mode=m;
        }
    }

    static class TravelPackage {
        ArrayList<TripSegment> trip = new ArrayList<>();
        int people, nights;
        String hotel;
    }

    static ArrayList<TravelPackage> userPackages = new ArrayList<>();

    static String[] locations = {"Delhi","Dehradun","Mussoorie","Rishikesh"};
    static String[] transportModes = {"Bus","Train","Car","Flight"};
    static String[] hotels = {"3-Star","4-Star","5-Star"};

    static Map<String, Double> distanceMap = new HashMap<>();

    static {
        addCache("Delhi","Dehradun",250);
        addCache("Dehradun","Mussoorie",35);
        addCache("Mussoorie","Rishikesh",75);
        addCache("Delhi","Rishikesh",240);
        addCache("Rishikesh","Dehradun",45);
    }

    static void addCache(String a,String b,double d){
        distanceMap.put(a.toLowerCase()+"-"+b.toLowerCase(), d);
        distanceMap.put(b.toLowerCase()+"-"+a.toLowerCase(), d);
    }

    // Fetches distance from cache or falls back to API
    static double getDistance(String a,String b){
        String key = a.toLowerCase() + "-" + b.toLowerCase();
        double dist = distanceMap.getOrDefault(key, -1.0);
        
        if (dist == -1.0) {
            System.out.println("Fetching real-time distance from API for " + a + " to " + b + "...");
            dist = DistanceAPI.getDistance(a, b);
            if (dist > 0) {
                dist = Math.round(dist * 100.0) / 100.0; 
                addCache(a, b, dist); 
            }
        }
        return dist;
    }

    // Registers user directly into MySQL
    static boolean register(User u){
        if(u.phone.length()!=10 || u.password.length()<8) return false;
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO users VALUES (?, ?, ?, ?, ?)")) {
            pstmt.setString(1, u.email);
            pstmt.setString(2, u.name);
            pstmt.setString(3, u.phone);
            pstmt.setString(4, u.password);
            pstmt.setString(5, u.gender);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Registration DB Error: " + e.getMessage());
            return false;
        }
    }

    // Logs user in by checking MySQL
    static User login(String e,String p){
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE email=? AND password=?")) {
            pstmt.setString(1, e);
            pstmt.setString(2, p);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getString("name"), rs.getString("email"), 
                                rs.getString("phone"), rs.getString("password"), 
                                rs.getString("gender"));
            }
        } catch (SQLException ex) {
            System.out.println("Login DB Error: " + ex.getMessage());
        }
        return null;
    }

    // Adds package to session array AND MySQL
    static void addPackage(TravelPackage p) {
        userPackages.add(p);
        if (currentUser == null) return;
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO user_packages (user_email, package_details, total_bill) VALUES (?, ?, ?)")) {
            
            pstmt.setString(1, currentUser.email);
            
            StringBuilder details = new StringBuilder();
            details.append(p.people).append(" People, ").append(p.nights).append(" Nights, Hotel: ").append(p.hotel).append(". Route: ");
            for(TripSegment t : p.trip) {
                details.append(t.src).append("->").append(t.dest).append("(").append(t.mode).append(") ");
            }
            
            pstmt.setString(2, details.toString());
            pstmt.setDouble(3, bill(p));
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Package DB Error: " + e.getMessage());
        }
    }

    static double bill(TravelPackage p){
        double total=0;
        for(TripSegment t:p.trip) total += t.distance * rate(t.mode);
        total += p.nights * hotelRate(p.hotel);
        total *= p.people;
        return total;
    }

    static double rate(String m){
        if(m.equalsIgnoreCase("Bus")) return 2;
        if(m.equalsIgnoreCase("Train")) return 3;
        if(m.equalsIgnoreCase("Car")) return 4;
        return 8;
    }

    static double hotelRate(String h){
        if(h.equals("3-Star")) return 1500;
        if(h.equals("4-Star")) return 3000;
        return 5000;
    }

    static void logout(){
        currentUser=null;
        userPackages.clear();
    }

    // Console runner
    public static void main(String[] args){
        DatabaseHelper.initDatabase(); 
        Scanner sc = new Scanner(System.in);
        
        while(true){
            System.out.println("\n=== EASY TRAVELS CONSOLE ===");
            System.out.println("1. Register\n2. Login\n3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt(); sc.nextLine();
            
            switch(choice){
                case 1:
                    System.out.print("Name: "); String name=sc.nextLine();
                    System.out.print("Email: "); String email=sc.nextLine();
                    System.out.print("Phone: "); String phone=sc.nextLine();
                    System.out.print("Password: "); String pass=sc.nextLine();
                    System.out.print("Gender: "); String gender=sc.nextLine();
                    if(register(new User(name,email,phone,pass,gender))) System.out.println("Success");
                    else System.out.println("Failed");
                    break;
                case 2:
                    System.out.print("Email: "); email=sc.nextLine();
                    System.out.print("Password: "); pass=sc.nextLine();
                    currentUser = login(email,pass);
                    if(currentUser!=null) dashboard(sc);
                    else System.out.println("Login Failed");
                    break;
                case 3: return;
            }
        }
    }
    
    static void dashboard(Scanner sc){
        while(true){
            System.out.println("\n1. Predefined\n2. Custom\n3. View Session Packages\n4. Logout");
            System.out.print("Choice: ");
            int opt = sc.nextInt(); sc.nextLine();
            
            if(opt == 1) {
                TravelPackage p = new TravelPackage();
                p.people=2; p.nights=2; p.hotel="4-Star";
                p.trip.add(new TripSegment("Delhi","Dehradun",250,"Train"));
                addPackage(p); 
                System.out.println("Added.");
            } else if (opt == 2) {
                System.out.print("Source City: "); String src = sc.nextLine();
                System.out.print("Dest City: "); String dest = sc.nextLine();
                double dist = getDistance(src, dest);
                if(dist != -1) {
                    TravelPackage p = new TravelPackage();
                    p.people=1; p.nights=1; p.hotel="3-Star";
                    p.trip.add(new TripSegment(src,dest,dist,"Car"));
                    addPackage(p); 
                    System.out.println("Added. Distance: " + dist);
                } else {
                    System.out.println("Could not find city distance.");
                }
            } else if (opt == 3) {
                for(TravelPackage p : userPackages) {
                    System.out.println("Bill: " + bill(p));
                }
            } else if(opt == 4) {
                logout(); return;
            }
        }
    }
}