
package billing;
import java.sql.*;
import java.util.*;
import java.text.*;
import billing.ProductItem;
import com.sun.rowset.*; 	
import javax.sql.rowset.*;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

public class billingBean {

    public billingBean() {
    }
    
    public Connection check() throws SQLException
   		{
		return util.DBConnectionManager.getConnectionFromPool();
		}
//////////////////////////----------------------------
public Vector getProductUsingCode(String code) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("SELECT  "
								+"	    a.id,a.`name`,b.`mrp`, "
								+"	ROUND(CASE  "
								+"	            WHEN b.`disc_type` = 1 THEN b.`discount` "
								+"	            WHEN b.`disc_type` = 2 THEN (b.`mrp` * b.`discount`) / 100 "
								+"	            ELSE 0 "
								+"	        END, 2 "
								+"	    ) AS discount_amount,b.id "
								+"	FROM `prod_product` a "
								+"	JOIN `prod_batch` b ON b.`product_id` = a.`id` "
								+"	WHERE a.`code` = ?;");
		pt.setString(1,code);

		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			vec.addElement(rs.getString(4));
			vec.addElement(rs.getString(5));

			rs.close();
			}
		return vec;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
public Vector getProductUsingName(String productName) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("SELECT  "
								+"	    a.id,a.`code`,b.`mrp`, "
								+"	ROUND(CASE  "
								+"	            WHEN b.`disc_type` = 1 THEN b.`discount` "
								+"	            WHEN b.`disc_type` = 2 THEN (b.`mrp` * b.`discount`) / 100 "
								+"	            ELSE 0 "
								+"	        END, 2 "
								+"	    ) AS discount_amount,b.id "
								+"	FROM `prod_product` a "
								+"	JOIN `prod_batch` b ON b.`product_id` = a.`id` "
								+"	WHERE a.name = ?;");
		pt.setString(1,productName);

		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			vec.addElement(rs.getString(4));
			vec.addElement(rs.getString(5));

			rs.close();
			}
		return vec;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
//////////////////////////----------------------------
public Vector getSalesReport(String from,String to,int catId)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.bill_display,c.`qty`,c.`price`,c.`disc`,c.`total`,a.date,a.time,b.user_name,a.id,d.`name`,e.`name`,f.`name`,a.paid,a.balance,a.currentBalance  "
									+"	FROM `prod_bill` a "
									+"	JOIN `users` b ON b.id=a.`uid`  "
									+"	join `prod_bill_details` c on c.bill_id=a.id "
									+"	join `prod_product` d on d.id=c.`prod_id` "
									+"	join `prod_category` e on e.id=d.category_id "
									+"	join `prod_brands` f on f.id=d.brand_id "
									+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? and e.id=?;");	
	
		pt.setString(1,from);
		pt.setString(2,to);	
		pt.setInt(3,catId);	
		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1)); 	// 0 bill_display
		vec1.addElement(rs.getString(2));	//1 qty
		vec1.addElement(rs.getString(3));	//2 price
		vec1.addElement(rs.getString(4));	//3 disc
		vec1.addElement(rs.getString(5));	//4 total
		vec1.addElement(rs.getString(6));	//5 date
		vec1.addElement(rs.getString(7));	//6 time
		vec1.addElement(rs.getString(8));	//7 user
		vec1.addElement(rs.getString(9));	//8 billid
		vec1.addElement(rs.getString(10));	//9 iteam
		vec1.addElement(rs.getString(11));	//10 categ
		vec1.addElement(rs.getString(12));	//11 brand
		vec1.addElement(rs.getString(13));	//12 paid
		vec1.addElement(rs.getString(14));	//13 balance
		vec1.addElement(rs.getString(15));	//14 curBalance
		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
///////////////////////////
public Vector getsalesCashBankReport(String from,String to,int modeId,int typeId,int uid)throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        if(modeId == 0 && uid==0){
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ?  GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            
        }
        else if(modeId == 0 && uid!=0){
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.uid=? GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            pt.setInt(3, uid);
        }
        else if(modeId == 1 && uid==0){
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(1,3)  GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            
        }else if(modeId == 1 && uid!=0){
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(1,3) AND a.uid=? GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            pt.setInt(3, uid);
        } else if(modeId == 2 && typeId==0 && uid==0) {
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE ,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(2,3) GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            
            
           
        }
        else if(modeId == 2 && typeId==0 && uid!=0) {
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE ,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(2,3) AND a.uid=? GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            pt.setInt(3, uid);
            
           
        }
        else if(modeId == 2 && typeId!=0 && uid==0) {
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE ,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(2,3) AND c.paymentType=?  GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            pt.setInt(3, typeId);
            
           
        }
        else if(modeId == 2 && typeId!=0 && uid!=0) {
            pt = con.prepareStatement(
                "SELECT a.bill_display,a.total,a.`prodDisc`+a.`extraDisc` AS discount,a.payable,a.paid,a.date,a.time,b.user_name, " +
                "a.id,CASE WHEN a.paymentMode = 3 THEN CONCAT('CASH & ', d.type) ELSE d.type END AS TYPE ,c.cash,c.bank,a.balance,a.currentBalance,a.cusName " +
                "FROM `prod_bill` a " +
                "JOIN `users` b ON b.id=a.`uid` " +
                "JOIN `prod_bill_payment` c ON c.bill_id=a.id " +
                "JOIN `prod_bill_payment_type` d ON d.id=c.paymentType " +
                "WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND a.paymentMode IN(2,3) AND c.paymentType=? AND a.uid=? GROUP BY c.bill_id"
            );
            pt.setString(1, from);
            pt.setString(2, to);
            pt.setInt(3, typeId);
            pt.setInt(4, uid);
           
        }

        rs = pt.executeQuery();
        while(rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1)); // bill_display
            vec1.addElement(rs.getString(2)); // total
            vec1.addElement(rs.getString(3)); // discount
            vec1.addElement(rs.getString(4)); // payable
            vec1.addElement(rs.getString(5)); // paid
            vec1.addElement(rs.getString(6)); // date
            vec1.addElement(rs.getString(7)); // time
            vec1.addElement(rs.getString(8)); // user_name
            vec1.addElement(rs.getString(9)); // id
            vec1.addElement(rs.getString(10)); // type
            vec1.addElement(rs.getString(11)); // cash
            vec1.addElement(rs.getString(12)); // bank
            vec1.addElement(rs.getString(13)); // Balance
            vec1.addElement(rs.getString(14)); // curBalance
            vec1.addElement(rs.getString(15)); // patient Name
            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}

//////////////////////////
public Vector getSalesReportChart()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT "
									+"	    DATE_FORMAT(`date`, '%d-%m-%Y') AS bill_date, "
									+"	    SUM(payable) AS total_payable "
									+"	FROM prod_bill "
									+"	WHERE DATE >= CURDATE() - INTERVAL 5 DAY "
									+"	GROUP BY DATE(DATE) "
									+"	ORDER BY bill_date DESC;");	
	

		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1));
		vec1.addElement(rs.getString(2));

		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
////////////////////////
public int saveBill(String customerName, double finalDiscount, double payableAmount, double grandTotal,int uid,double priceTotal,double discountTotal) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    int billId = 0;

    try {

        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(true); // IMPORTANT

        java.util.Calendar cal = java.util.Calendar.getInstance();
		int year = cal.get(java.util.Calendar.YEAR) % 100;  // Last 2 digits of the year


        String getLastIdSQL = "SELECT MAX(id) AS maxId FROM prod_bill WHERE YEAR(DATE) = YEAR(CURDATE())";
        ps = con.prepareStatement(getLastIdSQL);
        rs = ps.executeQuery();

        int nextId = 1; // Default if no record
        if (rs.next() && rs.getInt("maxId") != 0) {
            nextId = rs.getInt("maxId") + 1;
        }


        String billNo = year + "-" + nextId;

        // Close previous resources to reuse statement
        rs.close();
        ps.close();


        String sql = "INSERT INTO prod_bill (bill_display, total, extraDisc, payable, paid, uid, DATE, TIME, cusName,prodDisc) " +
                     "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW(), ?,?)";
        ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, billNo);
        ps.setDouble(2, priceTotal);
        ps.setDouble(3, finalDiscount);
        ps.setDouble(4, payableAmount);
        ps.setDouble(5, payableAmount);
        ps.setInt(6, uid);
        ps.setString(7, customerName);
        ps.setDouble(8, discountTotal);

        ps.executeUpdate();
        rs = ps.getGeneratedKeys();
        if (rs.next()) {
            billId = rs.getInt(1);
        }

    } finally {
        if (rs != null) rs.close();
        if (ps != null) ps.close();
        if (con != null) con.close();
    }

    return billId;
}
/////////////////////////





public String saveBillItems(List<ProductItem> items,
                         String customerName, double finalDiscount,
                         double payableAmount, double grandTotal,
                         int uid, double priceTotal, double discountTotal,String customerPhn
                         	,double totalPaid,double cashPaid,double bankPaid,int mode,int type,double balance) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    int billId = 0;
    String billNo = null;
    

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // Start transaction

        // Generate bill number (e.g., 25-123 for year 2025, bill #123)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int year = cal.get(java.util.Calendar.YEAR) % 100;

        String getLastIdSQL = "SELECT MAX(id) AS maxId FROM prod_bill WHERE YEAR(DATE) = YEAR(CURDATE())";
        ps = con.prepareStatement(getLastIdSQL);
        rs = ps.executeQuery();

        int nextId = 1;
        if (rs.next() && rs.getInt("maxId") != 0) {
            nextId = rs.getInt("maxId") + 1;
        }

         billNo = year + "-" + nextId;
        rs.close();
        ps.close();

        
        String sql = "INSERT INTO prod_bill (bill_display, total, extraDisc, payable, paid, uid, DATE, TIME, cusName, prodDisc, cusPhn, paymentMode, paymentType, balance, is_balance,currentBalance) " +
             "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW(), ?, ?, ?, ?, ?, ?, ?,?)";

ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

ps.setString(1, billNo);
ps.setDouble(2, priceTotal);
ps.setDouble(3, finalDiscount);
ps.setDouble(4, payableAmount);
ps.setDouble(5, totalPaid);
ps.setInt(6, uid);
ps.setString(7, customerName);
ps.setDouble(8, discountTotal);
ps.setString(9, customerPhn);
ps.setInt(10, mode);
ps.setInt(11, type);
ps.setDouble(12, balance);

ps.setInt(13, balance > 0 ? 1 : 0);
ps.setDouble(14, balance);

ps.executeUpdate();


        rs = ps.getGeneratedKeys();
        if (rs.next()) {
            billId = rs.getInt(1);
        }
        rs.close();
        ps.close();

        // Insert multiple products into prod_bill_details
        String sqlDetail = "INSERT INTO prod_bill_details (bill_id, prod_id, qty, price, disc, total, gst) VALUES (?, ?, ?, ?, ?, ?, ?)";
        ps = con.prepareStatement(sqlDetail);

        for (ProductItem item : items) {
            ps.setInt(1, billId);
            ps.setInt(2, item.productId);
            ps.setInt(3, item.qty);
            ps.setDouble(4, item.price);
            ps.setDouble(5, item.discount);
            ps.setDouble(6, item.total);
            ps.setInt(7, item.gst);
            ps.addBatch();
        }

        ps.executeBatch(); // Efficient batch insert
        ps.close();
        
        String sqlPayment = "INSERT INTO prod_bill_payment (bill_id, cash, bank, paymentType) VALUES (?, ?, ?, ?)";
        ps = con.prepareStatement(sqlPayment);
        ps.setInt(1, billId);
        ps.setDouble(2, cashPaid);
        ps.setDouble(3, bankPaid);
        ps.setInt(4, type); // UPI, Card, etc.
        ps.executeUpdate();
        ps.close();

        con.commit(); // Commit all inserts

    } catch (Exception e) {
        if (con != null) con.rollback(); // Rollback if error
        throw e;
    } finally {
        if (rs != null) rs.close();
        if (ps != null) ps.close();
        if (con != null) con.close();
    }

    return billNo; // return for reference
    
}



/*public void saveBillItem(int billId, int productId, int qty, double price, double discount, double total) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(true);

        String sql = "INSERT INTO `prod_bill_details` (bill_id, prod_id, qty, price, disc, total) VALUES (?, ?, ?, ?, ?, ?)";
        ps = con.prepareStatement(sql);
        ps.setInt(1, billId);
        ps.setInt(2, productId);
        ps.setInt(3, qty);
        ps.setDouble(4, price);
        ps.setDouble(5, discount);
        ps.setDouble(6, total);

        ps.executeUpdate();
    } finally {
        if (ps != null) ps.close();
        if (con != null) con.close();
    }
}
*/
////////////////////////

/*public void updateStock(int productId, int qty,int uid,int batchId) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // transaction

        pt = con.prepareStatement("UPDATE prod_batch SET stock = stock - ? WHERE product_id = ?");
        pt.setInt(1, qty);
        pt.setInt(2, productId);
        pt.executeUpdate();
        pt.close();

        int lastStockNow = 0;
        pt = con.prepareStatement(
            "SELECT stock_now FROM prod_lifecycle WHERE product_id = ? ORDER BY id DESC LIMIT 1"
        );
        pt.setInt(1, productId);
        rs = pt.executeQuery();
        if (rs.next()) {
            lastStockNow = rs.getInt("stock_now");
        }
        rs.close();
        pt.close();

        int newStockNow = lastStockNow - qty; // increasing lifecycle stock
        pt = con.prepareStatement(
            "INSERT INTO prod_lifecycle (batch_id, stock_out, stock_now, notes,DATE,TIME,product_id,uid) VALUES (?, ?, ?,'WHILE BILLING', NOW(), NOW(),?,?)");
        pt.setInt(1, batchId);
        pt.setInt(2, qty);
        pt.setInt(3, newStockNow);          
        pt.setInt(4, productId);  
        pt.setInt(5, uid); 
        pt.executeUpdate();

        con.commit();
    } catch (Exception e) {
        if (con != null) con.rollback();
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignored) {}
        if (pt != null) try { pt.close(); } catch (Exception ignored) {}
        if (con != null) try { con.close(); } catch (Exception ignored) {}
    }
}*/
public void updateStock(int productId, int qty, int uid, int batchId,int billId) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // Begin transaction

        // STEP 1: Get current stock from prod_batch
        int currentStock = 0;
        pt = con.prepareStatement("SELECT stock FROM prod_batch WHERE product_id = ? AND id = ?");
        pt.setInt(1, productId);
        pt.setInt(2, batchId);
        rs = pt.executeQuery();
        if (rs.next()) {
            currentStock = rs.getInt("stock");
        }
        rs.close();
        pt.close();

        // STEP 2: Get last stock_now from prod_lifecycle
        int lastStockNow = 0;
        pt = con.prepareStatement(
            "SELECT stock_now FROM prod_lifecycle WHERE product_id = ? ORDER BY id DESC LIMIT 1"
        );
        pt.setInt(1, productId);
        rs = pt.executeQuery();
        if (rs.next()) {
            lastStockNow = rs.getInt("stock_now");
        }
        rs.close();
        pt.close();

        // STEP 3: Check if enough stock is available
        if (currentStock >= qty) {
            // Reduce stock in prod_batch
            pt = con.prepareStatement("UPDATE prod_batch SET stock = stock - ? WHERE product_id = ? AND id = ?");
            pt.setInt(1, qty);
            pt.setInt(2, productId);
            pt.setInt(3, batchId);
            pt.executeUpdate();
            pt.close();

            // Insert into prod_lifecycle
            int newStockNow = lastStockNow - qty;
            pt = con.prepareStatement(
                "INSERT INTO prod_lifecycle (batch_id, stock_out, stock_now, notes, DATE, TIME, product_id, uid,bill_id) VALUES (?, ?, ?, 'WHILE BILLING', NOW(), NOW(), ?, ?,?)"
            );
            pt.setInt(1, batchId);
            pt.setInt(2, qty);
            pt.setInt(3, newStockNow);
            pt.setInt(4, productId);
            pt.setInt(5, uid);
            pt.setInt(6, billId);
            pt.executeUpdate();
            pt.close();

        } 

        con.commit(); // Commit if everything is OK
    } catch (Exception e) {
        if (con != null) con.rollback(); // Rollback on error
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignored) {}
        if (pt != null) try { pt.close(); } catch (Exception ignored) {}
        if (con != null) try { con.close(); } catch (Exception ignored) {}
    }
}

public Vector getStockAdj(String from, String to, int productId) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT b.name,a.`stock_in`,a.`stock_out`,a.`stock_now`,a.`notes`,")
           .append("CONCAT(DATE_FORMAT(a.date, '%d-%m-%Y'),'/',a.time) AS DATETIME,")
           .append("c.user_name,a.stockAdjType ")
           .append("FROM prod_lifecycle a ")
           .append("JOIN prod_product b ON a.`product_id`=b.`id` ")
           .append("JOIN users c ON c.id=a.uid ")
           .append("WHERE a.date BETWEEN ? AND ? ");

        if (productId != 0) {
            sql.append("AND a.product_id = ? ");
        }

        sql.append("ORDER BY a.id");

        pt = con.prepareStatement(sql.toString());
        pt.setString(1, from);
        pt.setString(2, to);

        if (productId != 0) {
            pt.setInt(3, productId);
        }

        rs = pt.executeQuery();
        while (rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1));
            vec1.addElement(rs.getString(2));
            vec1.addElement(rs.getString(3));
            vec1.addElement(rs.getString(4));
            vec1.addElement(rs.getString(5));
            vec1.addElement(rs.getString(6));
            vec1.addElement(rs.getString(7));
            vec1.addElement(rs.getString(8));
            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}

public Vector getBillDetails(int billId) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "SELECT bd.id, bd.bill_id, bd.prod_id, p.name AS product_name, " +
                     "bd.qty, bd.price, bd.disc, bd.total " +
                     "FROM prod_bill_details bd " +
                     "JOIN prod_product p ON bd.prod_id = p.id " +
                     "WHERE bd.bill_id = ?";
        
        ps = con.prepareStatement(sql);
        ps.setInt(1, billId);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getInt("id"));           // 0
            row.addElement(rs.getInt("bill_id"));      // 1
            row.addElement(rs.getInt("prod_id"));      // 2
            row.addElement(rs.getString("product_name")); // 3
            row.addElement(rs.getInt("qty"));          // 4
            row.addElement(rs.getDouble("price"));     // 5
            row.addElement(rs.getDouble("disc"));      // 6
            row.addElement(rs.getDouble("total"));     // 7
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public Vector getExtraDisc(int billId) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		
		Vector vec1	= new Vector();
		pt = con.prepareStatement("SELECT a.total,a.prodDisc,a.extraDisc,a.payable,a.paid,b.`cash`,b.`bank`,a.balance,a.currentBalance FROM `prod_bill` a,`prod_bill_payment` b WHERE a.id=b.bill_id AND a.id=?;");
		pt.setInt(1,billId);
		rs = pt.executeQuery();
		if (rs.next()) {
		    vec1.addElement(rs.getDouble(1));
		    vec1.addElement(rs.getDouble(2));
		    vec1.addElement(rs.getDouble(3));
		    vec1.addElement(rs.getDouble(4));
		    vec1.addElement(rs.getDouble(5));
		    vec1.addElement(rs.getDouble(6));
		    vec1.addElement(rs.getDouble(7));
		    vec1.addElement(rs.getDouble(8));
		    vec1.addElement(rs.getDouble(9));
		}
		return vec1;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}

		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}

		if(con!= null)
			{
			try{con.close();}catch(Exception e){}
			con = null;
			}
		}
	}
public Vector getBillDetailsUsingNo(String bill) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "SELECT c.`name`,b.`qty`,b.`price`,b.`disc`,b.`total` FROM `prod_bill` a "
					+"	JOIN `prod_bill_details` b ON b.`bill_id`=a.`id` "
					+"	JOIN `prod_product` c ON c.id=b.`prod_id` "
					+"	WHERE a.`bill_display`=?;";
        
        ps = con.prepareStatement(sql);
        ps.setString(1, bill);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));           	
            row.addElement(rs.getString(2));      	
            row.addElement(rs.getString(3));     	
            row.addElement(rs.getString(4)); 
            row.addElement(rs.getString(5));	
           
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public double getExtraDisc(String bill)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  double disc  = 0;

		      pt = con.prepareStatement("SELECT extraDisc FROM `prod_bill` WHERE bill_display=?;");
		      pt.setString(1,bill);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	disc  = rs.getInt(1);

		      return disc;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
  public double getSalesByCategory(int categoryId, String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("select sum(c.qty*c.price) "
					+"		FROM `prod_bill` a   "
					+"		JOIN `prod_bill_details` c ON c.bill_id=a.id "
					+"		JOIN `prod_product` d ON d.id=c.`prod_id` "
					+"		JOIN `prod_category` e ON e.id=d.category_id "
					+"		WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? AND e.id=?;");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		pt.setInt(3,categoryId);
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
	public double getSalesCashTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(b.cash) "
								+"	FROM `prod_bill` a   "
								+"	JOIN`prod_bill_payment` b ON b.bill_id=a.id "
								+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ?  AND ? ");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
	public double getSalesBankTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(b.bank) "
								+"	FROM `prod_bill` a   "
								+"	JOIN`prod_bill_payment` b ON b.bill_id=a.id "
								+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ?  AND ?");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
	public double getSalesBalanceTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(a.balance) "
								+"	FROM `prod_bill` a   "
								+"	JOIN`prod_bill_payment` b ON b.bill_id=a.id "
								+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ?  AND ?");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
public Vector getBillsForPrint()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT id, bill_display, total, paid, DATE, TIME, cusName FROM `prod_bill` WHERE is_cancelled = 0 AND DATE = CURDATE() ORDER BY id DESC;");	
	

		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1));
		vec1.addElement(rs.getString(2));
		vec1.addElement(rs.getString(3));
		vec1.addElement(rs.getString(4));
		vec1.addElement(rs.getString(5));
		vec1.addElement(rs.getString(6));
		vec1.addElement(rs.getString(7));

		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
public Vector getDueBills()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.cusName,a.cusPhn,a.payable,a.paid,a.balance,a.date,a.time,b.user_name,a.bill_display,a.id,a.currentBalance FROM `prod_bill` a,users b WHERE a.`uid`=b.id AND a.currentBalance>0;");	
	

		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1));
		vec1.addElement(rs.getString(2));
		vec1.addElement(rs.getString(3));
		vec1.addElement(rs.getString(4));
		vec1.addElement(rs.getString(5));
		vec1.addElement(rs.getString(6));
		vec1.addElement(rs.getString(7));
		vec1.addElement(rs.getString(8));
		vec1.addElement(rs.getString(9));
		vec1.addElement(rs.getString(10));
		vec1.addElement(rs.getString(11));
		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
public Vector getBillAmount(int id) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector row = new Vector();

    try {
        con = util.DBConnectionManager.getConnectionFromPool();

        String sql =
            "SELECT a.payable, a.paid, a.currentBalance " +
            "FROM prod_bill a WHERE id = ?";

        ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        rs = ps.executeQuery();

        if (rs.next()) {            // only one record expected
            row.addElement(rs.getString(1));
            row.addElement(rs.getString(2));
            row.addElement(rs.getString(3));
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignore) {}
        if (ps != null) try { ps.close(); } catch (Exception ignore) {}
        if (con != null) try { con.close(); } catch (Exception ignore) {}
    }

    return row;
}
public void saveDuePayment(int billId,
                           double payNow,
                           int mode,
                           int bankOption,
                           int uid) throws Exception {
    Connection con = null;
    PreparedStatement insertPS = null;
    PreparedStatement updatePS = null;
    PreparedStatement selectPS = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false);  // transaction

        String selectSql = "SELECT paid, currentBalance FROM prod_bill WHERE id = ?";
        selectPS = con.prepareStatement(selectSql);
        selectPS.setInt(1, billId);
        rs = selectPS.executeQuery();

        double currentPaid = 0;
        double currentBalances = 0;
        if (rs.next()) {
            currentPaid = rs.getDouble("paid");
            currentBalances = rs.getDouble("currentBalance");
        } else {
            throw new Exception("Bill not found: " + billId);
        }

        double newPaid = currentPaid + payNow;
        double newBalance = currentBalances - payNow;
        if (newBalance < 0) newBalance = 0;

        String insertSql = "INSERT INTO prod_bill_due_collection "
                + "(bill_id, balance, paid, finalBalance, mode, bankOption, uid, collectDate, collectTime, date, time) "
                + "VALUES (?,?,?,?,?,?,?,CURRENT_DATE(),CURRENT_TIME(),CURRENT_DATE(),CURRENT_TIME())";
        insertPS = con.prepareStatement(insertSql);
        insertPS.setInt(1, billId);
        insertPS.setDouble(2, currentBalances);
        insertPS.setDouble(3, payNow);
        insertPS.setDouble(4, newBalance);
        insertPS.setInt(5, mode);
        insertPS.setInt(6, bankOption);
        insertPS.setInt(7,  uid ); 
        insertPS.executeUpdate();

        String updateSql = "UPDATE prod_bill SET  currentBalance = ? WHERE id = ?";
        updatePS = con.prepareStatement(updateSql);
        //updatePS.setDouble(1, newPaid);
        updatePS.setDouble(1, newBalance);
        updatePS.setInt(2, billId);
        updatePS.executeUpdate();

        con.commit();
    } catch (Exception e) {
        if (con != null) try { con.rollback(); } catch (Exception ignore) {}
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignore) {}
        if (selectPS != null) try { selectPS.close(); } catch (Exception ignore) {}
        if (insertPS != null) try { insertPS.close(); } catch (Exception ignore) {}
        if (updatePS != null) try { updatePS.close(); } catch (Exception ignore) {}
        if (con != null) try { con.close(); } catch (Exception ignore) {}
    }
}
public Vector getDuePaidList(int id) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "SELECT b.`cusName`,a.`balance`,a.`paid`,a.`finalBalance`,CASE WHEN a.mode=1 THEN 'Cash' ELSE 'Bank' END AS MODE, "
					+"	CASE WHEN a.bankOption=0 THEN '-' WHEN a.bankOption=1 THEN 'UPI' WHEN a.bankOption=2 THEN 'DEBIT CARD' WHEN a.bankOption=3 THEN 'CREDIT CARD' "
					+"	WHEN a.bankOption=4 THEN 'NEFT' WHEN a.bankOption=5 THEN 'WALLET' END AS bank,a.date,a.time,c.user_name   "
					+"	FROM `prod_bill_due_collection` a,`prod_bill` b,`users` c WHERE a.`bill_id`=b.id AND a.`uid`=c.`id` AND a.`bill_id`=?;";
        
        ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));           	
            row.addElement(rs.getString(2));      	
            row.addElement(rs.getString(3));     	
            row.addElement(rs.getString(4)); 
            row.addElement(rs.getString(5));
            row.addElement(rs.getString(6)); 
            row.addElement(rs.getString(7));
            row.addElement(rs.getString(8)); 
            row.addElement(rs.getString(9));	
           
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public Vector getDuePaidList(String from, String to, int uid) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();

    try {
        con = util.DBConnectionManager.getConnectionFromPool();

        // Base query
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT b.cusName, a.balance, ");
        sql.append("CASE WHEN a.mode = 1 THEN a.paid ELSE '0' END AS cashPaid, ");
        sql.append("CASE WHEN a.mode = 2 THEN a.paid ELSE '0' END AS bankPaid, ");
        sql.append("CASE WHEN a.mode = 1 THEN 'Cash' ELSE 'Bank' END AS mode, ");
        sql.append("CASE ");
        sql.append(" WHEN a.bankOption = 0 THEN '-' ");
        sql.append(" WHEN a.bankOption = 1 THEN 'UPI' ");
        sql.append(" WHEN a.bankOption = 2 THEN 'DEBIT CARD' ");
        sql.append(" WHEN a.bankOption = 3 THEN 'CREDIT CARD' ");
        sql.append(" WHEN a.bankOption = 4 THEN 'NEFT' ");
        sql.append(" WHEN a.bankOption = 5 THEN 'WALLET' ");
        sql.append("END AS bank, ");
        sql.append("a.date, a.time, c.user_name, b.bill_display, b.id ");
        sql.append("FROM prod_bill_due_collection a ");
        sql.append("JOIN prod_bill b ON a.bill_id = b.id ");
        sql.append("JOIN users c ON a.uid = c.id ");
        sql.append("WHERE a.date BETWEEN ? AND ? ");

        if (uid != 0) {
            sql.append("AND a.uid = ? ");
        }

        ps = con.prepareStatement(sql.toString());
        ps.setString(1, from);
        ps.setString(2, to);

        if (uid != 0) {
            ps.setInt(3, uid);
        }

        rs = ps.executeQuery();

        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));   // cusName
            row.addElement(rs.getString(2));   // balance
            row.addElement(rs.getString(3));   // cashPaid
            row.addElement(rs.getString(4));   // bankPaid
            row.addElement(rs.getString(5));   // mode
            row.addElement(rs.getString(6));   // bank
            row.addElement(rs.getString(7));   // date
            row.addElement(rs.getString(8));   // time
            row.addElement(rs.getString(9));   // user_name
            row.addElement(rs.getString(10));  // bill_display
            row.addElement(rs.getString(11));  // id

            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignore) {}
        if (ps != null) try { ps.close(); } catch (Exception ignore) {}
        if (con != null) try { con.close(); } catch (Exception ignore) {}
    }

    return vec;
}
public double getDueCashTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(CASE WHEN a.mode=1 THEN a.paid END) AS cashPaid FROM `prod_bill_due_collection` a WHERE a.date BETWEEN ? AND ?;");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
public double getDueBankTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(CASE WHEN a.mode=2 THEN a.paid END) AS bankPaid FROM `prod_bill_due_collection` a WHERE a.date BETWEEN ? AND ?;");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
public void cancelBill(int billId, String cancelReason, int uid) throws Exception {
    Connection con = null;
    PreparedStatement psUpdate = null;
    PreparedStatement psInsert = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false);   // start transaction

        String updateSql = "UPDATE prod_bill SET is_cancelled = 1 WHERE id = ?";
        psUpdate = con.prepareStatement(updateSql);
        psUpdate.setInt(1, billId);
        int rows = psUpdate.executeUpdate();
        System.out.println("Rows affected in prod_bill: " + rows);

        String insertSql =
            "INSERT INTO prod_bill_cancel (bill_id, reason, date, time, uid) " +
            "VALUES (?, ?, CURDATE(), CURTIME(), ?)";
        psInsert = con.prepareStatement(insertSql);
        psInsert.setInt(1, billId);
        psInsert.setString(2, cancelReason);
        psInsert.setInt(3, uid);
        psInsert.executeUpdate();

        con.commit();               // commit both operations
        System.out.println("Bill cancelled and reason saved.");
    } catch (Exception e) {
        if (con != null) {
            try {
                con.rollback();
                System.out.println("Transaction rolled back due to error.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        throw e;                    // rethrow to caller
    } finally {
        if (psInsert != null) try { psInsert.close(); } catch (Exception e) {}
        if (psUpdate != null) try { psUpdate.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}

public void updateStockAfterCancel(int prodId, int qty, int uid) throws Exception {
    Connection con = null;
    PreparedStatement psUpdate = null;
    PreparedStatement psInsert = null;
    PreparedStatement psGetBatch = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false);

        String getBatchSql = "SELECT id, stock FROM prod_batch WHERE product_id = ? LIMIT 1";
        psGetBatch = con.prepareStatement(getBatchSql);
        psGetBatch.setInt(1, prodId);
        rs = psGetBatch.executeQuery();

        if (!rs.next()) {
            throw new Exception("No batch found for product id: " + prodId);
        }

        int batchId = rs.getInt("id");
        int currentStock = rs.getInt("stock");
        int newStock = currentStock + qty;

        String updateSql = "UPDATE prod_batch SET stock = ? WHERE id = ?";
        psUpdate = con.prepareStatement(updateSql);
        psUpdate.setInt(1, newStock);
        psUpdate.setInt(2, batchId);
        psUpdate.executeUpdate();

        String insertSql = "INSERT INTO prod_lifecycle " +
                "(batch_id, product_id, stock_in, stock_out, stock_now, notes, date, time, uid, stock_type, stockAdjType) " +
                "VALUES (?, ?, ?, 0, ?, ?, CURDATE(), CURTIME(), ?, 1, 1)";
        psInsert = con.prepareStatement(insertSql);
        psInsert.setInt(1, batchId);
        psInsert.setInt(2, prodId);
        psInsert.setInt(3, qty);          // stock_in
        psInsert.setInt(4, newStock);     // stock_now
        psInsert.setString(5, "Cancel bill - returned to stock");
        psInsert.setInt(6, uid);
        psInsert.executeUpdate();

        con.commit();
        System.out.println("Stock updated for product " + prodId + ", qty restored: " + qty);
    } catch (Exception e) {
        if (con != null) {
            try { con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
        }
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (psInsert != null) try { psInsert.close(); } catch (Exception e) {}
        if (psUpdate != null) try { psUpdate.close(); } catch (Exception e) {}
        if (psGetBatch != null) try { psGetBatch.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
 public int getBillId(String no)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int billId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_bill WHERE bill_display = ?");
		      pt.setString(1,no);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	billId  = rs.getInt(1);

		      return billId;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
public int getStatus(int billId,int prodId)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int status  = 0;

		      pt = con.prepareStatement("SELECT CASE WHEN is_zero_stock_bill=1 THEN 1 ELSE 0 END AS STATUS FROM `prod_lifecycle` WHERE bill_id=? AND product_id=? AND is_zero_stock_bill=1;");
		      pt.setInt(1,billId);
		      pt.setInt(2,prodId);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	status  = rs.getInt(1);

		      return status;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
 public int getProductGST(int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int status  = 0;

		      pt = con.prepareStatement("SELECT gst FROM `prod_product` WHERE id=?");
		      pt.setInt(1,id);
		      
		      rs = pt.executeQuery();
		      if(rs.next())
		      	status  = rs.getInt(1);

		      return status;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
public Vector getSalesGSTReport(String from, String to) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "SELECT b.bill_display AS invoice_no,b.cusName AS customer_name,b.date AS invoice_date,p.name AS item_description,(bd.price * bd.qty) / (1 + p.gst / 100) AS taxable_amount, "
				+"	p.gst AS gst_rate,(bd.price * bd.qty) - ((bd.price * bd.qty) / (1 + p.gst / 100)) AS gst_amount, bd.price * bd.qty AS sale_amount, "
				+"	(bd.price * bd.qty) + ((bd.price * bd.qty) * p.gst / 100) AS total "
				+"	FROM prod_bill b JOIN prod_bill_details bd ON b.id = bd.bill_id JOIN  prod_product p ON bd.prod_id = p.id "
				+"	WHERE b.date BETWEEN ? AND ? AND b.is_cancelled = 0  ORDER BY b.date DESC, b.bill_display;";
        
        ps = con.prepareStatement(sql);
        ps.setString(1, from);
        ps.setString(2, to);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));           	
            row.addElement(rs.getString(2));      	
            row.addElement(rs.getString(3));     	
            row.addElement(rs.getString(4)); 
            row.addElement(rs.getString(5));
            row.addElement(rs.getString(6)); 
            row.addElement(rs.getString(7));
            row.addElement(rs.getString(8)); 
            row.addElement(rs.getString(9));	
           
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public Vector getCancelBill(String from, String to) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "SELECT b.`bill_display`,b.`payable`,b.`paid`,a.`reason`,a.`date`,a.`time`,c.user_name,b.id FROM `prod_bill_cancel` a,`prod_bill` b,users c WHERE a.`bill_id`=b.`id` AND a.`uid`=c.id AND a.`date` BETWEEN ? AND ? ;";
        
        ps = con.prepareStatement(sql);
        ps.setString(1, from);
        ps.setString(2, to);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));           	
            row.addElement(rs.getString(2));      	
            row.addElement(rs.getString(3));     	
            row.addElement(rs.getString(4)); 
            row.addElement(rs.getString(5));
            row.addElement(rs.getString(6)); 
            row.addElement(rs.getString(7)); 
            row.addElement(rs.getString(8)); 
	
           
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public Vector getSalesReportByBrand(String from,String to,int brand)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.bill_display,c.`qty`,c.`price`,c.`disc`,c.`total`,a.date,a.time,b.user_name,a.id,d.`name`,e.`name`,f.`name`,a.paid,a.balance,a.currentBalance  "
									+"	FROM `prod_bill` a "
									+"	JOIN `users` b ON b.id=a.`uid`  "
									+"	join `prod_bill_details` c on c.bill_id=a.id "
									+"	join `prod_product` d on d.id=c.`prod_id` "
									+"	join `prod_category` e on e.id=d.category_id "
									+"	join `prod_brands` f on f.id=d.brand_id "
									+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? and f.id=?;");	
	
		pt.setString(1,from);
		pt.setString(2,to);	
		pt.setInt(3,brand);	
		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1)); 	// 0 bill_display
		vec1.addElement(rs.getString(2));	//1 qty
		vec1.addElement(rs.getString(3));	//2 price
		vec1.addElement(rs.getString(4));	//3 disc
		vec1.addElement(rs.getString(5));	//4 total
		vec1.addElement(rs.getString(6));	//5 date
		vec1.addElement(rs.getString(7));	//6 time
		vec1.addElement(rs.getString(8));	//7 user
		vec1.addElement(rs.getString(9));	//8 billid
		vec1.addElement(rs.getString(10));	//9 iteam
		vec1.addElement(rs.getString(11));	//10 categ
		vec1.addElement(rs.getString(12));	//11 brand
		vec1.addElement(rs.getString(13));	//12 paid
		vec1.addElement(rs.getString(14));	//13 balance
		vec1.addElement(rs.getString(15));	//14 curBalance
		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
public Vector getDueSupplierBills(int supId) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        String sql = "SELECT a.id,a.`invno`,a.`invdate`,a.`total`,a.`paid`,a.`balance`,"
                   + "CONCAT(a.`ent_date`,'/',a.`ent_time`),b.user_name,c.name "
                   + "FROM `prod_purchase` a "
                   + "JOIN users b ON a.`ent_uid`=b.id "
                   + "JOIN `prod_supplier` c ON a.`deal_id`=c.id "
                   + "WHERE a.`is_cancelled`=0 AND a.`balance`>0";

        if (supId > 0) {
            sql += " AND a.deal_id=?";
            pt = con.prepareStatement(sql);
            pt.setInt(1, supId);
        } else {
            pt = con.prepareStatement(sql);
        }

        rs = pt.executeQuery();
        while (rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1));
            vec1.addElement(rs.getString(2));
            vec1.addElement(rs.getString(3));
            vec1.addElement(rs.getString(4));
            vec1.addElement(rs.getString(5));
            vec1.addElement(rs.getString(6));
            vec1.addElement(rs.getString(7));
            vec1.addElement(rs.getString(8));
            vec1.addElement(rs.getString(9));
            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
public Vector getSupplierBillAmount(int id) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector row = new Vector();

    try {
        con = util.DBConnectionManager.getConnectionFromPool();

        String sql =
            "SELECT a.total, a.paid, a.balance FROM `prod_purchase` a WHERE id = ?";

        ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        rs = ps.executeQuery();

        if (rs.next()) {            // only one record expected
            row.addElement(rs.getString(1));
            row.addElement(rs.getString(2));
            row.addElement(rs.getString(3));
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception ignore) {}
        if (ps != null) try { ps.close(); } catch (Exception ignore) {}
        if (con != null) try { con.close(); } catch (Exception ignore) {}
    }

    return row;
}
public void saveSupplierDuePayment(int billId, double payNow, int mode, int bankOption,
                                   int uid, int supId, double balance) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // start transaction

        // 1. Update prod_purchase
        pt = con.prepareStatement(
            "UPDATE prod_purchase " +
            "SET paid = paid + ?, balance = balance - ? " +
            "WHERE id = ?"
        );
        pt.setDouble(1, payNow);
        pt.setDouble(2, payNow);
        pt.setInt(3, billId);
        pt.executeUpdate();
        pt.close();

        // 2. Update prod_purchase_supplier_payment
        pt = con.prepareStatement(
            "UPDATE prod_purchase_supplier_payment " +
            "SET paid = paid + ?, balance = balance - ? " +
            "WHERE prid = ?"
        );
        pt.setDouble(1, payNow);
        pt.setDouble(2, payNow);
        pt.setInt(3, billId);
        pt.executeUpdate();
        pt.close();

        // 3. Insert into prod_purchase_supplier_payment_details
        pt = con.prepareStatement(
            "INSERT INTO prod_purchase_supplier_payment_details " +
            "(supPayId, payable, paid, balance, pay_type, uid, notes,date,time) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?,now(),now())"
        );

        pt.setInt(1, billId);            // supPayId
        pt.setDouble(2, balance);        // original balance passed
        pt.setDouble(3, payNow);         // this payment
        pt.setDouble(4, balance - payNow); // new balance
        pt.setInt(5, mode);              // payment type
        pt.setInt(6, uid);               // user id
        pt.setString(7, "pending payment"); // notes
        pt.executeUpdate();

        con.commit(); // commit all 3 steps
    } catch (Exception e) {
        if (con != null) {
            try { con.rollback(); } catch (SQLException ex) { }
        }
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
public Vector getDueSupplierPaidList(int id) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        String sql = "SELECT c.`invno`,d.`name`,a.`payable`,a.`paid`,a.`balance`,CASE WHEN a.pay_type=1 THEN 'CASH' ELSE 'BANK' END,b.user_name,a.date,a.time FROM `prod_purchase_supplier_payment_details` a,users b,`prod_purchase` c,`prod_supplier` d " 
				+" WHERE a.`uid`=b.id AND c.id=a.`supPayId` AND d.id=c.`deal_id` AND a.`supPayId`=?;";

        
            pt = con.prepareStatement(sql);
            pt.setInt(1, id);
       

        rs = pt.executeQuery();
        while (rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1));
            vec1.addElement(rs.getString(2));
            vec1.addElement(rs.getString(3));
            vec1.addElement(rs.getString(4));
            vec1.addElement(rs.getString(5));
            vec1.addElement(rs.getString(6));
            vec1.addElement(rs.getString(7));
            vec1.addElement(rs.getString(8));
            vec1.addElement(rs.getString(9));
            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
public double getPaidTotal(String bill)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  double disc  = 0;

		      pt = con.prepareStatement("SELECT paid FROM `prod_bill` WHERE bill_display=?;");
		      pt.setString(1,bill);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	disc  = rs.getInt(1);

		      return disc;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
public double getbalanceTotal(String bill)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  double disc  = 0;

		      pt = con.prepareStatement("SELECT balance FROM `prod_bill` WHERE bill_display=?;");
		      pt.setString(1,bill);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	disc  = rs.getInt(1);

		      return disc;
			}
		finally
			{
				if (rs != null)
					{
					try	 { rs.close(); } catch (SQLException e) { ; }
					rs = null;
					}
				if (pt != null)
					{
					try	 { pt.close(); } catch (SQLException e) { ; }
					pt = null;
					}
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
			}
}
public String getBillDate(String bill)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("SELECT CONCAT(DATE_FORMAT(date, '%d-%m-%Y'), ' ', TIME_FORMAT(time, '%H:%i:%s')) AS bill_datetime FROM `prod_bill` WHERE bill_display=?;");
	pt.setString(1,bill);
	rs=pt.executeQuery();
	if(rs.next())
		{
		return rs.getString(1);
		}
	return null;
	}
finally
	{
	if (pt != null)
		{
		try	 { pt.close(); } catch (SQLException e) { ; }
		pt = null;
		}
		
	if (rs != null)
		{
		try	 { rs.close(); } catch (SQLException e) { ; }
		rs = null;
		}
		    		
	if(con!= null)			
		{
		try{con.close();}catch(Exception e){}
		con = null;	
		}
	}
	}
public Vector getDueCollection(String from, String to) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        
        String sql = "select b.`bill_display`,b.`cusName`,a.`balance`,a.`paid`,a.`finalBalance` "
				+"	,case when a.mode=1 then 'CASH' else 'BANK'end as mode,c.user_name,DATE_FORMAT(a.collectDate, '%d-%m-%Y') AS bill_date,a.collectTime from `prod_bill_due_collection` a,`prod_bill` b,users c where b.id=a.`bill_id` "
				+"	and c.id=a.uid and a.collectDate between ? and ?;";
        
        ps = con.prepareStatement(sql);
        ps.setString(1, from);
        ps.setString(2, to);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            Vector row = new Vector();
            row.addElement(rs.getString(1));           	
            row.addElement(rs.getString(2));      	
            row.addElement(rs.getString(3));     	
            row.addElement(rs.getString(4)); 
            row.addElement(rs.getString(5));
            row.addElement(rs.getString(6)); 
            row.addElement(rs.getString(7)); 
            row.addElement(rs.getString(8)); 
            row.addElement(rs.getString(9)); 
	
           
            vec.add(row);
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return vec;
}
public double getSalesDiscountTotal( String fromDate, String toDate)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		double totalSales	= 0;
		
		pt = con.prepareStatement("SELECT SUM(a.extraDisc+a.prodDisc) "
								+"	FROM `prod_bill` a   "
								+"	JOIN`prod_bill_payment` b ON b.bill_id=a.id "
								+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ?  AND ?");
		pt.setString(1, fromDate);
		pt.setString(2, toDate);
		
		rs = pt.executeQuery();
		if(rs.next())
			totalSales	= rs.getDouble(1);
		
		return totalSales;
		}
	finally
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
	}
public Vector getSalesReportByItem(String from,String to,int item)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.bill_display,c.`qty`,c.`price`,c.`disc`,c.`total`,a.date,a.time,b.user_name,a.id,d.`name`,e.`name`,f.`name`,a.paid,a.balance,a.currentBalance  "
									+"	FROM `prod_bill` a "
									+"	JOIN `users` b ON b.id=a.`uid`  "
									+"	join `prod_bill_details` c on c.bill_id=a.id "
									+"	join `prod_product` d on d.id=c.`prod_id` "
									+"	join `prod_category` e on e.id=d.category_id "
									+"	join `prod_brands` f on f.id=d.brand_id "
									+"	WHERE a.is_cancelled=0 AND a.date BETWEEN ? AND ? and d.id=?;");	
	
		pt.setString(1,from);
		pt.setString(2,to);	
		pt.setInt(3,item);	
		rs = pt.executeQuery();
	while(rs.next())
		{	
		Vector vec1		= new Vector();
		vec1.addElement(rs.getString(1)); 	// 0 bill_display
		vec1.addElement(rs.getString(2));	//1 qty
		vec1.addElement(rs.getString(3));	//2 price
		vec1.addElement(rs.getString(4));	//3 disc
		vec1.addElement(rs.getString(5));	//4 total
		vec1.addElement(rs.getString(6));	//5 date
		vec1.addElement(rs.getString(7));	//6 time
		vec1.addElement(rs.getString(8));	//7 user
		vec1.addElement(rs.getString(9));	//8 billid
		vec1.addElement(rs.getString(10));	//9 iteam
		vec1.addElement(rs.getString(11));	//10 categ
		vec1.addElement(rs.getString(12));	//11 brand
		vec1.addElement(rs.getString(13));	//12 paid
		vec1.addElement(rs.getString(14));	//13 balance
		vec1.addElement(rs.getString(15));	//14 curBalance
		vec.addElement(vec1);
		}
	return vec;
	 }
 	finally 
		{
		if (rs != null)
			{
      		try	 { rs.close(); } catch (SQLException e) { ; }
      		rs = null;
			}
			
		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}
		    		
		if(con!= null)			
			{
			try{con.close();}catch(Exception e){}
			con = null;	
			}
		}
}
public String getNumPaid(double amount) {
        long rupees = (long) amount;
        int paise = (int) Math.round((amount - rupees) * 100);

        String words = convertNumberToWords(rupees) + " Rupees";
        if (paise > 0) {
            words += " and " + convertNumberToWords(paise) + " Paise";
        }
        words += " Only";

        return words;
    }

    // Helper method for integer numbers
    private String convertNumberToWords(long n) {
        String[] units = { "", "One", "Two", "Three", "Four", "Five",
                "Six", "Seven", "Eight", "Nine", "Ten",
                "Eleven", "Twelve", "Thirteen", "Fourteen",
                "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen" };

        String[] tens = { "", "", "Twenty", "Thirty", "Forty", "Fifty",
                "Sixty", "Seventy", "Eighty", "Ninety" };

        if (n < 20) return units[(int)n];
        if (n < 100) return tens[(int)n / 10] + ((n % 10 != 0) ? " " + units[(int)(n % 10)] : "");
        if (n < 1000) return units[(int)(n / 100)] + " Hundred" + ((n % 100 != 0) ? " " + convertNumberToWords(n % 100) : "");
        if (n < 100000) return convertNumberToWords(n / 1000) + " Thousand" + ((n % 1000 != 0) ? " " + convertNumberToWords(n % 1000) : "");
        if (n < 10000000) return convertNumberToWords(n / 100000) + " Lakh" + ((n % 100000 != 0) ? " " + convertNumberToWords(n % 100000) : "");
        return convertNumberToWords(n / 10000000) + " Crore" + ((n % 10000000 != 0) ? " " + convertNumberToWords(n % 10000000) : "");
    }
   public String getCusName(String bill)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("SELECT cusName FROM `prod_bill` WHERE bill_display=?;");
	pt.setString(1,bill);
	rs=pt.executeQuery();
	if(rs.next())
		{
		return rs.getString(1);
		}
	return null;
	}
finally
	{
	if (pt != null)
		{
		try	 { pt.close(); } catch (SQLException e) { ; }
		pt = null;
		}
		
	if (rs != null)
		{
		try	 { rs.close(); } catch (SQLException e) { ; }
		rs = null;
		}
		    		
	if(con!= null)			
		{
		try{con.close();}catch(Exception e){}
		con = null;	
		}
	}
	}

  
//////////////////////////---------------------------
}