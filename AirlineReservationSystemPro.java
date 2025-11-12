import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.awt.image.BufferedImage;


/**
 * AirlineReservationSystemPro.java
 * Single-file, feature-rich Airline Reservation System (Swing + Serialization)
 *
 * Features:
 * - Splash screen
 * - Login / Signup (Passenger) + Forgot Password (via passport)
 * - Admin panel (password: admin123) with add flight, view/export reservations, stats
 * - Passenger dashboard: view, search, sort, book, cancel
 * - Ticket generator (Ticket_RES#.txt) on successful booking
 * - Payment simulation dialog before booking
 * - Data persistence using flights.dat, passengers.dat, reservations.dat
 *
 * Save as AirlineReservationSystemPro.java, compile and run.
 */
public class AirlineReservationSystemPro {

    /* ==========================
       ===  Data Models (Serializable)
       ========================== */
    static class Flight implements Serializable {
    private static final long serialVersionUID = 1L;

    // --- Flight details ---
    String flightNo;
    String source;
    String destination;
    String date;
    int seats;
    double price;

    // --- New fields ---
    String airline;
    String departTime;
    String arriveTime;

    // --- Updated Constructor ---
    public Flight(String flightNo, String source, String destination, String date,
                  int seats, double price, String airline, String departTime, String arriveTime) {
        this.flightNo = flightNo;
        this.source = source;
        this.destination = destination;
        this.date = date;
        this.seats = seats;
        this.price = price;
        this.airline = airline;
        this.departTime = departTime;
        this.arriveTime = arriveTime;
    }

    // --- Getters ---
    public String getFlightNo() { return flightNo; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDate() { return date; }
    public int getSeats() { return seats; }
    public double getPrice() { return price; }
    public String getAirline() { return airline; }
    public String getDepartTime() { return departTime; }
    public String getArriveTime() { return arriveTime; }

    // --- Seat management ---
    public void bookSeat() { if (seats > 0) seats--; }
    public void cancelSeat() { seats++; }

    // --- Display formatting ---
    @Override
    public String toString() {
        return String.format(
            "%-8s %-10s → %-10s %-12s Seats:%3d ₹%-8.2f %-10s %s-%s",
            flightNo, source, destination, date, seats, price,
            airline, departTime, arriveTime
        );
    }
}


    static class Passenger implements Serializable {
        private static final long serialVersionUID = 1L;
        String name, email, password, passport;

        public Passenger(String name, String email, String password, String passport) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.passport = passport;
        }

        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getPassport() { return passport; }

        @Override
        public String toString() {
            return name + " | " + email + " | " + passport;
        }
    }

    static class Reservation implements Serializable {
        private static final long serialVersionUID = 1L;
        Passenger passenger;
        Flight flight;
        String id;
        Date timestamp;

        public Reservation(Passenger passenger, Flight flight, String id) {
            this.passenger = passenger;
            this.flight = flight;
            this.id = id;
            this.timestamp = new Date();
        }

        public String getId() { return id; }
        public Passenger getPassenger() { return passenger; }
        public Flight getFlight() { return flight; }

        @Override
        public String toString() {
            return id + " | " + passenger.name + " | " + flight.flightNo + " | " + flight.source + "->" + flight.destination + " | " + flight.date;
        }
    }

    /* ==========================
       ===  Core System: persistence + operations
       ========================== */
    static class AirlineSystem {
        List<Flight> flights = new ArrayList<>();
        List<Passenger> passengers = new ArrayList<>();
        List<Reservation> reservations = new ArrayList<>();

        final String FLIGHTS_FILE = "flights.dat";
        final String PASSENGERS_FILE = "passengers.dat";
        final String RES_FILE = "reservations.dat";

        public AirlineSystem() {
    loadAll();
    // run generator only when everything is empty (first run)
    if (flights.isEmpty() && passengers.isEmpty() && reservations.isEmpty()) {
        seedSampleData();
    }
}


        private void seedSampleData() {
    Random rand = new Random();

    // --- 1. Generate 1000 Flights ---
    String[] cities = {
        "Delhi","Mumbai","Bangalore","Chennai","Kolkata","Goa","Hyderabad","Jaipur","Pune","Ahmedabad",
        "Lucknow","Chandigarh","Indore","Bhopal","Surat","Nagpur","Ranchi","Patna","Kochi","Visakhapatnam",
        "Vadodara","Noida","Trivandrum","Shimla","Dehradun","Amritsar","Vijayawada","Agra","Varanasi","Guwahati"
    };

    for (int i = 1; i <= 1000; i++) {
        // source / destination (not same)
        String src = cities[rand.nextInt(cities.length)];
        String dest = cities[rand.nextInt(cities.length)];
        while (dest.equals(src)) dest = cities[rand.nextInt(cities.length)];

        // random date in 2025
        int day = rand.nextInt(28) + 1;
        int month = rand.nextInt(12) + 1;
        String date = String.format("%02d-%02d-2025", day, month);

        int seats = rand.nextInt(60) + 20;                 // 20 - 79 seats
        double price = 3000 + rand.nextInt(6001);         // 3000 - 9000

        // flight number unique-ish: AI + (10000 + i)
        String[] airlines = {"Air India", "IndiGo", "Vistara", "SpiceJet", "Akasa Air", "GoFirst"};
String airline = airlines[rand.nextInt(airlines.length)];

// Random departure & arrival times
int hour = rand.nextInt(24);
int minute = rand.nextInt(60);
String depart = String.format("%02d:%02d", hour, minute);
int duration = 1 + rand.nextInt(5);
int arrHour = (hour + duration) % 24;
String arrive = String.format("%02d:%02d", arrHour, rand.nextInt(60));

// Airline code prefix
String[] codes = {"AI", "6E", "UK", "SG", "QP", "G8"};
String flightNo = codes[rand.nextInt(codes.length)] + (1000 + i);

// Add new flight
flights.add(new Flight(flightNo, src, dest, date, seats, price, airline, depart, arrive));

    }

    // --- 2. Generate 20 Passengers ---
    String[] fnames = {"Kushagra","Aarav","Riya","Priya","Rohan","Simran","Vikram","Ananya","Amit","Sneha",
                       "Rahul","Neha","Kabir","Meera","Ravi","Shreya","Nikhil","Pooja","Aditya","Isha"};
    String[] lnames = {"Sharma","Mehta","Kumar","Verma","Patel","Gupta","Singh","Iyer","Nair","Das"};
    for (int i = 1; i <= 20; i++) {
        String name = fnames[rand.nextInt(fnames.length)] + " " + lnames[rand.nextInt(lnames.length)];
        String email = "user" + i + "@gmail.com";
        String pass = "pass" + i;
        String passport = "P" + (1000 + i);
        passengers.add(new Passenger(name, email, pass, passport));
    }

    // --- 3. Generate 100 Random Reservations ---
    int created = 0;
    int attempts = 0;
    while (created < 100 && attempts < 1000) {
        attempts++;
        Passenger p = passengers.get(rand.nextInt(passengers.size()));
        Flight f = flights.get(rand.nextInt(flights.size()));
        if (f.getSeats() > 0) {
            f.bookSeat();
            String resId = "RES" + (reservations.size() + 1);
            reservations.add(new Reservation(p, f, resId));
            created++;
        }
    }

    // --- 4. Save All ---
    saveAll();
    System.out.println("✅ Generated " + flights.size() + " flights, " + passengers.size() +
                       " passengers, and " + reservations.size() + " reservations.");
}


        @SuppressWarnings("unchecked")
        private <T> List<T> readList(String filename) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
                return (List<T>) ois.readObject();
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }

        private void saveList(String filename, List<?> list) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
                oos.writeObject(new ArrayList<>(list));
            } catch (Exception e) {
                System.err.println("Save error: " + e.getMessage());
            }
        }

        void loadAll() {
            flights = readList(FLIGHTS_FILE);
            passengers = readList(PASSENGERS_FILE);
            reservations = readList(RES_FILE);
        }

        void saveFlights() { saveList(FLIGHTS_FILE, flights); }
        void savePassengers() { saveList(PASSENGERS_FILE, passengers); }
        void saveReservations() { saveList(RES_FILE, reservations); }
        void saveAll() { saveFlights(); savePassengers(); saveReservations(); }

        // passenger operations
        public boolean registerPassenger(Passenger p) {
            for (Passenger ex : passengers) if (ex.email.equalsIgnoreCase(p.email)) return false;
            passengers.add(p);
            savePassengers();
            return true;
        }

        public Passenger findPassenger(String email, String pass) {
            for (Passenger p : passengers) if (p.email.equalsIgnoreCase(email) && p.password.equals(pass)) return p;
            return null;
        }

        public Passenger findPassengerByEmail(String email) {
            for (Passenger p : passengers) if (p.email.equalsIgnoreCase(email)) return p;
            return null;
        }

        public Passenger findPassengerByPassport(String passport) {
            for (Passenger p : passengers) if (p.passport.equalsIgnoreCase(passport)) return p;
            return null;
        }

        // flight operations
        public void addFlight(Flight f) { flights.add(f); saveFlights(); }
        public List<Flight> searchFlights(String src, String dest, String date) {
            return flights.stream().filter(f ->
                    (src == null || src.isEmpty() || f.source.equalsIgnoreCase(src)) &&
                    (dest == null || dest.isEmpty() || f.destination.equalsIgnoreCase(dest)) &&
                    (date == null || date.isEmpty() || f.date.equalsIgnoreCase(date))
            ).collect(Collectors.toList());
        }

        // booking
        public synchronized String bookTicket(Passenger p, String flightNo) {
            for (Flight f : flights) {
                if (f.flightNo.equalsIgnoreCase(flightNo) && f.seats > 0) {
                    f.bookSeat();
                    String id = "RES" + (reservations.size() + 1);
                    Reservation r = new Reservation(p, f, id);
                    reservations.add(r);
                    saveAll();
                    generateTicketFile(r);
                    return "Booking Successful! Reservation ID: " + id;
                }
            }
            return "Booking failed: Flight full or not found.";
        }

        public synchronized String cancelTicket(String resId) {
            Iterator<Reservation> it = reservations.iterator();
            while (it.hasNext()) {
                Reservation r = it.next();
                if (r.id.equalsIgnoreCase(resId)) {
                    r.flight.cancelSeat();
                    it.remove();
                    saveAll();
                    return "Cancelled: " + resId;
                }
            }
            return "Reservation not found.";
        }

        // export reports
        public boolean exportReport(String path) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
                pw.println("=== Flights ===");
                for (Flight f : flights) pw.println(f.toString());
                pw.println("\n=== Passengers ===");
                for (Passenger p : passengers) pw.println(p.toString());
                pw.println("\n=== Reservations ===");
                for (Reservation r : reservations) pw.println(r.toString());
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        // ticket generation (simple text)
        private void generateTicketFile(Reservation r) {
            try {
                String fname = "Ticket_" + r.getId() + ".txt";
                try (PrintWriter pw = new PrintWriter(new FileWriter(fname))) {
                    pw.println("====== AIRLINE TICKET ======");
                    pw.println("Reservation ID: " + r.getId());
                    pw.println("Name: " + r.getPassenger().name);
                    pw.println("Email: " + r.getPassenger().email);
                    pw.println("Passport: " + r.getPassenger().passport);
                    pw.println();
                    pw.println("Flight No: " + r.getFlight().flightNo);
                    pw.println("From: " + r.getFlight().source + "    To: " + r.getFlight().destination);
                    pw.println("Date: " + r.getFlight().date);
                    pw.println("Price: ₹" + new DecimalFormat("#.00").format(r.getFlight().price));
                    pw.println();
                    pw.println("Issued: " + new Date());
                    pw.println("============================");
                }
            } catch (Exception e) {
                System.err.println("Ticket gen error: " + e.getMessage());
            }
        }

        // stats
        public int totalFlights() { return flights.size(); }
        public int totalPassengers() { return passengers.size(); }
        public int totalReservations() { return reservations.size(); }
    }

    /* ==========================
       ===  GUI: Splash -> Login -> Dashboards
       ========================== */

    static AirlineSystem system = new AirlineSystem();

    public static void main(String[] args) {

    // 🔹 Step 1: Apply Nimbus Look & Feel before opening any window
    try {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
    } catch (Exception e) {
        e.printStackTrace(); // ignore if Nimbus not available
    }

    // 🔹 Step 2: Show splash screen and then login
    showSplashThen(() -> SwingUtilities.invokeLater(() -> new LoginFrame(system).setVisible(true)));
}


    static void showSplashThen(Runnable next) {
    JWindow splash = new JWindow();
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(new EmptyBorder(20, 20, 20, 20));
    panel.setBackground(new Color(240, 246, 255));

    // 🔹 Try to load an image (splash.png)
    JLabel logo = new JLabel();
    try {
        ImageIcon icon = new ImageIcon("splash.png");
        Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        logo.setIcon(new ImageIcon(img));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(logo, BorderLayout.NORTH);
    } catch (Exception e) {
        System.out.println("⚠ No splash image found (splash.png)");
    }

    // 🔹 Title
    JLabel title = new JLabel(" Airline Reservation System - Pro", SwingConstants.CENTER);
    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
    title.setForeground(new Color(0, 80, 160));
    panel.add(title, BorderLayout.CENTER);

    // 🔹 Subtitle / credit
    JLabel by = new JLabel("Team : SkyConnect", SwingConstants.CENTER);
    by.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    panel.add(by, BorderLayout.SOUTH);

    splash.getContentPane().add(panel);
    splash.setSize(500, 250);
    splash.setLocationRelativeTo(null);
    splash.setVisible(true);

    // 🔹 Auto close after 1.6 seconds
    javax.swing.Timer timer = new javax.swing.Timer(1600, e -> {
        splash.setVisible(false);
        splash.dispose();
        next.run();
    });
    timer.setRepeats(false);
    timer.start();
}


    /* ==========================
       ===  LoginFrame
       ========================== */
    static class LoginFrame extends JFrame {
        AirlineSystem sys;

        public LoginFrame(AirlineSystem sys) {
            this.sys = sys;
            setTitle("Airline Reservation System - Login");
            setSize(820, 520);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setResizable(false);
            setLayout(null);
            getContentPane().setBackground(new Color(240, 246, 255));

            // logo area (optional image)
            JLabel logo = new JLabel();
            logo.setBounds(30, 30, 180, 180);
            try {
                ImageIcon icon = new ImageIcon("logo.png"); // optional: provide logo.png
                Image img = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
                logo.setIcon(new ImageIcon(img));
            } catch (Exception ignored) {}
            add(logo);

            JLabel title = new JLabel("Welcome to AirLine Pro", SwingConstants.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(0, 70, 140));
            title.setBounds(230, 30, 520, 40);
            add(title);

            JLabel subtitle = new JLabel("Modern GUI, Booking, Ticketing & Admin tools", SwingConstants.LEFT);
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            subtitle.setForeground(new Color(50,50,80));
            subtitle.setBounds(230, 72, 520, 30);
            add(subtitle);

            // Email & password fields
            JLabel emailL = new JLabel("Email:");
            emailL.setBounds(230, 140, 80, 25);
            add(emailL);
            JTextField emailF = new JTextField();
            emailF.setBounds(320, 140, 320, 28);
            add(emailF);

            JLabel passL = new JLabel("Password:");
            passL.setBounds(230, 185, 80, 25);
            add(passL);
            JPasswordField passF = new JPasswordField();
            passF.setBounds(320, 185, 320, 28);
            add(passF);

            JButton loginBtn = new JButton("Login");
            loginBtn.setBounds(320, 230, 150, 36);
            loginBtn.setBackground(new Color(0,120,215));
            loginBtn.setForeground(Color.WHITE);
            add(loginBtn);

            JButton signupBtn = new JButton("Sign Up");
            signupBtn.setBounds(490, 230, 150, 36);
            signupBtn.setBackground(new Color(0,120,215));
            signupBtn.setForeground(Color.WHITE);
            add(signupBtn);

            JButton adminBtn = new JButton("Admin Login");
            adminBtn.setBounds(320, 282, 320, 36);
            adminBtn.setBackground(new Color(0,90,170));
            adminBtn.setForeground(Color.WHITE);
            add(adminBtn);

            JButton forgotBtn = new JButton("Forgot Password");
            forgotBtn.setBounds(320, 336, 320, 28);
            forgotBtn.setBackground(new Color(200,200,255));
            add(forgotBtn);

            // action listeners
            loginBtn.addActionListener(e -> {
                String email = emailF.getText().trim();
                String pass = new String(passF.getPassword());
                Passenger p = sys.findPassenger(email, pass);
                if (p != null) {
                    toast(this, "Login successful. Welcome " + p.name + "!");
                    new PassengerDashboard(sys, p).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials. Try again or sign up.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            });

            signupBtn.addActionListener(e -> openRegistration());

            adminBtn.addActionListener(e -> {
                String pass = JOptionPane.showInputDialog(this, "Enter Admin Password:");
                if ("admin123".equals(pass)) {
                    new AdminDashboard(sys).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid admin password.", "Access Denied", JOptionPane.ERROR_MESSAGE);
                }
            });

            forgotBtn.addActionListener(e -> {
                String email = JOptionPane.showInputDialog(this, "Enter your registered Email:");
                if (email == null || email.isEmpty()) return;
                Passenger p = sys.findPassengerByEmail(email);
                if (p == null) {
                    JOptionPane.showMessageDialog(this, "Email not registered.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String passport = JOptionPane.showInputDialog(this, "Enter your Passport number for verification:");
                if (passport != null && passport.equalsIgnoreCase(p.getPassport())) {
                    String newPass = JOptionPane.showInputDialog(this, "Enter your new password:");
                    if (newPass != null && !newPass.isEmpty()) {
                        p.password = newPass;
                        sys.savePassengers();
                        JOptionPane.showMessageDialog(this, "Password updated. You can login now.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Passport mismatch — cannot reset password.", "Verification Failed", JOptionPane.ERROR_MESSAGE);
                }
            });

            // instructions
            JLabel hint = new JLabel("", SwingConstants.LEFT);
            hint.setBounds(230, 380, 520, 25);
            hint.setForeground(new Color(80,80,80));
            add(hint);
        }

        private void openRegistration() {
            JTextField nameF = new JTextField();
            JTextField emailF = new JTextField();
            JPasswordField passF = new JPasswordField();
            JTextField passportF = new JTextField();
            Object[] msgs = {
                    "Name:", nameF,
                    "Email:", emailF,
                    "Password:", passF,
                    "Passport No:", passportF
            };
            int opt = JOptionPane.showConfirmDialog(this, msgs, "Passenger Registration", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                Passenger p = new Passenger(nameF.getText().trim(), emailF.getText().trim(), new String(passF.getPassword()), passportF.getText().trim());
                if (p.name.isEmpty() || p.email.isEmpty() || p.password.isEmpty() || p.passport.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean ok = sys.registerPassenger(p);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Registration successful. Please login.");
                } else {
                    JOptionPane.showMessageDialog(this, "Email already registered.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void toast(Component parent, String message) {
            final JDialog d = new JDialog();
            d.setUndecorated(true);
            d.setLayout(new BorderLayout());
            JLabel lbl = new JLabel(message);
            lbl.setBorder(new EmptyBorder(8, 12, 8, 12));
            lbl.setBackground(new Color(0, 120, 215));
            lbl.setOpaque(true);
            lbl.setForeground(Color.WHITE);
            d.add(lbl, BorderLayout.CENTER);
            d.pack();
            d.setLocationRelativeTo(parent);
            d.setVisible(true);
            new javax.swing.Timer(1200, e -> d.dispose()).start();
        }
    }

    /* ==========================
       ===  Passenger Dashboard
       ========================== */
    static class PassengerDashboard extends JFrame {
        AirlineSystem sys;
        Passenger user;

        JTextArea displayArea;
        JComboBox<String> sortBox;
        JTextField srcF, destF;
        JComboBox<String> dayBox, monthBox, yearBox;

        JPanel listPanel;

        // add near other fields inside PassengerDashboard
private final Map<String, ImageIcon> logoCache = new HashMap<>();
private final JLabel loadingLabel = new JLabel("Loading flights \u2022\u2022\u2022");
private final int INITIAL_RENDER_LIMIT = 200; // render only first 200 flights immediately (tune as needed)

        public PassengerDashboard(AirlineSystem sys, Passenger user) {
            this.sys = sys;
            this.user = user;
            setTitle("Passenger Dashboard - " + user.name);
            setSize(980, 640);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setLayout(null);
            getContentPane().setBackground(new Color(248, 250, 255));

            JLabel header = new JLabel("Welcome, " + user.name);
            header.setFont(new Font("Segoe UI", Font.BOLD, 20));
            header.setBounds(20, 10, 600, 30);
            add(header);

            // quick stats
            JLabel stats = new JLabel(String.format("Flights: %d  |  Bookings: %d  |  Passengers: %d",
                    sys.totalFlights(), sys.totalReservations(), sys.totalPassengers()));
            stats.setBounds(20, 45, 600, 20);
            add(stats);

            // search panel
            JPanel searchP = new JPanel(null);
            searchP.setBackground(new Color(230, 240, 255));
            searchP.setBounds(20, 80, 940, 90);
            searchP.setBorder(BorderFactory.createLineBorder(new Color(200,200,220),1));
            add(searchP);

            JLabel lblSrc = new JLabel("Source:");
            lblSrc.setBounds(10, 12, 60, 25);
            searchP.add(lblSrc);
            srcF = new JTextField();
            srcF.setBounds(70, 12, 120, 25);
            searchP.add(srcF);

            JLabel lblDest = new JLabel("Destination:");
            lblDest.setBounds(200, 12, 80, 25);
            searchP.add(lblDest);
            destF = new JTextField();
            destF.setBounds(285, 12, 120, 25);
            searchP.add(destF);

            JLabel lblDate = new JLabel("Date:");
            lblDate.setBounds(420, 12, 40, 25);
            searchP.add(lblDate);
            dayBox = new JComboBox<>(createNumberArray(1,31));
            monthBox = new JComboBox<>(new String[]{"01","02","03","04","05","06","07","08","09","10","11","12"});
            yearBox = new JComboBox<>(new String[]{"2025","2026","2027"});
            dayBox.setBounds(460,12,60,25);
            monthBox.setBounds(530,12,60,25);
            yearBox.setBounds(600,12,70,25);
            searchP.add(dayBox); searchP.add(monthBox); searchP.add(yearBox);

            JButton searchBtn = new JButton("Search");
            searchBtn.setBounds(690,12,100,28);
            searchP.add(searchBtn);

            JLabel sortLbl = new JLabel("Sort by:");
            sortLbl.setBounds(10, 50, 60, 25);
            searchP.add(sortLbl);
            sortBox = new JComboBox<>(new String[]{"None","Price (Low→High)","Price (High→Low)","Seats (Low→High)","Seats (High→Low)","Date"});
            sortBox.setBounds(70,50,180,25);
            searchP.add(sortBox);

            JButton refreshBtn = new JButton("Show All");
            refreshBtn.setBounds(280,50,100,25);
            searchP.add(refreshBtn);

            JButton myBookingsBtn = new JButton("My Bookings");
            myBookingsBtn.setBounds(660,50,120,25);
            searchP.add(myBookingsBtn);

            // 🔹 Flight Card Container (instead of text area)
listPanel = new JPanel();
listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
listPanel.setBackground(Color.WHITE);

JScrollPane scroll = new JScrollPane(listPanel);
scroll.setBounds(20, 190, 940, 320);
add(scroll);


            // bottom buttons
            JButton bookBtn = new JButton("Book Selected Flight (enter Flight No)");
            bookBtn.setBounds(20, 520, 340, 36);
            bookBtn.setBackground(new Color(0,120,215)); bookBtn.setForeground(Color.WHITE);
            add(bookBtn);
            JButton cancelBtn = new JButton("Cancel Reservation (enter RES ID)");
            cancelBtn.setBounds(380,520,300,36);
            cancelBtn.setBackground(new Color(220,60,60)); cancelBtn.setForeground(Color.WHITE);
            add(cancelBtn);
            JButton logoutBtn = new JButton("Logout");
            logoutBtn.setBounds(700,520,120,36);
            logoutBtn.setBackground(new Color(100,100,100)); logoutBtn.setForeground(Color.WHITE);
            add(logoutBtn);

            // action listeners
            refreshBtn.addActionListener(e -> renderFlights(sys.flights));
            searchBtn.addActionListener(e -> doSearch());
            sortBox.addActionListener(e -> applySort());
            bookBtn.addActionListener(e -> {
                String flightNo = JOptionPane.showInputDialog(this, "Enter Flight No to book (e.g. AI101):");
                if (flightNo == null || flightNo.trim().isEmpty()) return;
                // payment simulation
                boolean paid = showPaymentDialog();
                if (!paid) {
                    JOptionPane.showMessageDialog(this, "Payment not completed. Booking cancelled.");
                    return;
                }
                String result = sys.bookTicket(user, flightNo.trim());
                JOptionPane.showMessageDialog(this, result);
                renderFlights(sys.flights);
            });
            cancelBtn.addActionListener(e -> {
                String resId = JOptionPane.showInputDialog(this, "Enter Reservation ID to cancel:");
                if (resId == null || resId.trim().isEmpty()) return;
                String r = sys.cancelTicket(resId.trim());
                JOptionPane.showMessageDialog(this, r);
                renderFlights(sys.flights);
            });
            myBookingsBtn.addActionListener(e -> displayMyBookings());

            logoutBtn.addActionListener(e -> this.dispose());

            // show all on start
            renderFlights(sys.flights);
        }

        /* Render flights using a SwingWorker to avoid freezing the UI */
private void renderFlights(List<Flight> flights) {
    // show loading indicator
    listPanel.removeAll();
    loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    loadingLabel.setBorder(new EmptyBorder(12,12,12,12));
    listPanel.add(loadingLabel);
    listPanel.revalidate();
    listPanel.repaint();

    // decide how many to build immediately (avoid building 1000+ components at once)
    final List<Flight> toBuild = flights.size() > INITIAL_RENDER_LIMIT ? flights.subList(0, INITIAL_RENDER_LIMIT) : flights;

    SwingWorker<List<JPanel>, Void> worker = new SwingWorker<>() {
        @Override
        protected List<JPanel> doInBackground() {
            List<JPanel> panels = new ArrayList<>();
            for (Flight f : toBuild) {
                panels.add(buildFlightCard(f));
            }
            return panels;
        }

        @Override
        protected void done() {
            try {
                List<JPanel> panels = get();
                listPanel.removeAll();
                for (JPanel p : panels) {
                    listPanel.add(p);
                    listPanel.add(Box.createVerticalStrut(5));
                }
                if (flights.size() > INITIAL_RENDER_LIMIT) {
                    JButton loadMore = new JButton("Load more flights (" + (flights.size() - INITIAL_RENDER_LIMIT) + ")");
                    loadMore.addActionListener(e -> renderRemainingFlights(flights, INITIAL_RENDER_LIMIT));
                    JPanel holder = new JPanel(new FlowLayout(FlowLayout.CENTER));
                    holder.setOpaque(false);
                    holder.add(loadMore);
                    listPanel.add(holder);
                }
                listPanel.revalidate();
                listPanel.repaint();
            } catch (Exception ex) {
                listPanel.removeAll();
                listPanel.add(new JLabel("Failed to load flights: " + ex.getMessage()));
                listPanel.revalidate();
                listPanel.repaint();
            }
        }
    };
    worker.execute();
}

private void renderRemainingFlights(List<Flight> flights, int startIndex) {
    listPanel.removeAll();
    loadingLabel.setText("Loading more flights...");
    listPanel.add(loadingLabel);
    listPanel.revalidate();
    listPanel.repaint();

    SwingWorker<Void, JPanel> worker = new SwingWorker<>() {
        @Override
        protected Void doInBackground() {
            for (int i = startIndex; i < flights.size(); i++) {
                publish(buildFlightCard(flights.get(i)));
            }
            return null;
        }

        @Override
        protected void process(List<JPanel> chunks) {
            for (JPanel p : chunks) {
                listPanel.add(p);
                listPanel.add(Box.createVerticalStrut(5));
            }
            listPanel.revalidate();
            listPanel.repaint();
        }
    };
    worker.execute();
}

/* Build a single flight card */
private JPanel buildFlightCard(Flight f) {
    JPanel card = new JPanel(new BorderLayout(10, 0));
    card.setBorder(BorderFactory.createLineBorder(new Color(200,200,220),1));
    card.setBackground(new Color(245, 248, 255));

    ImageIcon logoIcon = loadLogo(f.airline);
    JLabel logoLabel = new JLabel(logoIcon);
    card.add(logoLabel, BorderLayout.WEST);

    String html = "<html><b>" + f.flightNo + " - " + f.airline + "</b><br>" +
            f.source + " → " + f.destination + " (" + f.date + ")<br>" +
            "Time: " + f.departTime + " - " + f.arriveTime +
            " | Seats: " + f.seats + " | ₹" + String.format("%.2f", f.price) + "</html>";
    JLabel info = new JLabel(html);
    card.add(info, BorderLayout.CENTER);

    JButton book = new JButton("Book");
    book.addActionListener(e -> {
    if (f.seats <= 0) {
        JOptionPane.showMessageDialog(this, "No seats available.");
        return;
    }

    // First confirm intent
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Book " + f.flightNo + " (" + f.airline + ") for ₹" + f.price + "?",
        "Confirm Booking",
        JOptionPane.YES_NO_OPTION
    );
    if (confirm != JOptionPane.YES_OPTION) return;

    // Then show payment dialog
    if (!showPaymentDialog()) {
        JOptionPane.showMessageDialog(this, "Payment not completed. Booking cancelled.");
        return;
    }

    // Proceed to book after payment
    SwingWorker<String, Void> bk = new SwingWorker<>() {
        @Override
        protected String doInBackground() {
            return sys.bookTicket(user, f.flightNo);
        }
        @Override
        protected void done() {
            try {
                JOptionPane.showMessageDialog(PassengerDashboard.this, get());
                renderFlights(sys.flights);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(PassengerDashboard.this, "Booking error: " + ex.getMessage());
            }
        }
    };
    bk.execute();
});

    card.add(book, BorderLayout.EAST);
    return card;
}

/* Load and cache logos */
private ImageIcon loadLogo(String airline) {
    if (airline == null) airline = "unknown";
    String key = airline.toLowerCase().replaceAll("\\s+", "");
    synchronized (logoCache) {
        if (logoCache.containsKey(key)) return logoCache.get(key);
    }
    String path = "logos/" + key + ".png";
    ImageIcon icon;
    try {
        icon = new ImageIcon(new ImageIcon(path).getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH));
    } catch (Exception ex) {
        BufferedImage img = new BufferedImage(60, 60, BufferedImage.TYPE_INT_ARGB);
        icon = new ImageIcon(img);
    }
    synchronized (logoCache) { logoCache.put(key, icon); }
    return icon;
}


        private void doSearch() {
            String src = srcF.getText().trim();
            String dest = destF.getText().trim();
            String date = (String)dayBox.getSelectedItem() + "-" + (String)monthBox.getSelectedItem() + "-" + (String)yearBox.getSelectedItem();
            List<Flight> found = sys.searchFlights(src, dest, date);
            if (found.isEmpty()) {
                // allow partial date or any
                found = sys.searchFlights(src, dest, "");
            }
            renderFlights(found);
        }

        private void applySort() {
            String key = (String) sortBox.getSelectedItem();
            List<Flight> temp = new ArrayList<>(sys.flights);
            switch (key) {
                case "Price (Low→High)": temp.sort(Comparator.comparingDouble(Flight::getPrice)); break;
                case "Price (High→Low)": temp.sort(Comparator.comparingDouble(Flight::getPrice).reversed()); break;
                case "Seats (Low→High)": temp.sort(Comparator.comparingInt(Flight::getSeats)); break;
                case "Seats (High→Low)": temp.sort(Comparator.comparingInt(Flight::getSeats).reversed()); break;
                case "Date": temp.sort(Comparator.comparing(Flight::getDate)); break;
                default: break;
            }
            renderFlights(temp);
        }

        private void displayMyBookings() {
            listPanel.removeAll();
listPanel.add(new JLabel("<html><b>My Bookings:</b></html>"));
listPanel.add(Box.createVerticalStrut(5));
for (Reservation r : sys.reservations) {
    if (r.getPassenger().email.equalsIgnoreCase(user.email)) {
        JLabel label = new JLabel(r.toString());
        label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        listPanel.add(label);
    }
}
listPanel.revalidate();
listPanel.repaint();

        }

        private boolean showPaymentDialog() {
            JTextField card = new JTextField();
            JTextField exp = new JTextField();
            JTextField cvv = new JTextField();
            Object[] msg = {"Card Number:", card, "Expiry (MM/YY):", exp, "CVV:", cvv};
            int opt = JOptionPane.showConfirmDialog(this, msg, "Payment - Demo (no real transaction)", JOptionPane.OK_CANCEL_OPTION);
            if (opt == JOptionPane.OK_OPTION) {
                if (card.getText().trim().length() < 12) {
                    JOptionPane.showMessageDialog(this, "Enter a valid card number (demo).");
                    return false;
                }
                // simulate processing
                JDialog d = new JDialog(this, "Processing Payment...", true);
                d.setUndecorated(true);
                JLabel lbl = new JLabel("Processing payment, please wait...", SwingConstants.CENTER);
                lbl.setBorder(new EmptyBorder(20,60,20,60));
                d.getContentPane().add(lbl);
                d.pack();
                d.setLocationRelativeTo(this);
                new javax.swing.Timer(900, e -> d.dispose()).start();
                d.setVisible(true);
                JOptionPane.showMessageDialog(this, "Payment Successful ✅ (demo)");
                return true;
            }
            return false;
        }

        private String[] createNumberArray(int from, int to) {
            int len = to - from + 1;
            String[] arr = new String[len];
            for (int i = 0; i < len; i++) {
                int v = from + i;
                arr[i] = (v < 10 ? "0" : "") + v;
            }
            return arr;
        }
    }

    /* ==========================
       ===  Admin Dashboard
       ========================== */
    static class AdminDashboard extends JFrame {
        AirlineSystem sys;

        JTextArea displayArea;

        JLabel statsLabel;

        public AdminDashboard(AirlineSystem sys) {
            this.sys = sys;
            setTitle("Admin Panel");
            setSize(980, 640);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setLayout(null);
            getContentPane().setBackground(new Color(250,250,255));

            JLabel title = new JLabel("Admin Dashboard", SwingConstants.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 20));
            title.setBounds(20, 12, 400, 30);
            add(title);

            statsLabel = new JLabel();
            statsLabel.setBounds(20, 42, 600, 20);
            add(statsLabel);
            updateStats();

            // buttons
            JButton viewFlightsBtn = new JButton("View Flights");
            viewFlightsBtn.setBounds(20, 80, 150, 36);
            add(viewFlightsBtn);

            JButton addFlightBtn = new JButton("Add Flight");
            addFlightBtn.setBounds(190, 80, 150, 36);
            add(addFlightBtn);

            JButton viewResBtn = new JButton("View Reservations");
            viewResBtn.setBounds(360, 80, 180, 36);
            add(viewResBtn);

            JButton exportBtn = new JButton("Export Report (report.txt)");
            exportBtn.setBounds(560, 80, 220, 36);
            add(exportBtn);

            displayArea = new JTextArea();
            displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            displayArea.setEditable(false);
            JScrollPane sp = new JScrollPane(displayArea);
            sp.setBounds(20, 140, 920, 440);
            add(sp);

            viewFlightsBtn.addActionListener(e -> {
                displayArea.setText("");
                displayArea.append(String.format("%-8s  %-12s %-12s  %-12s  %-6s  %-8s\n", "FlightNo", "Source", "Destination", "Date", "Seats", "Price"));
                displayArea.append("--------------------------------------------------------------------------------\n");
                for (Flight f : sys.flights) displayArea.append(f.toString() + "\n");
            });

            viewResBtn.addActionListener(e -> {
                displayArea.setText("");
                displayArea.append("Reservations:\n----------------\n");
                for (Reservation r : sys.reservations) displayArea.append(r.toString() + "\n");
            });

            addFlightBtn.addActionListener(e -> {
                JTextField fno = new JTextField();
                JTextField src = new JTextField();
                JTextField dest = new JTextField();
                JComboBox<String> day = new JComboBox<>(createNumberArray(1,31));
                JComboBox<String> mon = new JComboBox<>(new String[]{"01","02","03","04","05","06","07","08","09","10","11","12"});
                JComboBox<String> year = new JComboBox<>(new String[]{"2025","2026","2027"});
                JTextField seats = new JTextField();
                JTextField price = new JTextField();

                Object[] msg = {
                        "Flight No: ", fno,
                        "Source: ", src,
                        "Destination: ", dest,
                        "Day:", day, "Month:", mon, "Year:", year,
                        "Seats:", seats,
                        "Price:", price
                };
                int opt = JOptionPane.showConfirmDialog(this, msg, "Add Flight", JOptionPane.OK_CANCEL_OPTION);
                if (opt == JOptionPane.OK_OPTION) {
                    String date = day.getSelectedItem() + "-" + mon.getSelectedItem() + "-" + year.getSelectedItem();
                    try {
                        int s = Integer.parseInt(seats.getText().trim());
                        double p = Double.parseDouble(price.getText().trim());
                        // Auto-fill airline and times
String[] airlines = {"Air India", "IndiGo", "Vistara", "SpiceJet", "Akasa Air", "GoFirst"};
Random rand = new Random();
String airline = airlines[rand.nextInt(airlines.length)];

int hour = rand.nextInt(24);
int minute = rand.nextInt(60);
String depart = String.format("%02d:%02d", hour, minute);
int duration = 1 + rand.nextInt(5);
int arrHour = (hour + duration) % 24;
String arrive = String.format("%02d:%02d", arrHour, rand.nextInt(60));

Flight f = new Flight(
    fno.getText().trim(),
    src.getText().trim(),
    dest.getText().trim(),
    date,
    s,
    p,
    airline,
    depart,
    arrive
);

                        sys.addFlight(f);
                        updateStats();
                        JOptionPane.showMessageDialog(this, "Flight added.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Invalid seats/price.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            exportBtn.addActionListener(e -> {
                boolean ok = sys.exportReport("report.txt");
                JOptionPane.showMessageDialog(this, ok ? "Report exported to report.txt" : "Export failed.");
            });

            // initial view flights
            viewFlightsBtn.doClick();
        }

        private void updateStats() {
            statsLabel.setText(String.format("Flights: %d  |  Reservations: %d  |  Passengers: %d",
                    sys.totalFlights(), sys.totalReservations(), sys.totalPassengers()));
        }

        private String[] createNumberArray(int from, int to) {
            int len = to - from + 1;
            String[] arr = new String[len];
            for (int i = 0; i < len; i++) {
                int v = from + i;
                arr[i] = (v < 10 ? "0" : "") + v;
            }
            return arr;
        }
    }
}