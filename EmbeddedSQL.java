// References and uses Lab 6's EmbeddedSQL.java script as a template

import org.mindrot.jbcrypt.BCrypt;  // Added for hashing, similar to bCrypt which I used in CS110 for hashing
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.PreparedStatement;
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
					System.out.print(rsmd.getColumnName(i) + " | ");
				}
				System.out.println();
				outputHeader = false;
			}
			for (int i = 1; i <= numCol; i++) {
				System.out.print(rs.getString(i) + " | ");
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

	// Modified lab6 BufferedReader and readLine() for sql injection protection
	// Only letters, digits, spaces allowed
	public static boolean isSafeText(String s) {
		return s != null && s.matches("[A-Za-z0-9 .,:@_-]*") && !s.contains("--");
	}

	public static String readText(String message) throws Exception {
		System.out.print(message);
		String text = in.readLine();
		if (!isSafeText(text)) {
			throw new Exception("Input contains invalid characters.");
		}
		return text;
	}

	// Passwords are hashed and never put into SQL, so they may contain special characters.
	public static String readPassword(String message) throws Exception {
		System.out.print(message);
		return in.readLine();
	}

	// Prints a ResultSet the same way Lab 6's executeQuery() does. Returns the row count.
	public static int printResults(ResultSet rs) throws SQLException {
		ResultSetMetaData rsmd = rs.getMetaData();
		int numCol = rsmd.getColumnCount();
		int rowCount = 0;
		boolean outputHeader = true;
		while (rs.next()) {
			if (outputHeader) {
				for (int i = 1; i <= numCol; i++) {
					System.out.print(rsmd.getColumnName(i) + " | ");
				}
				System.out.println();
				outputHeader = false;
			}
			for (int i = 1; i <= numCol; i++) {
				System.out.print(rs.getString(i) + " | ");
			}
			System.out.println();
			++rowCount;
		}
		return rowCount;
	}
	
	// Register() function based on PetHelp.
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
			String password = readPassword("Password: ");
			String college = readText("College: ");
			int year = 0;
			String details;
			if (role.equals("Student")) {
				details = readText("Major: ");
				year = Integer.parseInt(readText("Year: "));
			} else {
				details = readText("Expertise: ");
			}
			if (name.length() == 0 || email.length() == 0 ||
				password.length() == 0 || college.length() == 0) {
				System.out.println("Required information is missing.");
				return;
			}
			if (role.equals("Student") && year <= 0) {
				System.out.println("Year must be greater than 0.");
				return;
			}
			// Added jBCrypt for password hashing; not from Lab 6.
			String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
			// Register SQL
			String query;
			if (role.equals("Student")) {
				query = "INSERT INTO STUDENTS (studentID, sname, college, major, email, password_hash, year) " +
						"VALUES ((SELECT COALESCE(MAX(studentID), 0) + 1 FROM STUDENTS), ?, ?, ?, ?, ?, ?)"; // the variables storing
			} else {
				query = "INSERT INTO TUTORS (tutorID, tname, college, expertise, email, password_hash) " +
				        "VALUES ((SELECT COALESCE(MAX(tutorID), 0) + 1 FROM TUTORS), ?, ?, ?, ?, ?)";
			}
			boolean created = false;
			try { // fill in values typed in by user during registration
				PreparedStatement stmt = esql._connection.prepareStatement(query);
				stmt.setString(1, name);
				stmt.setString(2, college);
				stmt.setString(3, details);
				stmt.setString(4, email);
				stmt.setString(5, passwordHash);
				if (role.equals("Student")) {
						stmt.setInt(6, year);
				}
				stmt.executeUpdate();
				stmt.close();
				created = true;
			} catch (SQLException e) {
				if ("23505".equals(e.getSQLState())) {
					System.out.println("That email is already registered.");
				} else {
					System.out.println("Database error: " + e.getMessage());
				}
			}
			if (created) {
				System.out.println("Account created. You can now log in.");
			} else {
				System.out.println("Could not create account.");
			}
		} catch (Exception e) {
			System.out.println("Registration error: " + e.getMessage());
		}
	}

	// Login() function based on PetHelp.
	public static void Login(EmbeddedSQL esql) {
		try {
			System.out.println("1. Student");
			System.out.println("2. Tutor");
			System.out.println("3. Admin");
			int choice = readChoice();
			String role;	// select role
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
			String password = readPassword("Password: ");
			String query;
			if (role.equals("Student")) { // search compares for user credentials match
				query = "SELECT studentID, password_hash, banned_by FROM STUDENTS WHERE email = ?";
			} else if (role.equals("Tutor")) {
				query = "SELECT tutorID, password_hash, banned_by FROM TUTORS WHERE email = ?";
			} else {
				query = "SELECT adminID, password_hash, NULL::int FROM ADMINS WHERE email = ?";
			}
			// defaults
			String passwordHash = null;
			int userID = -1;
			boolean banned = false;
			// filling into ?
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setString(1, email);
			ResultSet rs = stmt.executeQuery();
			if (rs.next()) {
				userID = rs.getInt(1);
				passwordHash = rs.getString(2);
				rs.getInt(3);
				banned = !rs.wasNull();
			}
			rs.close();
			stmt.close();
			// Added jBCrypt password verification; not from Lab 6.
			if (passwordHash == null || !BCrypt.checkpw(password, passwordHash)) {
				System.out.println("Incorrect login information.");
				return;
			}
			if (banned) { // can't access account when banned
				System.out.println("This account has been banned.");
				return;
			}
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

	// StudentMenu() function. Reused the while, switch, and readChoice() from Lab 6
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

	// TutorMenu() function. Reused the while, switch, and readChoice() from Lab 6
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

	// AdminMenu() function. Reused the while, switch, and readChoice() from Lab 6.
	public static void AdminMenu(EmbeddedSQL esql, int adminID) {
		boolean keepon = true;
		while (keepon) {
			System.out.println("\nADMIN DASHBOARD");
			System.out.println("1. View users");
			System.out.println("2. View sessions");
			System.out.println("3. View reviews");
			System.out.println("4. Ban a user");
			System.out.println("5. Remove a review");
			System.out.println("6. Reports");
			System.out.println("0. Logout");
			switch (readChoice()) {
				case 1: ShowUsers(esql); break;
				case 2: ShowSessions(esql); break;
				case 3: ShowReviews(esql); break;
				case 4: BanUser(esql, adminID); break;
				case 5: RemoveReview(esql, adminID); break;
				case 6: ReportsMenu(esql); break;
				case 0: keepon = false; break;
				default: System.out.println("Unrecognized choice!"); break;
			}
		}
	}

	// ReportsMenu() function. Reused the while, switch, and readChoice() from Lab 6.
	public static void ReportsMenu(EmbeddedSQL esql) {
		boolean keepon = true;
		while (keepon) {
			System.out.println("\nREPORTS");
			System.out.println("1. Available tutors with an average rating of 4 or higher");
			System.out.println("2. Reviews by students who booked a session with a tutor");
			System.out.println("3. Lowest rated review for a tutor");
			System.out.println("4. Low rated tutors with no scheduled sessions (ban candidates)");
			System.out.println("5. Students with canceled sessions");
			System.out.println("6. All scheduled sessions");
			System.out.println("0. Back");
			switch (readChoice()) {
				case 1: AvailableGoodTutors(esql); break;
				case 2: StudentReviewsForTutor(esql); break;
				case 3: LowestReviewForTutor(esql); break;
				case 4: LowRatedTutors(esql); break;
				case 5: StudentsWithCanceledSessions(esql); break;
				case 6: ScheduledSessions(esql); break;
				case 0: keepon = false; break;
				default: System.out.println("Unrecognized choice!"); break;
			}
		}
	}

	// BrowseSessions() function
	public static void BrowseSessions(EmbeddedSQL esql, String host) {
		try { // SQL to get all open sessions posted by the selected role
			String query;
			if (host.equals("Tutor")) {
				query = "SELECT S.sessionID, T.tname AS tutor, S.course_name, S.session_date, S.start_time, " +
				        "S.end_time, S.hourly_rate, S.location, S.session_summary " +
				        "FROM SESSIONS S, TUTORS T " +
				        "WHERE S.tutorID = T.tutorID AND S.status = 'Open' AND S.session_host = 'Tutor'";
			} else {
				query = "SELECT S.sessionID, ST.sname AS student, S.course_name, S.session_date, S.start_time, " +
				        "S.end_time, S.hourly_rate, S.location, S.session_summary " +
				        "FROM SESSIONS S, STUDENTS ST " +
				        "WHERE S.studentID = ST.studentID AND S.status = 'Open' AND S.session_host = 'Student'";
			}
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// PostSession() function. Uses Double.parseDouble() from the Lab 6 lecture.
	public static void PostSession(EmbeddedSQL esql, String role, int userID) {
		try {
			String course = readText("Course name: ");
			String date = readText("Date (YYYY-MM-DD): ");
			String start = readText("Start time (HH:MM): ");
			String end = readText("End time (HH:MM): ");
			double rate = Double.parseDouble(readText("Hourly rate: "));
			String location = readText("Location: ");
			String summary = readText("Session summary: ");
			if (!java.time.LocalTime.parse(end).isAfter(java.time.LocalTime.parse(start))) { // catch invalid end time before start time
				System.out.println("End time must be later than start time.");
				return;
			}
			// SQL to create a new tutoring session
			// Ensures the user can post it and give the session a unique ID.
			String query;
			if (role.equals("Student")) {
				query = "INSERT INTO SESSIONS (sessionID, session_date, start_time, end_time, hourly_rate, " +
				        "status, course_name, location, studentID, tutorID, session_summary, session_host) " +
				        "VALUES ((SELECT COALESCE(MAX(sessionID), 0) + 1 FROM SESSIONS), " +
				        "CAST(? AS DATE), CAST(? AS TIME), CAST(? AS TIME), ?, 'Open', ?, ?, ?, NULL, ?, 'Student')";
			} else {
				query = "INSERT INTO SESSIONS (sessionID, session_date, start_time, end_time, hourly_rate, " +
				        "status, course_name, location, studentID, tutorID, session_summary, session_host) " +
				        "VALUES ((SELECT COALESCE(MAX(sessionID), 0) + 1 FROM SESSIONS), " +
				        "CAST(? AS DATE), CAST(? AS TIME), CAST(? AS TIME), ?, 'Open', ?, ?, NULL, ?, ?, 'Tutor')";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query); // connect and run
			// fill in the ?
			stmt.setString(1, date);
			stmt.setString(2, start);
			stmt.setString(3, end);
			stmt.setDouble(4, rate);
			stmt.setString(5, course);
			stmt.setString(6, location);
			stmt.setInt(7, userID);
			stmt.setString(8, summary);
			boolean created = stmt.executeUpdate() > 0;
			stmt.close(); 
			if (created) {
				System.out.println("Tutoring session posted!");
			} else {
				System.out.println("Could not post session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// ApplyToSession() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void ApplyToSession(EmbeddedSQL esql, String role, int userID) {
		try {	// SQL to apply to a tutoring session
			int sessionID = Integer.parseInt(readText("Session ID: "));
			String query;
			if (role.equals("Student")) {
				query = "INSERT INTO STUDENT_APPLY (studentID, sessionID) " +
				        "SELECT ?, sessionID FROM SESSIONS " +
				        "WHERE sessionID = ? AND status = 'Open' AND session_host = 'Tutor'";
			} else {
				query = "INSERT INTO TUTOR_APPLY (tutorID, sessionID) " +
				        "SELECT ?, sessionID FROM SESSIONS " +
				        "WHERE sessionID = ? AND status = 'Open' AND session_host = 'Student'";
			}
			boolean applied = false;
			try {
				PreparedStatement stmt = esql._connection.prepareStatement(query);
				// fill ?
				stmt.setInt(1, userID);
				stmt.setInt(2, sessionID);
				applied = stmt.executeUpdate() > 0;
				stmt.close();
			} catch (SQLException e) { // ensures the session is open and the user hasn't already applied
				if ("23505".equals(e.getSQLState())) {
					System.out.println("You already applied to this session.");
				} else {
					System.out.println("Database error: " + e.getMessage());
				}
			}
			if (applied) {
				System.out.println("Application submitted!");
			} else {
				System.out.println("Could not apply.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// ViewApplicants() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void ViewApplicants(EmbeddedSQL esql, String role, int userID) {
		try { // SQL to get all applicants for this session goes here, ensures the session belongs to the logged-in user.
			int sessionID = Integer.parseInt(readText("Your session ID: "));
			String query;
			if (role.equals("Student")) {
				query = "SELECT T.tutorID AS applicant_id, T.tname AS name, T.expertise, T.availability " +
				        "FROM TUTOR_APPLY A, TUTORS T, SESSIONS S " +
				        "WHERE A.tutorID = T.tutorID AND A.sessionID = S.sessionID " +
				        "AND S.sessionID = ? AND S.studentID = ? AND S.session_host = 'Student'";
			} else {
				query = "SELECT ST.studentID AS applicant_id, ST.sname AS name, ST.major, ST.year " +
				        "FROM STUDENT_APPLY A, STUDENTS ST, SESSIONS S " +
				        "WHERE A.studentID = ST.studentID AND A.sessionID = S.sessionID " +
				        "AND S.sessionID = ? AND S.tutorID = ? AND S.session_host = 'Tutor'";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			// fill ?
			stmt.setInt(1, sessionID);
			stmt.setInt(2, userID);
			ResultSet rs = stmt.executeQuery();
			int rowCount = printResults(rs);
			rs.close();
			stmt.close();
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// AcceptApplicant() function. Uses Integer.parseInt() from the Lab 6 lecture.
	public static void AcceptApplicant(EmbeddedSQL esql, String role, int userID) {
		try { // SQL to accept an applicant
			int sessionID = Integer.parseInt(readText("Your session ID: "));
			int applicantID = Integer.parseInt(readText("Applicant ID: "));
			String query;
			if (role.equals("Student")) {
				query = "UPDATE SESSIONS SET tutorID = ?, status = 'Scheduled' " +
				        "WHERE sessionID = ? AND studentID = ? AND session_host = 'Student' AND status = 'Open' " +
				        "AND EXISTS (SELECT 1 FROM TUTOR_APPLY A, TUTORS T " +
				        "WHERE A.tutorID = T.tutorID AND T.banned_by IS NULL AND A.tutorID = ? AND A.sessionID = ?)";
			} else {
				query = "UPDATE SESSIONS SET studentID = ?, status = 'Scheduled' " +
				        "WHERE sessionID = ? AND tutorID = ? AND session_host = 'Tutor' AND status = 'Open' " +
				        "AND EXISTS (SELECT 1 FROM STUDENT_APPLY A, STUDENTS ST " +
				        "WHERE A.studentID = ST.studentID AND ST.banned_by IS NULL AND A.studentID = ? AND A.sessionID = ?)";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setInt(1, applicantID);
			stmt.setInt(2, sessionID);
			stmt.setInt(3, userID);
			stmt.setInt(4, applicantID);
			stmt.setInt(5, sessionID);
			boolean accepted = stmt.executeUpdate() > 0;
			stmt.close();
			if (accepted) { // Change the session status to Scheduled.
				System.out.println("Applicant accepted! Session scheduled.");
			} else { 
				System.out.println("Could not accept applicant.");
			}
		} catch (Exception e) { // Check that the user owns the session and the applicant actually applied.
			System.out.println("Error: " + e.getMessage());
		}
	}

	// MySessions() function
	public static void MySessions(EmbeddedSQL esql, String role, int userID) {
		try { // SQL to get all sessions for the logged-in user
			String query;
			if (role.equals("Student")) {
				query = "SELECT S.sessionID, S.status, S.course_name, S.session_date, S.start_time, " +
				        "S.end_time, S.hourly_rate, S.location, S.session_summary " +
				        "FROM SESSIONS S WHERE S.studentID = ?";
			} else {
				query = "SELECT S.sessionID, S.status, S.course_name, S.session_date, S.start_time, " +
				        "S.end_time, S.hourly_rate, S.location, S.session_summary " +
				        "FROM SESSIONS S WHERE S.tutorID = ?";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setInt(1, userID);
			ResultSet rs = stmt.executeQuery();
			int rowCount = printResults(rs);
			rs.close();
			stmt.close();
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// UpdateSession() function
	public static void UpdateSession(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Session ID: "));
			String location = readText("New location: ");
			String summary = readText("New session summary: ");
			String query;
			if (role.equals("Student")) { // SQL to update the session's location and summary
				query = "UPDATE SESSIONS SET location = ?, session_summary = ? " +
				        "WHERE sessionID = ? AND studentID = ? AND status IN ('Open', 'Scheduled')";
			} else {
				query = "UPDATE SESSIONS SET location = ?, session_summary = ? " +
				        "WHERE sessionID = ? AND tutorID = ? AND status IN ('Open', 'Scheduled')";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			// fill ?
			stmt.setString(1, location);
			stmt.setString(2, summary);
			stmt.setInt(3, sessionID);
			stmt.setInt(4, userID);
			boolean changed = stmt.executeUpdate() > 0;
			stmt.close();
			if (changed) { // Ensures the session belongs to the logged-in user.
				System.out.println("Session updated.");
			} else {
				System.out.println("Could not update session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// CancelSession() function
	public static void CancelSession(EmbeddedSQL esql, String role, int userID) {
		try { // SQL to change the session status to Canceled
			int sessionID = Integer.parseInt(readText("Session ID: "));
			String query;
			if (role.equals("Student")) {
				query = "UPDATE SESSIONS SET status = 'Canceled' " +
				        "WHERE sessionID = ? AND studentID = ? AND status IN ('Open', 'Scheduled', 'In Progress')";
			} else {
				query = "UPDATE SESSIONS SET status = 'Canceled' " +
				        "WHERE sessionID = ? AND tutorID = ? AND status IN ('Open', 'Scheduled', 'In Progress')";
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setInt(1, sessionID);
			stmt.setInt(2, userID);
			boolean canceled = stmt.executeUpdate() > 0;
			stmt.close();
			if (canceled) { // Ensures the user can cancel this session.
				System.out.println("Session canceled.");
			} else {
				System.out.println("Could not cancel session.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// WriteReview() function
	public static void WriteReview(EmbeddedSQL esql, String role, int userID) {
		try {
			int sessionID = Integer.parseInt(readText("Completed session ID: "));
			int rating = Integer.parseInt(readText("Rating (1-5): "));
			String comment = readText("Comment: ");
			if (rating < 1 || rating > 5) {
				System.out.println("Rating must be between 1 and 5.");
				return;
			}
			String query;
			if (role.equals("Student")) {
				query = "INSERT INTO REVIEWS (reviewID, rating, comment, review_date, studentID, tutorID, review_type) " +
				        "SELECT (SELECT COALESCE(MAX(reviewID), 0) + 1 FROM REVIEWS), ?, ?, CURRENT_DATE, " +
				        "studentID, tutorID, 'Student' " +
				        "FROM SESSIONS " +
				        "WHERE sessionID = ? AND status = 'Completed' AND studentID = ? AND tutorID IS NOT NULL"; // Ensures the user completed the session before leaving a review.
			} else {
				query = "INSERT INTO REVIEWS (reviewID, rating, comment, review_date, studentID, tutorID, review_type) " +
				        "SELECT (SELECT COALESCE(MAX(reviewID), 0) + 1 FROM REVIEWS), ?, ?, CURRENT_DATE, " +
				        "studentID, tutorID, 'Tutor' " +
				        "FROM SESSIONS " +
				        "WHERE sessionID = ? AND status = 'Completed' AND tutorID = ? AND studentID IS NOT NULL"; // Ensures the user completed the session before leaving a review.
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			// fill ?
			stmt.setInt(1, rating);
			stmt.setString(2, comment);
			stmt.setInt(3, sessionID);
			stmt.setInt(4, userID);
			boolean created = stmt.executeUpdate() > 0;
			stmt.close();
			if (created) {
				System.out.println("Review submitted.");
			} else {
				System.out.println("Could not submit review.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// ShowUsers() function
	public static void ShowUsers(EmbeddedSQL esql) {
		try {
			String query = "SELECT 'Student' AS role, studentID AS id, sname AS name, email, banned_by, ban_comment " +
			               "FROM STUDENTS " +
			               "UNION ALL " +
			               "SELECT 'Tutor', tutorID, tname, email, banned_by, ban_comment " +
			               "FROM TUTORS " +
			               "ORDER BY role, id";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// ShowSessions() function
	public static void ShowSessions(EmbeddedSQL esql) {
		try { // SQL to get all tutoring sessions
			String query = "SELECT sessionID, session_host, status, course_name, session_date, start_time, " +
			               "end_time, hourly_rate, location, studentID, tutorID " +
			               "FROM SESSIONS ORDER BY sessionID";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// ShowReviews() function
	public static void ShowReviews(EmbeddedSQL esql) {
		try { // SQL to get all reviews goes here.
			String query = "SELECT reviewID, rating, comment, review_date, studentID, tutorID, review_type, removed_by " +
			               "FROM REVIEWS ORDER BY reviewID";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// BanUser() function
	public static void BanUser(EmbeddedSQL esql, int adminID) {
		try { // SQL to ban a student or tutor
			String role = readText("Ban Student or Tutor? ");
			int userID = Integer.parseInt(readText("User ID: "));
			String reason = readText("Reason: ");
			if (reason.length() == 0) {
				System.out.println("A reason is required.");
				return;
			}
			String query;
			if (role.equalsIgnoreCase("Student")) {
				query = "UPDATE STUDENTS SET banned_by = ?, ban_comment = ? " +
				        "WHERE studentID = ? AND banned_by IS NULL";
			} else if (role.equalsIgnoreCase("Tutor")) {
				query = "UPDATE TUTORS SET banned_by = ?, ban_comment = ? " +
				        "WHERE tutorID = ? AND banned_by IS NULL";
			} else {
				System.out.println("Please enter Student or Tutor.");
				return;
			}
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			// fill ?
			stmt.setInt(1, adminID);
			stmt.setString(2, reason);
			stmt.setInt(3, userID);
			boolean banned = stmt.executeUpdate() > 0;
			stmt.close();
			if (banned) {
				System.out.println("User banned.");
			} else {
				System.out.println("Could not ban user.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// RemoveReview() function
	public static void RemoveReview(EmbeddedSQL esql, int adminID) {
		try {
			int reviewID = Integer.parseInt(readText("Review ID: "));
			String query = "UPDATE REVIEWS SET removed_by = ? WHERE reviewID = ? AND removed_by IS NULL";
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setInt(1, adminID);
			stmt.setInt(2, reviewID);
			boolean removed = stmt.executeUpdate() > 0;
			stmt.close();
			if (removed) {
				System.out.println("Review removed.");
			} else {
				System.out.println("Could not remove review.");
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// REPORT MENU QUERIES 6, 2 new

	// Query 1: List all tutors who currently have no sessions scheduled and have an average of 4 stars rating
	public static void AvailableGoodTutors(EmbeddedSQL esql) {
		try {
			String query = "SELECT T.tutorID, T.tname, T.expertise, T.availability, ROUND(AVG(R.rating), 2) AS avg_rating " +
			               "FROM TUTORS T, REVIEWS R " +
			               "WHERE T.tutorID = R.tutorID AND R.review_type = 'Student' " +
			               "AND R.removed_by IS NULL AND T.banned_by IS NULL " +
			               "AND NOT EXISTS (SELECT 1 FROM SESSIONS S " +
			               					"WHERE S.tutorID = T.tutorID AND S.status = 'Scheduled') " +
			               "GROUP BY T.tutorID, T.tname, T.expertise, T.availability " +
			               "HAVING AVG(R.rating) >= 4 " +
			               "ORDER BY avg_rating DESC";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// Query 2: Find the reviews of students who have booked a session with the input name
	public static void StudentReviewsForTutor(EmbeddedSQL esql) {
		try {
			String name = readText("\tEnter tutor name: ");
			String query = "SELECT R.reviewID, ST.sname AS student, T2.tname AS reviewed_tutor, R.rating, R.comment, R.review_date " +
			               "FROM REVIEWS R, STUDENTS ST, TUTORS T2 " +
			               "WHERE R.studentID = ST.studentID AND R.tutorID = T2.tutorID " +
			               "AND R.review_type = 'Student' AND R.removed_by IS NULL " +
			               "AND ST.studentID IN (SELECT S.studentID FROM SESSIONS S, TUTORS T " +
												"WHERE S.tutorID = T.tutorID AND LOWER(T.tname) LIKE LOWER(?) " +
												"AND S.status IN ('Scheduled', 'In Progress', 'Completed')) " +
			               "ORDER BY R.review_date, R.reviewID";
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setString(1, "%" + name + "%");
			ResultSet rs = stmt.executeQuery();
			int rowCount = printResults(rs);
			rs.close();
			stmt.close();
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Query 3: Find the lowest rated review for the input Tutor name
	public static void LowestReviewForTutor(EmbeddedSQL esql) {
		try {
			String name = readText("\tEnter tutor name: ");
			String query = "SELECT R.reviewID, T.tname AS tutor, ST.sname AS student, R.rating, R.comment, R.review_date " +
			               "FROM REVIEWS R, TUTORS T, STUDENTS ST " +
			               "WHERE R.tutorID = T.tutorID AND R.studentID = ST.studentID " +
			               "AND R.review_type = 'Student' AND R.removed_by IS NULL " +
			               "AND LOWER(T.tname) LIKE LOWER(?) " +
			               "AND R.rating = (SELECT MIN(R2.rating) FROM REVIEWS R2 " +
			               					"WHERE R2.tutorID = R.tutorID AND R2.review_type = 'Student' AND R2.removed_by IS NULL)";
			PreparedStatement stmt = esql._connection.prepareStatement(query);
			stmt.setString(1, "%" + name + "%");
			ResultSet rs = stmt.executeQuery();
			int rowCount = printResults(rs);
			rs.close();
			stmt.close();
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Query 4: Find all tutors with less than 2 star average rating and no sessions with scheduled status
	public static void LowRatedTutors(EmbeddedSQL esql) {
		try {
			String query = "SELECT T.tutorID, T.tname, T.email, ROUND(AVG(R.rating), 2) AS avg_rating " +
			               "FROM TUTORS T, REVIEWS R " +
			               "WHERE T.tutorID = R.tutorID AND R.review_type = 'Student' " +
			               "AND R.removed_by IS NULL AND T.banned_by IS NULL " +
			               "AND NOT EXISTS (SELECT 1 FROM SESSIONS S " +
											"WHERE S.tutorID = T.tutorID AND S.status = 'Scheduled') " +
			               "GROUP BY T.tutorID, T.tname, T.email " +
			               "HAVING AVG(R.rating) < 2 " +
			               "ORDER BY avg_rating";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// Query 5: Find all student names and their count of session status of cancelled
	public static void StudentsWithCanceledSessions(EmbeddedSQL esql) {
		try {
			String query = "SELECT ST.studentID, ST.sname, COUNT(*) AS canceled_sessions " +
			               "FROM STUDENTS ST, SESSIONS S " +
			               "WHERE ST.studentID = S.studentID AND S.status = 'Canceled' " +
			               "GROUP BY ST.studentID, ST.sname " +
			               "ORDER BY canceled_sessions DESC, ST.sname";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	// Query 6: Find all sessions with status of scheduled
	public static void ScheduledSessions(EmbeddedSQL esql) {
		try {
			String query = "SELECT S.sessionID, S.course_name, S.session_date, S.start_time, S.end_time, " +
			               "S.location, ST.sname AS student, T.tname AS tutor " +
			               "FROM SESSIONS S, STUDENTS ST, TUTORS T " +
			               "WHERE S.studentID = ST.studentID AND S.tutorID = T.tutorID AND S.status = 'Scheduled' " +
			               "ORDER BY S.session_date, S.start_time";
			int rowCount = esql.executeQuery(query);
			System.out.println("total row(s): " + rowCount);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}


