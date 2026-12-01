// References and uses Lab 6's EmbeddedSQL.java script as a template

import org.mindrot.jbcrypt.BCrypt;  // Added for hashing, similar to bCrypt which I used in CS110 for hashing
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class EmbeddedSQL {

	private Connection _connection = null;

	static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

	// Reused EmbeddedSQL() constructor from Lab 6.
	public EmbeddedSQL(String dbname, String dbport, String user, String passwd) throws SQLException {
		System.out.print("Connecting to database...");
		try {
			String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
			System.out.println("Connection URL: " + url + "\n");
			this._connection = DriverManager.getConnection(url, user, passwd);
			System.out.println("Done");
		} catch (Exception e) {
			System.err.println("Error - Unable to Connect to Database: " + e.getMessage());
			System.out.println("Make sure you started postgres on this machine");
			System.exit(-1);
		}
	}

	// Reused executeUpdate() function from Lab 6.
	public void executeUpdate(String sql) throws SQLException {
		Statement stmt = this._connection.createStatement();
		stmt.executeUpdate(sql);
		stmt.close();
	}

	// Reused executeQuery() function from Lab 6.
	public int executeQuery(String query) throws SQLException {
		Statement stmt = this._connection.createStatement();
		ResultSet rs = stmt.executeQuery(query);
		ResultSetMetaData rsmd = rs.getMetaData();
		int numCol = rsmd.getColumnCount();
		int rowCount = 0;
		boolean outputHeader = true;
		while (rs.next()) {
			if (outputHeader) {
				for (int i = 1; i <= numCol; i++) {
					System.out.print(rsmd.getColumnName(i) + "\t");
				}
				System.out.println();
				outputHeader = false;
			}
			for (int i = 1; i <= numCol; i++) {
				System.out.print(rs.getString(i) + "\t");
			}
			System.out.println();
			++rowCount;
		}
		stmt.close();
		return rowCount;
	}

	// Reused cleanup() function from Lab 6.
	public void cleanup() {
		try {
			if (this._connection != null) {
				this._connection.close();
			}
		} catch (SQLException e) {
		}
	}

	// Reused main() from Lab 6. Changed the menu options for TutorHelp.
	public static void main(String[] args) {
		if (args.length != 3) {
			System.err.println("Usage: java EmbeddedSQL <dbname> <port> <user>");
			return;
		}
		Greeting();
		EmbeddedSQL esql = null;
		try {
			Class.forName("org.postgresql.Driver").newInstance();
			esql = new EmbeddedSQL(args[0], args[1], args[2], "");
			boolean keepon = true;
			while (keepon) {
				System.out.println("\nMAIN MENU");
				System.out.println("1. Register");
				System.out.println("2. Login");
				System.out.println("0. Exit");
				switch (readChoice()) {
					case 1: Register(esql); break;
					case 2: Login(esql); break;
					case 0: keepon = false; break;
					default: System.out.println("Unrecognized choice!"); break;
				}
			}
		} catch (Exception e) {
			System.err.println(e.getMessage());
		} finally {
			if (esql != null) {
				System.out.print("Disconnecting from database...");
				esql.cleanup();
				System.out.println("Done\n\nBye !");
			}
		}
	}

	// Reused Greeting() function from Lab 6. Changed the title to TutorHelp.
	public static void Greeting() {
		System.out.println("\n*******************************************************");
		System.out.println("                       TUTORHELP");
		System.out.println("*******************************************************\n");
	}

	// Reused readChoice() function from Lab 6.
	public static int readChoice() {
		int input;
		do {
			System.out.print("Please make your choice: ");
			try {
				input = Integer.parseInt(in.readLine());
				break;
			} catch (Exception e) {
				System.out.println("Your input is invalid!");
				continue;
			}
		} while (true);
		return input;
	}

	// New function using BufferedReader and readLine() from Lab 6.
	public static String readText(String message) throws Exception {
		System.out.print(message);
		return in.readLine();
	}

	// New Register() function for TutorHelp, based on PetHelp.
	public static void Register(EmbeddedSQL esql) {
		try {
			System.out.println("1. Register as Student");
			System.out.println("2. Register as Tutor");
			int choice = readChoice();
			String role;
			if (choice == 1) {
				role = "Student";
			} else if (choice == 2) {
				role = "Tutor";
			} else {
				System.out.println("Invalid choice.");
				return;
			}
			String name = readText("Name: ");
			String email = readText("Email: ");
			String password = readText("Password: ");
			String college = readText("College: ");
			String details;
			if (role.equals("Student")) {
				details = readText("Major: ");
			} else {
				details = readText("Expertise: ");
			}
			if (name.length() == 0 || email.length() == 0 ||
				password.length() == 0 || college.length() == 0) {
				System.out.println("Required information is missing.");
				return;
			}
			// Added jBCrypt for password hashing; not from Lab 6.
			String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
			// Jacob: SQL to register the student or tutor goes here.
			// Save the hashed password and check for duplicate accounts.
			// Use PreparedStatement for user input.
			boolean created = false; // Replace this with the INSERT result.
			if (created) {
				System.out.println("Account created. You can now log in.");
			} else {
				System.out.println("Could not create account.");
			}
		} catch (Exception e) {
			System.out.println("Registration error: " + e.getMessage());
		}
	}

	// New Login() function for TutorHelp, based on PetHelp.
	public static void Login(EmbeddedSQL esql) {
		try {
			System.out.println("1. Student");
			System.out.println("2. Tutor");
			System.out.println("3. Admin");
			int choice = readChoice();
			String role;
			if (choice == 1) {
				role = "Student";
			} else if (choice == 2) {
				role = "Tutor";
			} else if (choice == 3) {
				role = "Admin";
			} else {
				System.out.println("Invalid choice.");
				return;
			}
			String email = readText("Email: ");
			String password = readText("Password: ");
			// Jacob: SQL to get the user's hashed password goes here.
			// Check if the account exists or is banned.
			String passwordHash = null; // Replace this with the password hash from SQL.
			// Added jBCrypt password verification; not from Lab 6.
			if (passwordHash == null || !BCrypt.checkpw(password, passwordHash)) {
				System.out.println("Incorrect login information.");
				return;
			}
			// Jacob: SQL to get the user's ID goes here.
			int userID = -1; // Replace this with the ID from SQL.
			if (userID <= 0) {
				System.out.println("Account unavailable.");
				return;
			}
			System.out.println("Login successful!");
			if (role.equals("Student")) {
				StudentMenu(esql, userID);
			} else if (role.equals("Tutor")) {
				TutorMenu(esql, userID);
			} else {
				AdminMenu(esql, userID);
			}
		} catch (Exception e) {
			System.out.println("Login error: " + e.getMessage());
		}
	}

	// New StudentMenu() function. Reused the while, switch, and readChoice() from Lab 6.
	public static void StudentMenu(EmbeddedSQL esql, int studentID) {
		boolean keepon = true;
		while (keepon) {
			System.out.println("\nSTUDENT DASHBOARD");
			System.out.println("1. Browse tutor postings");
			System.out.println("2. Post a tutoring request");
			System.out.println("3. Apply to a tutor posting");
			System.out.println("4. View my sessions");
			System.out.println("5. View applicants for my request");
			System.out.println("6. Accept a tutor");
			System.out.println("7. Update my session");
			System.out.println("8. Cancel my session");
			System.out.println("9. Write a review");
			System.out.println("0. Logout");
			switch (readChoice()) {
				case 1: BrowseSessions(esql, "Tutor"); break;
				case 2: PostSession(esql, "Student", studentID); break;
				case 3: ApplyToSession(esql, "Student", studentID); break;
				case 4: MySessions(esql, "Student", studentID); break;
				case 5: ViewApplicants(esql, "Student", studentID); break;
				case 6: AcceptApplicant(esql, "Student", studentID); break;
				case 7: UpdateSession(esql, "Student", studentID); break;
				case 8: CancelSession(esql, "Student", studentID); break;
				case 9: WriteReview(esql, "Student", studentID); break;
				case 0: keepon = false; break;
				default: System.out.println("Unrecognized choice!"); break;
			}
		}
	}

	// New TutorMenu() function. Reused the while, switch, and readChoice() from Lab 6.
	public static void TutorMenu(EmbeddedSQL esql, int tutorID) {
		boolean keepon = true;
		while (keepon) {
			System.out.println("\nTUTOR DASHBOARD");
			System.out.println("1. Browse student requests");
			System.out.println("2. Post a tutoring opportunity");
			System.out.println("3. Apply to student request");
			System.out.println("4. View my sessions");
			System.out.println("5. View applicants for my posting");
			System.out.println("6. Accept a student");
			System.out.println("7. Update my session");
			System.out.println("8. Cancel my session");
			System.out.println("9. Write a review");
			System.out.println("0. Logout");
			switch (readChoice()) {
				case 1: BrowseSessions(esql, "Student"); break;
				case 2: PostSession(esql, "Tutor", tutorID); break;
				case 3: ApplyToSession(esql, "Tutor", tutorID); break;
				case 4: MySessions(esql, "Tutor", tutorID); break;
				case 5: ViewApplicants(esql, "Tutor", tutorID); break;
				case 6: AcceptApplicant(esql, "Tutor", tutorID); break;
				case 7: UpdateSession(esql, "Tutor", tutorID); break;
				case 8: CancelSession(esql, "Tutor", tutorID); break;
				case 9: WriteReview(esql, "Tutor", tutorID); break;
				case 0: keepon = false; break;
				default: System.out.println("Unrecognized choice!"); break;
			}
		}
	}

	// New AdminMenu() function. Reused the while, switch, and readChoice() from Lab 6.
	public static void AdminMenu(EmbeddedSQL esql, int adminID) {
		boolean keepon = true;
		while (keepon) {
			System.out.println("\nADMIN DASHBOARD");
			System.out.println("1. View users");
			System.out.println("2. View sessions");
			System.out.println("3. View reviews");
			System.out.println("4. Ban a user");
			System.out.println("5. Remove a review");
			System.out.println("0. Logout");
			switch (readChoice()) {
				case 1: ShowUsers(esql); break;
				case 2: ShowSessions(esql); break;
				case 3: ShowReviews(esql); break;
				case 4: BanUser(esql, adminID); break;
				case 5: RemoveReview(esql, adminID); break;
				case 0: keepon = false; break;
				default: System.out.println("Unrecognized choice!"); break;
			}
		}
	}

	// New BrowseSessions() function for TutorHelp. Jacob will add the SQL.
	public static void BrowseSessions(EmbeddedSQL esql, String host) {
		try {
			// Jacob: SQL to get all open sessions posted by the selected role goes here.
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// New PostSession() function. Uses Double.parseDouble() from the Lab 6 lecture.
	public static void PostSession(EmbeddedSQL esql, String role, int userID) {
		try {
			String course = readText("Course name: ");
			String date = readText("Date (YYYY-MM-DD): ");
			String start = readText("Start time (HH:MM): ");
			String end = readText("End time (HH:MM): ");
			double rate = Double.parseDouble(readText("Hourly rate: "));
			String location = readText("Location: ");
			String summary = readText("Session summary: ");
			// Jacob: SQL to create a new tutoring session goes here.
			// Make sure the user can post it and give the session a unique ID.
			boolean created = false; // Replace this with the INSERT result.
			if (created) {
				System.out.println("Tutoring session posted!");
			} else {
				System.out.println("Could not post session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New ApplyToSession() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void ApplyToSession(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Session ID: "));
			// Jacob: SQL to apply to a tutoring session goes here.
			// Make sure the session is open and the user hasn't already applied.
			boolean applied = false; // Replace this with the INSERT result.
			if (applied) {
				System.out.println("Application submitted!");
			} else {
				System.out.println("Could not apply.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New ViewApplicants() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void ViewApplicants(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Your session ID: "));
			// Jacob: SQL to get all applicants for this session goes here.
			// Make sure the session belongs to the logged-in user.
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New AcceptApplicant() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void AcceptApplicant(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Your session ID: "));
			int applicantID = Integer.parseInt(readText("Applicant ID: "));
			// Jacob: SQL to accept an applicant goes here.
			// Check that the user owns the session and the applicant actually applied.
			// Change the session status to Scheduled.
			boolean accepted = false; // Replace this with the UPDATE result.
			if (accepted) {
				System.out.println("Applicant accepted! Session scheduled.");
			} else {
				System.out.println("Could not accept applicant.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New MySessions() function for TutorHelp.
	public static void MySessions(EmbeddedSQL esql, String role, int userID) {
		try {
			// Jacob: SQL to get all sessions for the logged-in user goes here.
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// New UpdateSession() function for TutorHelp.
	public static void UpdateSession(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Session ID: "));
			String location = readText("New location: ");
			String summary = readText("New session summary: ");
			// Jacob: SQL to update the session's location and summary goes here.
			// Make sure the session belongs to the logged-in user.
			boolean changed = false; // Replace this with the UPDATE result.
			if (changed) {
				System.out.println("Session updated.");
			} else {
				System.out.println("Could not update session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New CancelSession() function for TutorHelp.
	public static void CancelSession(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Session ID: "));
			// Jacob: SQL to change the session status to Canceled goes here.
			// Make sure the user can cancel this session.
			boolean canceled = false; // Replace this with the UPDATE result.
			if (canceled) {
				System.out.println("Session canceled.");
			} else {
				System.out.println("Could not cancel session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New WriteReview() function for TutorHelp.
	public static void WriteReview(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Completed session ID: "));
			int rating = Integer.parseInt(readText("Rating (1-5): "));
			String comment = readText("Comment: ");
			if (rating < 1 || rating > 5) {
				System.out.println("Rating must be between 1 and 5.");
				return;
			}
			// Jacob: SQL to add a review goes here.
			// Make sure the user completed the session before leaving a review.
			boolean created = false; // Replace this with the result.
			if (created) {
				System.out.println("Review submitted.");
			} else {
				System.out.println("Could not submit review.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New ShowUsers() function for TutorHelp.
	public static void ShowUsers(EmbeddedSQL esql) {
		try {
			// Jacob: SQL to get all students and tutors goes here.
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// New ShowSessions() function for TutorHelp.
	public static void ShowSessions(EmbeddedSQL esql) {
		try {
			// Jacob: SQL to get all tutoring sessions goes here.
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// New ShowReviews() function for TutorHelp.
	public static void ShowReviews(EmbeddedSQL esql) {
		try {
			// Jacob: SQL to get all reviews goes here.
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// New BanUser() function for TutorHelp.
	public static void BanUser(EmbeddedSQL esql, int adminID) {
		try {
			String role = readText("Ban Student or Tutor? ");
			int userID = Integer.parseInt(readText("User ID: "));
			String reason = readText("Reason: ");
			// Jacob: SQL to ban a student or tutor goes here.
			boolean banned = false; // Replace this with the result.
			if (banned) {
				System.out.println("User banned.");
			} else {
				System.out.println("Could not ban user.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// New RemoveReview() function for TutorHelp.
	public static void RemoveReview(EmbeddedSQL esql, int adminID) {
		try {
			int reviewID = Integer.parseInt(readText("Review ID: "));
			// Jacob: SQL to mark a review as removed goes here.
			boolean removed = false; // Replace this with the result.
			if (removed) {
				System.out.println("Review removed.");
			} else {
				System.out.println("Could not remove review.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}
}
