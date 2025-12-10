/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science  &  Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */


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

/**
 * This class defines a simple embedded SQL utility class that is designed to
 * work with PostgreSQL JDBC drivers.
 *
 */
public class DBProject {

   // reference to physical database connection.
   private Connection _connection = null;

   // handling the keyboard inputs through a BufferedReader
   // This variable can be global for convenience.
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of DBProject
    *
    * @param hostname the MySQL or PostgreSQL server hostname
    * @param database the name of the database
    * @param username the user name used to login to the database
    * @param password the user login password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public DBProject (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         // constructs the connection URL
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");

         // obtain a physical connection
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }//end catch
   }//end DBProject

   /**
    * Method to execute an update SQL statement.  Update SQL instructions
    * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
    *
    * @param sql the input SQL string
    * @throws java.sql.SQLException when update failed
    */
   public void executeUpdate (String sql) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the update instruction
      stmt.executeUpdate (sql);

      // close the instruction
      stmt.close ();
   }//end executeUpdate

   /**
    * Method to execute an input query SQL instruction (i.e. SELECT).  This
    * method issues the query to the DBMS and outputs the results to
    * standard out.
    *
    * @param query the input query string
    * @return the number of rows returned
    * @throws java.sql.SQLException when failed to execute the query
    */
   public int executeQuery (String query) throws SQLException {
      // creates a statement object
      Statement stmt = this._connection.createStatement ();

      // issues the query instruction
      ResultSet rs = stmt.executeQuery (query);

      /*
       ** obtains the metadata object for the returned result set.  The metadata
       ** contains row and column info.
       */
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      // iterates through the result set and output them to standard out.
      boolean outputHeader = true;
      while (rs.next()){
	 if(outputHeader){
	    for(int i = 1; i <= numCol; i++){
		System.out.print(rsmd.getColumnName(i) + "\t");
	    }
	    System.out.println();
	    outputHeader = false;
	 }
         for (int i=1; i<=numCol; ++i)
            System.out.print (rs.getString (i) + "\t");
         System.out.println ();
         ++rowCount;
      }//end while
      stmt.close ();
      return rowCount;
   }//end executeQuery

   /**
    * Method to close the physical connection if it is open.
    */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }//end if
      }catch (SQLException e){
         // ignored.
      }//end try
   }//end cleanup

   /**
    * The main execution method
    *
    * @param args the command line arguments this inclues the <mysql|pgsql> <login file>
    */
   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            DBProject.class.getName () +
            " <dbname> <port> <user>");
         return;
      }//end if
      
      Greeting();
      DBProject esql = null;
      try{
         // use postgres JDBC driver.
         Class.forName ("org.postgresql.Driver").newInstance ();
         // instantiate the DBProject object and creates a physical
         // connection.
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new DBProject (dbname, dbport, user, "");

         boolean keepon = true;
         while(keepon) {
            // These are sample SQL statements
				System.out.println("MAIN MENU");
				System.out.println("---------");
				System.out.println("1. Add new customer");
				System.out.println("2. Add new room");
				System.out.println("3. Add new maintenance company");
				System.out.println("4. Add new repair");
				System.out.println("5. Add new Booking"); 
				System.out.println("6. Assign house cleaning staff to a room");
				System.out.println("7. Raise a repair request");
				System.out.println("8. Get number of available rooms");
				System.out.println("9. Get number of booked rooms");
				System.out.println("10. Get hotel bookings for a week");
				System.out.println("11. Get top number of rooms with highest price for a date range");
				System.out.println("12. Get top number of highest booking price for a customer");
				System.out.println("13. Get customer total cost occurred for a give date range"); 
				System.out.println("14. List the repairs made by maintenance company");
				System.out.println("15. Get top number of maintenance companies based on repair count");
				System.out.println("16. Get number of repairs occurred per year for a given hotel room");
				System.out.println("17. < EXIT");

            switch (readChoice()){
				   case 1: addCustomer(esql); break;
				   case 2: addRoom(esql); break;
				   case 3: addMaintenanceCompany(esql); break;
				   case 4: addRepair(esql); break;
				   case 5: bookRoom(esql); break;
				   case 6: assignHouseCleaningToRoom(esql); break;
				   case 7: repairRequest(esql); break;
				   case 8: numberOfAvailableRooms(esql); break;
				   case 9: numberOfBookedRooms(esql); break;
				   case 10: listHotelRoomBookingsForAWeek(esql); break;
				   case 11: topKHighestRoomPriceForADateRange(esql); break;
				   case 12: topKHighestPriceBookingsForACustomer(esql); break;
				   case 13: totalCostForCustomer(esql); break;
				   case 14: listRepairsMade(esql); break;
				   case 15: topKMaintenanceCompany(esql); break;
				   case 16: numberOfRepairsForEachRoomPerYear(esql); break;
				   case 17: keepon = false; break;
				   default : System.out.println("Unrecognized choice!"); break;
            }//end switch
         }//end while
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         // make sure to cleanup the created table and close the connection.
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }//end if
         }catch (Exception e) {
            // ignored.
         }//end try
      }//end try
   }//end main
   
   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface      	               \n" +
         "*******************************************************\n");
   }//end Greeting

   /*
    * Reads the users choice given from the keyboard
    * @int
    **/
   public static int readChoice() {
      int input;
      // returns only if a correct value is given.
      do {
         System.out.print("Please make your choice: ");
         try { // read the integer, parse it and break.
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
            continue;
         }//end try
      }while (true);
      return input;
   }//end readChoice

   
   public static void addCustomer(DBProject esql){
	  try {
      System.out.print("\tEnter first name: ");
      String fName = in.readLine();
      fName = fName.replace("'", "''"); 

      System.out.print("\tEnter last name: ");
      String lName = in.readLine();
      lName = lName.replace("'", "''"); 

      System.out.print("\tEnter address (can be empty): ");
      String address = in.readLine();
      address = address.replace("'", "''");

      System.out.print("\tEnter phone number (xxxxxxxxxxx): ");
      String phNo = in.readLine();

      System.out.print("\tEnter date of birth (MM/DD/YYYY): ");
      String dob = in.readLine();

      System.out.print("\tEnter gender (Male/Female/Other): ");
      String gender = in.readLine();
      gender = gender.replace("'", "''");

      String query =
         "INSERT INTO Customer (customerID, fName, lName, Address, phNo, DOB, gender) " + 
         "VALUES (" + " (SELECT MAX(customerID) + 1 FROM Customer), " + 
         "  '" + fName + "', '" + lName + "', '" + address + "', " + phNo + ", '" + dob + "', '" + gender + "');";

      esql.executeUpdate(query);
      System.out.println("Customer successfully added.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end addCustomer

   public static void addRoom(DBProject esql){
	  try {
      System.out.print("\tEnter hotel ID: ");
      String hotelID = in.readLine();

      System.out.print("\tEnter room type (Suite, Deluxe, Economy): ");
      String roomType = in.readLine();

      String query =
         "INSERT INTO Room (hotelID, roomNo, roomType) " +
         "VALUES (" + hotelID + ", " + " (SELECT MAX(roomNo) + 1 FROM Room WHERE hotelID = " + hotelID + "), '" + roomType + "');";

      esql.executeUpdate(query);
      System.out.println("Room successfully added.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end addRoom

   public static void addMaintenanceCompany(DBProject esql){
      try {
      System.out.print("\tEnter company name: ");
      String name = in.readLine();

      System.out.print("\tEnter company address: ");
      String address = in.readLine();

      System.out.print("\tIs the company certified? (true/false): ");
      String isCertified = in.readLine();

      String query =
         "INSERT INTO MaintenanceCompany (cmpID, name, address, isCertified) " +
         "VALUES (" + " (SELECT MAX(cmpID) + 1 FROM MaintenanceCompany) " + ", '" + name + "', '" + address + "', " + isCertified + ");";

      esql.executeUpdate(query);
      System.out.println("Maintenance company successfully added.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end addMaintenanceCompany

   public static void addRepair(DBProject esql){
	  try {
      System.out.print("\tEnter hotel ID: ");
      String hotelID = in.readLine(); 

      System.out.print("\tEnter room number: ");
      String roomNo = in.readLine();  

      System.out.print("\tEnter maintenance company ID: ");
      String mCompany = in.readLine();

      System.out.print("\tEnter repair date (MM/DD/YYYY): ");
      String repairDate = in.readLine();

      System.out.print("\tEnter repair description: ");
      String description = in.readLine();

      System.out.print("\tEnter repair type (Small, Medium, Large): ");
      String repairType = in.readLine();

      String query =
         "INSERT INTO Repair (rID, hotelID, roomNo, mCompany, repairDate, description, repairType) " +
         "VALUES (" + " (SELECT MAX(rID) + 1 FROM Repair), " + hotelID + ", " + roomNo + ", " + mCompany + ", " + "'" + repairDate + "', " + "'" + description + "', " + "'" + repairType + "'" + ");";

      esql.executeUpdate(query);
      System.out.println("Repair successfully added.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end addRepair

   public static void bookRoom(DBProject esql){
      // Given hotelID, roomNo and customer Name create a booking in the DB 
	  try {
      System.out.print("\tEnter hotel ID: ");
      String hotelID = in.readLine();

      System.out.print("\tEnter room number: ");
      String roomNo = in.readLine(); 

      System.out.print("\tEnter customer first name: ");
      String fName = in.readLine();

      System.out.print("\tEnter customer last name: ");
      String lName = in.readLine();

      System.out.print("\tEnter number of people: ");
      String noOfPeople = in.readLine();

      System.out.print("\tEnter booking date (MM/DD/YYYY): ");
      String bookingDate = in.readLine();

      String priceExpr =
         "COALESCE( " +
         " (SELECT SUM(price) / SUM(noOfPeople) " +
         "    FROM Booking " +
         "   WHERE hotelID = " + hotelID +
         "     AND roomNo  = " + roomNo + "), " +
         " 125 * " + noOfPeople +
         ")";

      String query =
         "INSERT INTO Booking (bID, customer, hotelID, roomNo, bookingDate, noOfPeople, price) " +
         "VALUES (" +
         " (SELECT MAX(bID) + 1 FROM Booking), " +
         " (SELECT customerID FROM Customer " +
         " WHERE fName = '" + fName + "' AND lName = '" + lName + "' LIMIT 1), " +
           hotelID + ", " +
           roomNo  + ", '" +
           bookingDate + "', " +
           noOfPeople + ", " +
           priceExpr +
         ");";

      esql.executeUpdate(query);
      System.out.println("Booking successfully created.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end bookRoom

   public static void assignHouseCleaningToRoom(DBProject esql){
      // Given Staff SSN, HotelID, roomNo Assign the staff to the room
	  try {
      System.out.print("\tEnter staff SSN: ");
      String SSN = in.readLine(); 

      System.out.print("\tEnter hotel ID: ");
      String hotelID = in.readLine();  

      System.out.print("\tEnter room number: ");
      String roomNo = in.readLine();

      String query =
         "INSERT INTO Assigned (asgID, staffID, hotelID, roomNo) " +
         "VALUES ( " +
         " (SELECT MAX(asgID) + 1 FROM Assigned), " + " " + SSN + ", " + hotelID + ", " + roomNo + ");";

      esql.executeUpdate(query);
      System.out.println("House cleaning staff assigned to room.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end assignHouseCleaningToRoom
   
   public static void repairRequest(DBProject esql){
      // Given a hotelID, Staff SSN, roomNo, repairID , date create a repair request in the DB
      // make repair first
      // make request
	  try {
      System.out.print("\tEnter hotel ID: ");
      String hotelID = in.readLine();      // numeric

      System.out.print("\tEnter Staff SSN: ");
      String staffSSN = in.readLine();     // numeric, Staff.SSN

      System.out.print("\tEnter repair ID: ");
      String repairID = in.readLine();     // numeric, Repair.rID

      System.out.print("\tEnter request date (MM-DD-YYYY): ");
      String requestDate = in.readLine();

      System.out.print("\tEnter request description: ");
      String description = in.readLine();
      description = description.replace("'", "''");  // escape quotes

      String managerExpr =
         "(SELECT h.manager " + "   FROM Hotel h, Staff s " + " WHERE h.hotelID = " + hotelID + " AND s.SSN = " + staffSSN + " AND s.employerID = h.hotelID)";

      String query =
         "INSERT INTO Request (reqID, managerID, repairID, requestDate, description) " +
         "VALUES (" +
         "  (SELECT MAX(reqID) + 1 FROM Request), " + managerExpr + ", " + repairID + ", '" + requestDate + "', '" + description + "'" + ");";

      esql.executeUpdate(query);
      System.out.println("Repair request successfully created.");
   } catch (Exception e) {
      System.err.println(e.getMessage());
   }
   }//end repairRequest
   
   public static void numberOfAvailableRooms(DBProject esql){
	  // Given a hotelID, get the count of rooms available 
      try {
      System.out.print("\tEnter hotelID: $");
      String input = in.readLine();

      String query = "SELECT count(*) FROM Room WHERE hotelID = " + input;

      System.out.println("Number of rooms for hotel " + input + " is:");
      esql.executeQuery(query);   // This prints the header + the count(*)

   } catch(Exception e){
      System.err.println(e.getMessage());
   }
   }//end numberOfAvailableRooms
   
   public static void numberOfBookedRooms(DBProject esql){
	  try{
         String query = "SELECT * FROM Room R WHERE R.hotelID = ";
         System.out.print("\tEnter hotelID: $");
         String input = in.readLine();
         query += input;

         query += " AND R.roomNo IN (SELECT B.roomNo FROM Booking B WHERE hotelID = " + input + ");";

         int rowCount = esql.executeQuery(query);
         System.out.println ("Number of booked rooms for hotel " + input + " is "  + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
     // Given a hotelID, get the count of rooms booked
      // Your code goes here.
      // ...
      // ...
   }//end numberOfBookedRooms
   
   public static void listHotelRoomBookingsForAWeek(DBProject esql){
      try{
         System.out.print("\tEnter hotelID: $");
         String hid = in.readLine();
         System.out.print("\tEnter Start Date (M/D/Y): $");
         String date = in.readLine();

         String query = "SELECT B.roomNo, B.bookingDate FROM Booking B WHERE B.hotelID = " + hid + " AND B.bookingDate BETWEEN '" + date + "' AND TO_DATE('" + date + "', 'MM/DD/YYYY') + INTERVAL '7 days';";

         esql.executeQuery(query);

         //System.out.println ("Number of booked rooms for hotel " + input + " is "  + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // Given a hotelID, date - list all the rooms booked for a week(including the input date) 
      // Your code goes here.
      // ...
      // ...
   }//end listHotelRoomBookingsForAWeek
   
   public static void topKHighestRoomPriceForADateRange(DBProject esql){
      try{
         System.out.print("\tEnter K: $");
         String k = in.readLine();
         System.out.print("\tEnter Start of Date Range (M/D/Y): $");
         String startDate = in.readLine();
         System.out.print("\tEnter End of Date Range (M/D/Y): $");
         String endDate = in.readLine();

         String query = "SELECT price, hotelID, roomNo FROM Booking B WHERE B.bookingDate BETWEEN '" + startDate + "' AND '" + endDate + "' ORDER BY price DESC LIMIT " + k + ";";

         esql.executeQuery(query);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // List Top K Rooms with the highest price for a given date range
      // Your code goes here.
      // ...
      // ...
   }//end topKHighestRoomPriceForADateRange
   
   public static void topKHighestPriceBookingsForACustomer(DBProject esql){
      try{
         System.out.print("\tEnter The Top Amount of Prices: $");
         String k = in.readLine();
         System.out.print("\tEnter First Name: $");
         String fname = in.readLine();
         System.out.print("\tEnter Last Name: $");
         String lname = in.readLine();

         String query = "SELECT price FROM Booking B WHERE B.customer IN (SELECT C.customerID FROM Customer C WHERE C.fname = '" + fname + "' AND C.lname = '" + lname + "') ORDER BY price DESC LIMIT " + k + ";";

         esql.executeQuery(query);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // Given a customer Name, List Top K highest booking price for a customer 
      // Your code goes here.
      // ...
      // ...
   }//end topKHighestPriceBookingsForACustomer
   
   public static void totalCostForCustomer(DBProject esql){
      try{
         System.out.print("\tEnter hotelID: $");
         String hid = in.readLine();
         System.out.print("\tEnter First Name: $");
         String fname = in.readLine();
         System.out.print("\tEnter Last Name: $");
         String lname = in.readLine();
         System.out.print("\tEnter Start of Date Range (M/D/Y): $");
         String startDate = in.readLine();
         System.out.print("\tEnter End of Date Range (M/D/Y): $");
         String endDate = in.readLine();

         String query = "SELECT SUM(price) FROM Booking B WHERE " + hid + "= B.hotelID AND B.bookingDate BETWEEN " + startDate + " AND " + endDate + " AND B.customer IN (SELECT C.customerID FROM Customer C WHERE C.fname = " + fname + " AND C.lname = " + lname + ");";

         esql.executeQuery(query);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // Given a hotelID, customer Name and date range get the total cost incurred by the customer
      // Your code goes here.
      // ...
      // ...
   }//end totalCostForCustomer
   
   public static void listRepairsMade(DBProject esql){
      try{
         System.out.print("\tEnter Maintenance Company Name: $");
         String companyName = in.readLine();

         String query = "SELECT R.repairType, R.hotelID, R.roomNo FROM Repair R, MaintenanceCompany M WHERE R.mCompany = M.cmpID AND M.name = '" + companyName + "';";

         int rowCount = esql.executeQuery(query);
         System.out.println ("Number of repairs made by " + companyName + " is "  + rowCount);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // Given a Maintenance company name list all the repairs along with repairType, hotelID and roomNo
      // Your code goes here.
      // ...
      // ...
   }//end listRepairsMade
   
   public static void topKMaintenanceCompany(DBProject esql){
      try{
         System.out.print("\tEnter The Top Amount of Companies: $");
         String k = in.readLine();

         String query = "SELECT M.name, Count(R) FROM Repair R JOIN MaintenanceCompany M ON R.mCompany = M.cmpID GROUP BY M.name ORDER BY COUNT(*) DESC LIMIT " + k + ";";

         esql.executeQuery(query);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // List Top K Maintenance Company Names based on total repair count (descending order)
      // Your code goes here.
      // ...
      // ...
   }//end topKMaintenanceCompany
   
   public static void numberOfRepairsForEachRoomPerYear(DBProject esql){
      try{
         System.out.print("\tEnter hotelID: $");
         String hid = in.readLine();
         System.out.print("\tEnter Room Number: $");
         String roomNum = in.readLine();

         String query = "SELECT COUNT(*), EXTRACT(YEAR FROM R.repairDate) FROM Repair R WHERE R.hotelID = "+ hid + " AND R.roomNo = " + roomNum + " GROUP BY EXTRACT(YEAR FROM R.repairDate);";

         esql.executeQuery(query);
      }catch(Exception e){
         System.err.println (e.getMessage());
      }
	  // Given a hotelID, roomNo, get the count of repairs per year
      // Your code goes here.
      // ...
      // ...
   }//end listRepairsMade

}//end DBProject
