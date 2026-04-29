public class Main {
    public static void main(String[] args) {
        // Initializes DB and Tables on launch
        DatabaseHelper.initDatabase();
        new LoginUI();
    }
}