package com.example.myapplicationimat3911cw.model

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper


/* Database Config*/
private val DataBaseName = "CourseWorkDB.db"
private val ver : Int = 2  // Incremented to 2 for new tables

class DBHelper(context: Context) : SQLiteOpenHelper(context,DataBaseName,null ,ver) {

    /* Customer Table */
    private val CustomerTableName = "TCustomer"
    private val Customer_Column_ID = "CusId"
    private val Customer_Column_FullName = "CusFullName"
    private val Customer_Column_Email = "CusEmail"
    private val Customer_Column_PhoneNo = "CusPhoneNo"
    private val Customer_Column_UserName = "CusUserName"
    private val Customer_Column_Password = "CusPassword"
    private val Customer_Column_IsActive = "CusIsActive"

    /* Admin Table */
    private val AdminTableName = "TAdmin"
    private val Admin_Column_ID = "AdminId"
    private val Admin_Column_FullName = "AdminFullName"
    private val Admin_Column_Email = "AdminEmail"
    private val Admin_Column_PhoneNo = "AdminPhoneNo"
    private val Admin_Column_UserName = "AdminUserName"
    private val Admin_Column_Password = "AdminPassword"
    private val Admin_Column_IsActive = "AdminIsActive"

    /* Product Table */
    private val ProductTableName = "TProduct"
    private val Product_Column_ID = "ProdId"
    private val Product_Column_Name = "ProdName"
    private val Product_Column_Description = "ProdDescription"
    private val Product_Column_Price = "ProdPrice"
    private val Product_Column_Image = "ProdImage"
    private val Product_Column_Category = "ProdCategory"
    private val Product_Column_Available = "ProdAvailable"
    private val Product_Column_AdminId = "AdminId"

    /* Order Table */
    private val OrderTableName = "TOrder"
    private val Order_Column_ID = "OrderId"
    private val Order_Column_CusId = "CusId"
    private val Order_Column_Date = "OrderDate"
    private val Order_Column_Time = "OrderTime"
    private val Order_Column_Status = "OrderStatus"
    private val Order_Column_TotalAmount = "TotalAmount"
    private val Order_Column_PaymentId = "PaymentId"

    /* OrderDetails Table */
    private val OrderDetailsTableName = "TOrderDetails"
    private val OrderDetails_Column_ID = "OrderDetailsId"
    private val OrderDetails_Column_OrderId = "OrderId"
    private val OrderDetails_Column_ProdId = "ProdId"
    private val OrderDetails_Column_Quantity = "Quantity"
    private val OrderDetails_Column_UnitPrice = "UnitPrice"
    private val OrderDetails_Column_Subtotal = "Subtotal"

    /* Payment Table */
    private val PaymentTableName = "TPayment"
    private val Payment_Column_ID = "PaymentId"
    private val Payment_Column_OrderId = "OrderId"
    private val Payment_Column_Type = "PaymentType"
    private val Payment_Column_Amount = "Amount"
    private val Payment_Column_Date = "PaymentDate"
    private val Payment_Column_Time = "PaymentTime"
    private val Payment_Column_Status = "PaymentStatus"

    /* Feedback Table */
    private val FeedbackTableName = "TFeedback"
    private val Feedback_Column_ID = "FeedbackId"
    private val Feedback_Column_CusId = "CusId"
    private val Feedback_Column_OrderId = "OrderId"
    private val Feedback_Column_ProdId = "ProdId"
    private val Feedback_Column_Rating = "Rating"
    private val Feedback_Column_Text = "FeedbackText"
    private val Feedback_Column_Date = "FeedbackDate"
    private val Feedback_Column_Time = "FeedbackTime"

    /* Notification Table */
    private val NotificationTableName = "TNotification"
    private val Notification_Column_ID = "NotificationId"
    private val Notification_Column_CusId = "CusId"
    private val Notification_Column_AdminId = "AdminId"
    private val Notification_Column_OrderId = "OrderId"
    private val Notification_Column_Title = "NotificationTitle"
    private val Notification_Column_Message = "NotificationMessage"
    private val Notification_Column_Type = "NotificationType"
    private val Notification_Column_IsRead = "IsRead"
    private val Notification_Column_Date = "NotificationDate"
    private val Notification_Column_Time = "NotificationTime"

    // ..............................................................................
    // This is called the first time a database is accessed
    // Create a new database if not exist
    override fun onCreate(db: SQLiteDatabase?) {

        // Create Customer table
        var sqlCreateStatement: String = "CREATE TABLE $CustomerTableName ( $Customer_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, $Customer_Column_FullName TEXT NOT NULL, " +
                                         " $Customer_Column_Email TEXT NOT NULL, $Customer_Column_PhoneNo TEXT NOT NULL, $Customer_Column_UserName TEXT NOT NULL, " +
                                         " $Customer_Column_Password TEXT NOT NULL, $Customer_Column_IsActive INTEGER NOT NULL )"

        db?.execSQL(sqlCreateStatement)
//..........................................................
        //Create Admin table
        sqlCreateStatement = "CREATE TABLE $AdminTableName ( $Admin_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, $Admin_Column_FullName TEXT NOT NULL, " +
                " $Admin_Column_Email TEXT NOT NULL, $Admin_Column_PhoneNo TEXT NOT NULL, $Admin_Column_UserName TEXT NOT NULL, " +
                " $Admin_Column_Password TEXT NOT NULL, $Admin_Column_IsActive INTEGER NOT NULL )"

        db?.execSQL(sqlCreateStatement)

        //Create Product table
        sqlCreateStatement = "CREATE TABLE $ProductTableName ( $Product_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $Product_Column_Name TEXT NOT NULL, $Product_Column_Description TEXT, $Product_Column_Price REAL NOT NULL, " +
                " $Product_Column_Image TEXT, $Product_Column_Category TEXT NOT NULL, $Product_Column_Available INTEGER NOT NULL, " +
                " $Product_Column_AdminId INTEGER, FOREIGN KEY($Product_Column_AdminId) REFERENCES $AdminTableName($Admin_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        //Create Order table
        // Note: PaymentId is nullable and doesn't have FK constraint due to circular dependency
        // Relationship is maintained through Payment.OrderId foreign key
        sqlCreateStatement = "CREATE TABLE $OrderTableName ( $Order_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $Order_Column_CusId INTEGER NOT NULL, $Order_Column_Date TEXT NOT NULL, $Order_Column_Time TEXT NOT NULL, " +
                " $Order_Column_Status TEXT NOT NULL, $Order_Column_TotalAmount REAL NOT NULL, " +
                " $Order_Column_PaymentId INTEGER, FOREIGN KEY($Order_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        //Create OrderDetails table
        sqlCreateStatement = "CREATE TABLE $OrderDetailsTableName ( $OrderDetails_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $OrderDetails_Column_OrderId INTEGER NOT NULL, $OrderDetails_Column_ProdId INTEGER NOT NULL, " +
                " $OrderDetails_Column_Quantity INTEGER NOT NULL, $OrderDetails_Column_UnitPrice REAL NOT NULL, " +
                " $OrderDetails_Column_Subtotal REAL NOT NULL, " +
                " FOREIGN KEY($OrderDetails_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID), " +
                " FOREIGN KEY($OrderDetails_Column_ProdId) REFERENCES $ProductTableName($Product_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        //Create Payment table
        sqlCreateStatement = "CREATE TABLE $PaymentTableName ( $Payment_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $Payment_Column_OrderId INTEGER NOT NULL, $Payment_Column_Type TEXT NOT NULL, " +
                " $Payment_Column_Amount REAL NOT NULL, $Payment_Column_Date TEXT NOT NULL, " +
                " $Payment_Column_Time TEXT NOT NULL, $Payment_Column_Status TEXT NOT NULL, " +
                " FOREIGN KEY($Payment_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        //Create Feedback table
        sqlCreateStatement = "CREATE TABLE $FeedbackTableName ( $Feedback_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $Feedback_Column_CusId INTEGER NOT NULL, $Feedback_Column_OrderId INTEGER, " +
                " $Feedback_Column_ProdId INTEGER, $Feedback_Column_Rating INTEGER NOT NULL, " +
                " $Feedback_Column_Text TEXT, $Feedback_Column_Date TEXT NOT NULL, " +
                " $Feedback_Column_Time TEXT NOT NULL, " +
                " FOREIGN KEY($Feedback_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID), " +
                " FOREIGN KEY($Feedback_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID), " +
                " FOREIGN KEY($Feedback_Column_ProdId) REFERENCES $ProductTableName($Product_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        //Create Notification table
        sqlCreateStatement = "CREATE TABLE $NotificationTableName ( $Notification_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                " $Notification_Column_CusId INTEGER, $Notification_Column_AdminId INTEGER, " +
                " $Notification_Column_OrderId INTEGER, $Notification_Column_Title TEXT NOT NULL, " +
                " $Notification_Column_Message TEXT NOT NULL, $Notification_Column_Type TEXT NOT NULL, " +
                " $Notification_Column_IsRead INTEGER NOT NULL, $Notification_Column_Date TEXT NOT NULL, " +
                " $Notification_Column_Time TEXT NOT NULL, " +
                " FOREIGN KEY($Notification_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID), " +
                " FOREIGN KEY($Notification_Column_AdminId) REFERENCES $AdminTableName($Admin_Column_ID), " +
                " FOREIGN KEY($Notification_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID) )"

        db?.execSQL(sqlCreateStatement)

        // Insert default admin account
        insertDefaultAdmin(db)
    }

    // Insert default admin account for initial setup
    private fun insertDefaultAdmin(db: SQLiteDatabase?) {
        // Default admin credentials:
        // Username: admin
        // Password: admin123 (hashed using SHA-256)
        
        // Use the same hashing method as PasswordHasher utility
        val hashedPassword = hashPasswordSHA256("admin123")
        
        val insertAdmin = "INSERT INTO $AdminTableName " +
                "($Admin_Column_FullName, $Admin_Column_Email, $Admin_Column_PhoneNo, " +
                "$Admin_Column_UserName, $Admin_Column_Password, $Admin_Column_IsActive) " +
                "VALUES ('System Administrator', 'admin@cafeapp.com', '1234567890', 'admin', '$hashedPassword', 1)"
        
        try {
            db?.execSQL(insertAdmin)
        } catch (e: Exception) {
            // Admin might already exist, ignore error
            android.util.Log.e("DBHelper", "Default admin insertion error: ${e.message}")
        }
    }

    // SHA-256 hashing for password (same as PasswordHasher utility)
    private fun hashPasswordSHA256(password: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // This is called if the database ver. is changed
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Handle database migrations here
        if (oldVersion < 2) {
            // Version 2: Add new tables (Product, Order, OrderDetails, Payment, Feedback, Notification)
            // Note: If upgrading from version 1, create new tables
            // Drop existing tables if needed, or use ALTER TABLE for modifications
            
            // For clean migration, we'll drop and recreate (use with caution in production)
            // In production, you would use ALTER TABLE to preserve existing data
            
            // Create Product table
            var sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $ProductTableName ( $Product_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $Product_Column_Name TEXT NOT NULL, $Product_Column_Description TEXT, $Product_Column_Price REAL NOT NULL, " +
                    " $Product_Column_Image TEXT, $Product_Column_Category TEXT NOT NULL, $Product_Column_Available INTEGER NOT NULL, " +
                    " $Product_Column_AdminId INTEGER, FOREIGN KEY($Product_Column_AdminId) REFERENCES $AdminTableName($Admin_Column_ID) )"
            db?.execSQL(sqlCreateStatement)

            // Create Order table
            // Note: PaymentId is nullable and doesn't have FK constraint due to circular dependency
            // Relationship is maintained through Payment.OrderId foreign key
            sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $OrderTableName ( $Order_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $Order_Column_CusId INTEGER NOT NULL, $Order_Column_Date TEXT NOT NULL, $Order_Column_Time TEXT NOT NULL, " +
                    " $Order_Column_Status TEXT NOT NULL, $Order_Column_TotalAmount REAL NOT NULL, " +
                    " $Order_Column_PaymentId INTEGER, FOREIGN KEY($Order_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID) )"
            db?.execSQL(sqlCreateStatement)

            // Create OrderDetails table
            sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $OrderDetailsTableName ( $OrderDetails_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $OrderDetails_Column_OrderId INTEGER NOT NULL, $OrderDetails_Column_ProdId INTEGER NOT NULL, " +
                    " $OrderDetails_Column_Quantity INTEGER NOT NULL, $OrderDetails_Column_UnitPrice REAL NOT NULL, " +
                    " $OrderDetails_Column_Subtotal REAL NOT NULL, " +
                    " FOREIGN KEY($OrderDetails_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID), " +
                    " FOREIGN KEY($OrderDetails_Column_ProdId) REFERENCES $ProductTableName($Product_Column_ID) )"
            db?.execSQL(sqlCreateStatement)

            // Create Payment table
            sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $PaymentTableName ( $Payment_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $Payment_Column_OrderId INTEGER NOT NULL, $Payment_Column_Type TEXT NOT NULL, " +
                    " $Payment_Column_Amount REAL NOT NULL, $Payment_Column_Date TEXT NOT NULL, " +
                    " $Payment_Column_Time TEXT NOT NULL, $Payment_Column_Status TEXT NOT NULL, " +
                    " FOREIGN KEY($Payment_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID) )"
            db?.execSQL(sqlCreateStatement)

            // Create Feedback table
            sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $FeedbackTableName ( $Feedback_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $Feedback_Column_CusId INTEGER NOT NULL, $Feedback_Column_OrderId INTEGER, " +
                    " $Feedback_Column_ProdId INTEGER, $Feedback_Column_Rating INTEGER NOT NULL, " +
                    " $Feedback_Column_Text TEXT, $Feedback_Column_Date TEXT NOT NULL, " +
                    " $Feedback_Column_Time TEXT NOT NULL, " +
                    " FOREIGN KEY($Feedback_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID), " +
                    " FOREIGN KEY($Feedback_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID), " +
                    " FOREIGN KEY($Feedback_Column_ProdId) REFERENCES $ProductTableName($Product_Column_ID) )"
            db?.execSQL(sqlCreateStatement)

            // Create Notification table
            sqlCreateStatement = "CREATE TABLE IF NOT EXISTS $NotificationTableName ( $Notification_Column_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    " $Notification_Column_CusId INTEGER, $Notification_Column_AdminId INTEGER, " +
                    " $Notification_Column_OrderId INTEGER, $Notification_Column_Title TEXT NOT NULL, " +
                    " $Notification_Column_Message TEXT NOT NULL, $Notification_Column_Type TEXT NOT NULL, " +
                    " $Notification_Column_IsRead INTEGER NOT NULL, $Notification_Column_Date TEXT NOT NULL, " +
                    " $Notification_Column_Time TEXT NOT NULL, " +
                    " FOREIGN KEY($Notification_Column_CusId) REFERENCES $CustomerTableName($Customer_Column_ID), " +
                    " FOREIGN KEY($Notification_Column_AdminId) REFERENCES $AdminTableName($Admin_Column_ID), " +
                    " FOREIGN KEY($Notification_Column_OrderId) REFERENCES $OrderTableName($Order_Column_ID) )"
            db?.execSQL(sqlCreateStatement)
        }
        
        // Add future version migrations here
        // if (oldVersion < 3) { ... }
    }
//..........................................................
    // other functions


    

}

