package com.example.carentalapp;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static java.sql.DriverManager.getConnection;

public class Databse {
    private Connection conn;
    private String url = "jdbc:mysql://localhost:3306/prog3";
    private String user = "root";  // 🔁 Your DB username
    private String password = "";
    // Empty constructor
    public Databse() {
        try {
            // Adjust your DB credentials and name here
            // if you have one, put it here
            conn = getConnection(url, user, password);
            System.out.println("✅ Database connected successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("❌ Failed to connect to database.");
        }
    }

    // Fetch all clients from the database
    public ArrayList<Client> fetchClients() {
        ArrayList<Client> clients = new ArrayList<>();

        String query = "SELECT * FROM client";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Client client = new Client();
                client.setEmail(rs.getString("email"));
                client.setFname(rs.getString("fname"));
                client.setLname(rs.getString("lname"));
                client.setPassword(rs.getString("password"));
                clients.add(client);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public ArrayList<Admin> fetchAdmins() {
        ArrayList<Admin> admins = new ArrayList<>();

        String query = "SELECT * FROM admin";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Admin client = new Admin();
                client.setEmail(rs.getString("email"));
                client.setFname(rs.getString("fname"));
                client.setLname(rs.getString("lname"));
                client.setPassword(rs.getString("password"));
                admins.add(client);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return admins;
    }

    public ArrayList<Car> fetchCars() {
        ArrayList<Car> cars = new ArrayList<>();

        String query = "SELECT * FROM car WHERE outOfService='false'";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Car car = new Car();
                car.setId(rs.getInt("id"));
                car.setBrand(rs.getString("brand"));
                car.setModel(rs.getString("model"));
                car.setPricePerDay(rs.getDouble("pricePerDay"));
                car.setAvailable(rs.getBoolean("available"));
                car.setImage(rs.getString("image"));
                car.setDescription(rs.getString("description"));// ✅ fetch image path
                car.setPlate_number(rs.getString("plate_number"));
                car.setOutOfService(rs.getString("outOfService"));


                cars.add(car);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("❌ Error fetching cars from database.");
        }

        return cars;
    }

    public ArrayList<Car> fetchCarsNotOutOfService() {
        ArrayList<Car> cars = new ArrayList<>();

        String query = "SELECT * FROM car";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Car car = new Car();
                car.setId(rs.getInt("id"));
                car.setBrand(rs.getString("brand"));
                car.setModel(rs.getString("model"));
                car.setPricePerDay(rs.getDouble("pricePerDay"));
                car.setAvailable(rs.getBoolean("available"));
                car.setImage(rs.getString("image"));
                car.setDescription(rs.getString("description"));// ✅ fetch image path
                car.setPlate_number(rs.getString("plate_number"));
                car.setOutOfService(rs.getString("outOfService"));


                cars.add(car);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("❌ Error fetching cars from database.");
        }

        return cars;
    }

    public boolean insertClient(Client client) {
        String query = "INSERT INTO client (email, fname, lname, password) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, client.getEmail());
            stmt.setString(2, client.getFname());
            stmt.setString(3, client.getLname());
            stmt.setString(4, client.getPassword());

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0; // ✅ true if successful

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("⚠️ Client with this email already exists: " + e.getMessage());
            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error inserting client: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCarAvailabilityToFalse(int carId) {

        String query = "UPDATE car SET available = 'false' WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, carId);
            int rowsAffected = stmt.executeUpdate();

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertRent(int carId, String clientEmail, String startDate, String endDate, double totalAmount) {

        String query = "INSERT INTO rent (car_id, client_email, start_date, end_date, total_amount) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, carId);
            stmt.setString(2, clientEmail);
            stmt.setString(3, startDate);
            stmt.setString(4, endDate);
            stmt.setDouble(5, totalAmount);


            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public LocalDate getLatestRentalEndDate(int carId) {
        LocalDate latest = null;
        try {
            String query = "SELECT MAX(end_date) FROM rent WHERE car_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, carId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String dateStr = rs.getString(1);
                if (dateStr != null) latest = LocalDate.parse(dateStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return latest;
    }

    public ArrayList<Rentalinfo> fetchClientRentals(String clientEmail){
        ArrayList<Rentalinfo> list = new ArrayList<>();
        try {
            String query = "SELECT c.id, c.brand, c.model, c.image, c.pricePerDay, c.plate_number," +
                    " r.start_date, r.end_date, r.total_amount FROM rent r JOIN car c ON r.car_id = c.id WHERE r.client_email = ? ORDER BY r.start_date DESC";


            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, clientEmail);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Rentalinfo(
                        rs.getInt("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getString("image"),
                        LocalDate.parse(rs.getString("start_date")),
                        LocalDate.parse(rs.getString("end_date")),
                        rs.getDouble("total_amount"),
                        rs.getDouble("pricePerDay") ,
                        rs.getString("plate_number")// ✅ added
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isCarRentedDuring(int carId, LocalDate start, LocalDate end) {
        String query = "SELECT COUNT(*) FROM rent WHERE car_id = ? " +
                "AND (start_date <= ? AND end_date >= ?)";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, carId);
            ps.setString(2, end.toString());
            ps.setString(3, start.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // true if overlap exists
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<String> getCarRentalPeriods(int carId) {
        ArrayList<String> periods = new ArrayList<>();
        String query = "SELECT start_date, end_date FROM rent " +
                "WHERE car_id = ? AND end_date >= CURDATE() " +
                "ORDER BY start_date";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, carId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String startDate = rs.getString("start_date");
                String endDate = rs.getString("end_date");
                periods.add(startDate + " → " + endDate);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return periods;
    }


    public boolean isCarRentedNow(int carId) {
        String query = "SELECT COUNT(*) FROM rent WHERE car_id = ? AND ? BETWEEN start_date AND end_date";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, carId);
            ps.setString(2, java.time.LocalDate.now().toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String formatted = now.format(formatter);
    public boolean sendMessage(String clientEmail, String message) {
        String query = "INSERT INTO messages (email, message, date, red) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, clientEmail);
            stmt.setString(2, message);
            stmt.setString(3, formatted);
            stmt.setString(4,"false");
            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insertInbox(String clientEmail, String message) {
        String query = "INSERT INTO inbox (email, message, date, read) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, clientEmail);
            stmt.setString(2, message);
            stmt.setString(3, formatted);
            stmt.setString(4,"false");
            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    public boolean insertCar(String brand, String model, double pricePerDay, String imagePath, String description, String plateNumber) {
        String query = "INSERT INTO car (brand, model, pricePerDay, available, image, description, plate_number, outOfService)" +
                " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, brand);
            stmt.setString(2, model);
            stmt.setDouble(3, pricePerDay);
            stmt.setString(4, "TRUE"); // Always "TRUE"
            stmt.setString(5, imagePath);
            stmt.setString(6, description);
            stmt.setString(7, plateNumber);
            stmt.setString(8, "false");

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean emailExistsInTable(String tableName, String email) {
        String query = "SELECT email FROM " + tableName + " WHERE email = ?";
        try (Connection conn = getConnection(url,user,password);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // true if email found
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Car getCarByImage(String imagePath) {
        String sql = "SELECT id, brand, model, pricePerDay, available, image, description, plate_number, outOfService" +
                " FROM car WHERE image = ?";
        try (Connection conn = getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, imagePath);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Car c = new Car(
                            rs.getInt("id"),
                            rs.getString("brand"),
                            rs.getString("model"),
                            rs.getDouble("pricePerDay"),
                            rs.getBoolean("available"),
                            rs.getString("image"),
                            rs.getString("description"),
                            rs.getString("plate_number"),
                            rs.getString("outOfService")

                    );
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Message> getMessagesFilteredByString(String redValue) {
        ArrayList<Message> list = new ArrayList<>();
        String sql = "SELECT * FROM messages WHERE LOWER(TRIM(red)) = LOWER(TRIM(?)) ORDER BY date DESC";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, redValue);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Message(
                            rs.getInt("id"),
                            rs.getString("email"),
                            rs.getString("message"),
                            rs.getString("date"),
                            rs.getString("red")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("❌ Error fetching messages with filter: " + redValue);
        }

        return list;
    }



    public boolean markMessageAsRead(int id) {
        String sql = "UPDATE messages SET red = 'true' WHERE id = ?";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0; // true if one or more rows updated

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("❌ Error marking message as read: " + e.getMessage());
            return false;
        }
    }

    // Search cars by different fields
    public List<Car> searchCars(String searchBy, String searchValue) {
        List<Car> results = new ArrayList<>();
        String query = "";

        switch (searchBy) {
            case "ID":
                query = "SELECT * FROM car WHERE id = ?";
                break;
            case "Brand":
                query = "SELECT * FROM car WHERE LOWER(brand) LIKE LOWER(?)";
                break;
            case "Model":
                query = "SELECT * FROM car WHERE LOWER(model) LIKE LOWER(?)";
                break;
            case "Plate Number":
                query = "SELECT * FROM car WHERE LOWER(plate_number) LIKE LOWER(?)";
                break;
        }

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            if (searchBy.equals("ID")) {
                pstmt.setInt(1, Integer.parseInt(searchValue));
            } else {
                pstmt.setString(1, "%" + searchValue + "%");
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Car car = new Car(
                        rs.getInt("id"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getDouble("pricePerDay"),
                        rs.getBoolean("available"),
                        rs.getString("image"),
                        rs.getString("description"),
                        rs.getString("plate_number"),
                        rs.getString("outOfService")
                );
                results.add(car);
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }

        return results;
    }

    // Update car details (price, image, description, plate)
    public boolean updateCar(int carId, double pricePerDay, String image, String description, String plateNumber,String oos) {
        String sql = "UPDATE car SET pricePerDay = ?, image = ?, description = ?, plate_number = ?, outOfService=?" +
                " WHERE id = ?";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, pricePerDay);
            pstmt.setString(2, image);
            pstmt.setString(3, description);
            pstmt.setString(4, plateNumber);
            pstmt.setString(5, oos);
            pstmt.setInt(6, carId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Count how many future reservations exist for this car
    public int countFutureReservations(int carId) {
        String query = "SELECT COUNT(*) FROM rent WHERE car_id = ? AND start_date > CURDATE()";
        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, carId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Delete all future rentals for a specific car
    public int deleteFutureRentals(int carId) {
        String query = "DELETE FROM rent WHERE car_id = ? AND start_date > CURDATE()";
        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, carId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void updateCarAvailability()  {
        LocalDate today = LocalDate.now();

        String updateQuery =
                "UPDATE car " +
                        "SET available = CASE " +
                        "    WHEN EXISTS (" +
                        "        SELECT 1 FROM rent " +
                        "        WHERE rent.car_id = car.id " +
                        "        AND rent.start_date <= ? " +
                        "        AND rent.end_date >= ?" +
                        "    ) THEN 'false' " +
                        "    ELSE 'true' " +
                        "END";

        try (Connection conn = getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(updateQuery)) {
            stmt.setDate(1, java.sql.Date.valueOf(today));
            stmt.setDate(2, java.sql.Date.valueOf(today));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean insertAdmin(Admin aToinsert,Admin loggedinAdmin) {
        String query = "INSERT INTO admin (email, fname, lname, password,added_by) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, aToinsert.getEmail());
            stmt.setString(2, aToinsert.getFname());
            stmt.setString(3, aToinsert.getLname());
            stmt.setString(4, aToinsert.getPassword());
            stmt.setString(5, loggedinAdmin.getEmail());


            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0; // ✅ true if successful

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("⚠️ Client with this email already exists: " + e.getMessage());
            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error inserting client: " + e.getMessage());
            return false;
        }
    }

    public Admin getAdminByEmail(String email) {
        String query = "SELECT * FROM admin WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Admin a = new Admin();
                a.setFname(rs.getString("fname"));
                a.setLname(rs.getString("lname"));
                a.setEmail(rs.getString("email"));
                a.setPassword(rs.getString("password"));
                return a;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateAdmin(Admin admin) {
        String query = "UPDATE admin SET fname=?, lname=?, password=? WHERE email=?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, admin.getFname());
            ps.setString(2, admin.getLname());
            ps.setString(3, admin.getPassword());
            ps.setString(4, admin.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<AdminSearchCar.RentalWithClient> fetchCarRentalsWithClients(int carId) {
        ArrayList<AdminSearchCar.RentalWithClient> rentals = new ArrayList<>();
        String query = "SELECT r.start_date, r.end_date, r.total_amount, " +
                "car.pricePerDay, c.email, c.fname, c.lname " +
                "FROM rent r " +
                "JOIN client c ON r.client_email = c.email " +
                "JOIN car ON r.car_id = car.id " +
                "WHERE r.car_id = ? " +
                "ORDER BY r.start_date DESC";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, carId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rentals.add(new AdminSearchCar.RentalWithClient(
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getDouble("total_amount"),
                        rs.getDouble("pricePerDay"),
                        rs.getString("email"),
                        rs.getString("fname"),
                        rs.getString("lname")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rentals;
    }



}
