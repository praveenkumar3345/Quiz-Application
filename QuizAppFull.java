import java.sql.*;
import java.util.*;

public class QuizAppFull {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        Connection conn = DBConnection.getConnection(); // Your working DBConnection
        System.out.println("=== Welcome to Online Quiz ===");

        // Ask if existing user
        System.out.print("Are you an existing user? (y/n): ");
        String existing = sc.nextLine();

        String username = "";
        String password = "";

        if(existing.equalsIgnoreCase("y")) {
            // Existing user login
            System.out.print("Enter username: ");
            username = sc.nextLine();
            System.out.print("Enter password: ");
            password = sc.nextLine();

            if(username.equals("admin") && password.equals("3345")) {
                showAllResults(conn);
                conn.close();
                return;
            }

            if(!checkUser(conn, username, password)) {
                System.out.println("Invalid credentials. Exiting.");
                conn.close();
                return;
            }

        } else {
            // New user registration
            System.out.print("Enter a username: ");
            username = sc.nextLine();
            System.out.print("Enter a password: ");
            password = sc.nextLine();

            registerUser(conn, username, password);
            System.out.println("Registered successfully! Please login again.");
            conn.close();
            return; // exit so user can restart and login
        }

        // Subject selection menu
        System.out.println("\nChoose Subject:");
        System.out.println("1) Java");
        System.out.println("2) Python");
        System.out.println("3) C");

        int subjChoice = getValidChoice(1,3,"Enter your subject choice (1-3): ");
        String subject = switch(subjChoice) {
            case 1 -> "Java";
            case 2 -> "Python";
            case 3 -> "C";
            default -> "Java"; // fallback
        };

        // Level selection menu
        System.out.println("\nChoose Level:");
        System.out.println("1) Beginner");
        System.out.println("2) Medium");
        System.out.println("3) Advanced");

        int levelChoice = getValidChoice(1,3,"Enter your level choice (1-3): ");
        String level = switch(levelChoice) {
            case 1 -> "Beginner";
            case 2 -> "Medium";
            case 3 -> "Advanced";
            default -> "Beginner"; // fallback
        };

        System.out.println("\nYou selected: " + subject + " - " + level);

        // Load questions
        List<Question> questions = loadQuestions(conn, subject, level);

        int score = 0;
        for(Question q : questions) {
            System.out.println("\n" + q.question_text);
            System.out.println("1) " + q.option1);
            System.out.println("2) " + q.option2);
            System.out.println("3) " + q.option3);
            System.out.println("4) " + q.option4);

            int ans = getValidChoice(1,4,"Enter your answer (1-4): ");
            if(ans == q.correct_option) score++;
        }

        System.out.println("\nQuiz Completed! Your score: " + score + " / " + questions.size());
        saveResult(conn, username, subject, level, score);

        conn.close();
    }

    // Method to get valid integer input within a range
    static int getValidChoice(int min, int max, String prompt) {
        int choice = -1;
        while(true) {
            try {
                System.out.print(prompt);
                choice = Integer.parseInt(sc.nextLine());
                if(choice >= min && choice <= max) break;
                else System.out.println("Invalid choice, try again.");
            } catch(NumberFormatException e) {
                System.out.println("Invalid input, enter a number.");
            }
        }
        return choice;
    }

    // Check if user exists in DB
    static boolean checkUser(Connection conn, String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    // Register new user
    static void registerUser(Connection conn, String username, String password) throws SQLException {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);
        ps.executeUpdate();
    }

    // Load 5 random questions for selected subject and level
    static List<Question> loadQuestions(Connection conn, String subject, String level) throws SQLException {
        String sql = "SELECT * FROM questions WHERE subject=? AND level=? ORDER BY RAND() LIMIT 5";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, subject);
        ps.setString(2, level);
        ResultSet rs = ps.executeQuery();

        List<Question> list = new ArrayList<>();
        while(rs.next()) {
            list.add(new Question(
                rs.getString("question_text"),
                rs.getString("option1"),
                rs.getString("option2"),
                rs.getString("option3"),
                rs.getString("option4"),
                rs.getInt("correct_option")
            ));
        }
        return list;
    }

    // Save quiz result
    static void saveResult(Connection conn, String username, String subject, String level, int score) throws SQLException {
        String sql = "INSERT INTO results(username, subject, level, score) VALUES(?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, subject);
        ps.setString(3, level);
        ps.setInt(4, score);
        ps.executeUpdate();
    }

    // Admin: show all users results
    static void showAllResults(Connection conn) throws SQLException {
        String sql = "SELECT username, subject, level, score, timestamp FROM results ORDER BY timestamp";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        System.out.println("\n=== All Users Results ===");
        while(rs.next()) {
            System.out.println("User: " + rs.getString("username") +
                               ", Subject: " + rs.getString("subject") +
                               ", Level: " + rs.getString("level") +
                               ", Score: " + rs.getInt("score") +
                               ", Timestamp: " + rs.getTimestamp("timestamp"));
        }
    }

    // Question class
    static class Question {
        String question_text, option1, option2, option3, option4;
        int correct_option;
        Question(String q, String o1, String o2, String o3, String o4, int correct) {
            question_text = q; option1=o1; option2=o2; option3=o3; option4=o4; correct_option=correct;
        }
    }
}
