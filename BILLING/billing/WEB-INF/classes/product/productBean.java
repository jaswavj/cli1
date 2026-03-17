
package product;
import java.sql.*;
import java.util.*;
import java.text.*;

import com.sun.rowset.*; 	
import javax.sql.rowset.*;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

public class productBean {

    public productBean() {
    }
    
    public Connection check() throws SQLException
   		{
		return util.DBConnectionManager.getConnectionFromPool();
		}
//////////////////////////----------------------------
public int checkTheCateNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_category WHERE name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
public void AddCategory(String catName) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // IMPORTANT

        String sql = "INSERT INTO prod_category(NAME, date, time) VALUES (?, NOW(), NOW())";
        pt = con.prepareStatement(sql);
        pt.setString(1, catName);

        int rows = pt.executeUpdate();
        if (rows > 0) {
            System.out.println("Category inserted successfully.");
        } else {
            System.out.println("No rows inserted.");
        }

        con.commit();
    } catch (Exception e) {
        if (con != null) {
            con.rollback();
        }
        System.err.println("Error inserting category: " + e.getMessage());
        throw e; // Rethrow so caller knows
    } finally {
        if (pt != null) try { pt.close(); } catch (SQLException e) { }
        if (con != null) try { con.close(); } catch (Exception e) { }
    }
}

//////////////////////////----------------------------
public Vector getCategoryName() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT NAME,id FROM prod_category WHERE is_active = 1");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			

		major.addElement(vec);

		}
		return major;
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
////////////////////////////------------------------
public void editCategory(int id,String name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("update prod_category set name=? where id=?");
		pt.setString(1,name);
		pt.setInt(2,id);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public void editSupplier(int id,String name,String supPhn,String supDesc)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("update prod_supplier set name=?,phone_number=?,description=? where id=?");
		pt.setString(1,name);
		pt.setString(2,supPhn);
		pt.setString(3,supDesc);
		pt.setInt(4,id);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
//////////////////////////--------------------------
public void blockCategory(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		pt=con.prepareStatement("update prod_category set is_active=0 where id=? ");
		pt.setInt(1,id);
		pt.executeUpdate();
		con.commit();
	}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public void blockSupplier(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		pt=con.prepareStatement("update prod_supplier set is_active=0 where id=? ");
		pt.setInt(1,id);
		pt.executeUpdate();
		con.commit();
	}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public int checkTheBrandsNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_brands WHERE name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
public void AddBrands(String catName) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // IMPORTANT

        String sql = "INSERT INTO prod_brands(NAME, date, time) VALUES (?, NOW(), NOW())";
        pt = con.prepareStatement(sql);
        pt.setString(1, catName);

        int rows = pt.executeUpdate();
        if (rows > 0) {
            System.out.println("Brands inserted successfully.");
        } else {
            System.out.println("No rows inserted.");
        }

        con.commit();
    } catch (Exception e) {
        if (con != null) {
            con.rollback();
        }
        System.err.println("Error inserting Brands: " + e.getMessage());
        throw e; // Rethrow so caller knows
    } finally {
        if (pt != null) try { pt.close(); } catch (SQLException e) { }
        if (con != null) try { con.close(); } catch (Exception e) { }
    }
}

//////////////////////////----------------------------
public Vector getBrandsName() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT NAME,id FROM prod_brands WHERE is_active = 1");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			

		major.addElement(vec);

		}
		return major;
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
////////////////////////////------------------------
public void editBrands(int id,String name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("update prod_brands set name=? where id=?");
		pt.setString(1,name);
		pt.setInt(2,id);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
//////////////////////////--------------------------
public void blockBrands(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		pt=con.prepareStatement("update prod_brands set is_active=0 where id=? ");
		pt.setInt(1,id);
		pt.executeUpdate();
		con.commit();
	}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public int checkTheProductNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_product WHERE name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
/////////////////////////------------------------------
/*public void addProduct(String productName,int categoryId,int brandId,String code,double cost,double mrp,int discType,double discValue,int stock) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // IMPORTANT

        String sql = "INSERT INTO `prod_product`(NAME,category_id,brand_id, DATE, TIME,code) VALUES (?,?,?, NOW(), NOW(),?)";
        pt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS); 
        pt.setString(1, productName);
        pt.setInt(2, categoryId);
        pt.setInt(3, brandId);
        pt.setString(4, code);

        int rows = pt.executeUpdate();
        if (rows > 0) {
        	rs = pt.getGeneratedKeys();
            if (rs.next()) {
                int prodId = rs.getInt(1); 
                System.out.println("product inserted with ID: " + prodId);

                
                String sql2 = "INSERT INTO `prod_batch` (NAME, product_id, cost, mrp, stock, disc_type, discount, DATE, TIME,added_stock) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW(),?";
       			 pt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS); 
                pt.setString(1, "Z" + code);
		        pt.setInt(2, prodId);
		        pt.setDouble(3, cost);
		        pt.setDouble(4, mrp);
		        pt.setInt(5, stock);
		        pt.setInt(6, discType);
		        pt.setDouble(7, discValue);
		        pt.setDouble(8, stock);
		        
                
                
                pt2.executeUpdate();
                System.out.println("prod_batch entry added.");
                	int rows1 = pt.executeUpdate();
			        if (rows1 > 0) {
			            rs = pt.getGeneratedKeys();
			            if (rs.next()) {
			                int batchId = rs.getInt(1); 
			                System.out.println("Batch inserted with ID: " + batchId);
			
			                
			                String sql2 = "INSERT INTO `prod_lifecycle` (batch_id, stock_in,stock_now,notes,DATE,TIME,product_id) VALUES (?, ?,?,? ,NOW(),NOW(),?)";
			                pt2 = con.prepareStatement(sql2);
			                pt2.setInt(1, batchId);
			                pt2.setInt(2, stock);
			                pt2.setInt(3, stock);
			                pt2.setString(4, "WHILE ADD PRODUCT"); 
			                pt2.setInt(5, prodId);
			                
			                
			                pt2.executeUpdate();
			                System.out.println("Lifecycle entry added.");
			            }
            }
        } else {
            System.out.println("No rows inserted.");
        }

        con.commit();
    } catch (Exception e) {
        if (con != null) {
            con.rollback();
        }
        System.err.println("Error inserting product: " + e.getMessage());
        throw e; // Rethrow so caller knows
    } finally {
        if (pt != null) try { pt.close(); } catch (SQLException e) { }
        if (con != null) try { con.close(); } catch (Exception e) { }
    }
}*/
public void addProduct(String productName, int categoryId, int brandId, String code, double cost, double mrp, int discType, double discValue, int stock,int uid,int gst) throws Exception {
    Connection con = null;
    PreparedStatement pt1 = null, pt2 = null, pt3 = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // Start transaction

        // Step 1: Insert into prod_product
        String sql1 = "INSERT INTO `prod_product`(NAME, category_id, brand_id, DATE, TIME, code,uid,gst) VALUES (?, ?, ?, NOW(), NOW(), ?,?,?)";
        pt1 = con.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
        pt1.setString(1, productName);
        pt1.setInt(2, categoryId);
        pt1.setInt(3, brandId);
        pt1.setString(4, code);
        pt1.setInt(5, uid);
        pt1.setInt(6, gst);

        int rows1 = pt1.executeUpdate();
        if (rows1 <= 0) {
            throw new Exception("Product insert failed.");
        }

        rs = pt1.getGeneratedKeys();
        int prodId = 0;
        if (rs.next()) {
            prodId = rs.getInt(1);
            System.out.println("Product inserted with ID: " + prodId);
        }

        // Step 2: Insert into prod_batch
        String batchCode = "Z" + code;
        String sql2 = "INSERT INTO `prod_batch` (NAME, product_id, cost, mrp, stock, disc_type, discount, DATE, TIME, added_stock,uid) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), ?,?)";
        pt2 = con.prepareStatement(sql2, Statement.RETURN_GENERATED_KEYS);
        pt2.setString(1, batchCode);
        pt2.setInt(2, prodId);
        pt2.setDouble(3, cost);
        pt2.setDouble(4, mrp);
        pt2.setInt(5, stock);
        pt2.setInt(6, discType);
        pt2.setDouble(7, discValue);
        pt2.setInt(8, stock);
        pt2.setInt(9, uid);

        int rows2 = pt2.executeUpdate();
        if (rows2 <= 0) {
            throw new Exception("Batch insert failed.");
        }

        rs = pt2.getGeneratedKeys();
        int batchId = 0;
        if (rs.next()) {
            batchId = rs.getInt(1);
            System.out.println("Batch inserted with ID: " + batchId);
        }

        // Step 3: Insert into prod_lifecycle
        String sql3 = "INSERT INTO `prod_lifecycle` (batch_id, stock_in, stock_now, notes, DATE, TIME, product_id,uid) VALUES (?, ?, ?, ?, NOW(), NOW(), ?,?)";
        pt3 = con.prepareStatement(sql3);
        pt3.setInt(1, batchId);
        pt3.setInt(2, stock);
        pt3.setInt(3, stock);
        pt3.setString(4, "WHILE ADD PRODUCT");
        pt3.setInt(5, prodId);
        pt3.setInt(6, uid);

        pt3.executeUpdate();
        System.out.println("Lifecycle entry added.");

        con.commit(); // All good
    } catch (Exception e) {
        if (con != null) con.rollback();
        System.err.println("Error inserting product: " + e.getMessage());
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt1 != null) try { pt1.close(); } catch (SQLException e) {}
        if (pt2 != null) try { pt2.close(); } catch (SQLException e) {}
        if (pt3 != null) try { pt3.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (SQLException e) {}
    }
}

//////////////////////////---------------------------
public Vector getAllProducts() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT a.`name`,a.`code`,b.`name`,c.`name`,d.`mrp`,CASE "
							+"	WHEN d.disc_type = 1 THEN CONCAT(CAST(d.discount AS UNSIGNED), ' RS')  "
							+"	WHEN d.disc_type = 2 THEN CONCAT(CAST(d.discount AS UNSIGNED), ' %') "
							+"	ELSE 'No Discount' END AS discount_display,d.stock,d.added_stock,a.id,d.cost,d.disc_type,d.discount  "
							+"	FROM `prod_product` a "
							+"	JOIN `prod_category` b ON a.`category_id`=b.id "
							+"	JOIN `prod_brands` c ON a.`brand_id`=c.id "
							+"	JOIN `prod_batch` d ON a.id=d.`product_id` WHERE a.is_active=1;");

	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			vec.addElement(rs.getString(3) );
			vec.addElement(rs.getString(4) );
			vec.addElement(rs.getString(5) );
			vec.addElement(rs.getString(6) );
			vec.addElement(rs.getString(7) );
			vec.addElement(rs.getString(8) );
			vec.addElement(rs.getString(9) );
			vec.addElement(rs.getString(10) );
			vec.addElement(rs.getString(11) );
			vec.addElement(rs.getString(12) );
			

		major.addElement(vec);

		}
		return major;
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
////////////////////////////
public Vector getAllProductsReverse() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT a.`name`,b.`name`,c.`name`,a.id,a.code  "
								+"	FROM `prod_product` a "
								+"	JOIN `prod_category` b ON b.`id`=a.`category_id` "
								+"	JOIN `prod_brands` c ON c.id=a.`brand_id` "
								+"	WHERE a.`is_active`=1 ORDER BY  a.date DESC;");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			vec.addElement(rs.getString(3) );
			vec.addElement(rs.getString(4) );
			vec.addElement(rs.getString(5) );
			

		major.addElement(vec);

		}
		return major;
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
/////////////////////////////
public int checkTheProductCodeExist(String code)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int codeId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_product WHERE code = ?");
		      pt.setString(1,code);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	codeId  = rs.getInt(1);

		      return codeId;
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
///////////////////////////////------------------
public Vector getProductBySearch(String name)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
//System.out.println("AS "+DistId);	
	
			pt = con.prepareStatement("SELECT * FROM `prod_product` WHERE NAME LIKE ? AND is_active=1 ORDER BY NAME ASC LIMIT 50");	
	
		pt.setString(1,"%"+name+"%");	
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
//////////////////////////----------------------------
public int checkTheBatchNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_batch WHERE name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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

////////////////////////----------------------------
public void addBatch(String batchName, int catId, double cost, double mrp, int discType, double discValue, int stock) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    PreparedStatement pt2 = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); 

        
        String sql = "INSERT INTO `prod_batch` (NAME, product_id, cost, mrp, stock, disc_type, discount, DATE, TIME,added_stock) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW(),?)";
        pt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS); 
        pt.setString(1, batchName);
        pt.setInt(2, catId);
        pt.setDouble(3, cost);
        pt.setDouble(4, mrp);
        pt.setInt(5, stock);
        pt.setInt(6, discType);
        pt.setDouble(7, discValue);
        pt.setDouble(8, stock);

        int rows = pt.executeUpdate();
        if (rows > 0) {
            rs = pt.getGeneratedKeys();
            if (rs.next()) {
                int batchId = rs.getInt(1); 
                System.out.println("Batch inserted with ID: " + batchId);

                
                String sql2 = "INSERT INTO `prod_lifecycle` (batch_id, stock_in,stock_now,notes,DATE,TIME,product_id) VALUES (?, ?,?,? ,NOW(),NOW(),?)";
                pt2 = con.prepareStatement(sql2);
                pt2.setInt(1, batchId);
                pt2.setInt(2, stock);
                pt2.setInt(3, stock);
                pt2.setString(4, "ADD BATCH"); 
                pt2.setInt(5, catId);
                
                
                pt2.executeUpdate();
                System.out.println("Lifecycle entry added.");
            }
        } else {
            System.out.println("No rows inserted into prod_batch.");
        }

        con.commit();
    } catch (Exception e) {
        if (con != null) con.rollback();
        System.err.println("Error: " + e.getMessage());
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (pt2 != null) try { pt2.close(); } catch (Exception e) {}
        if (pt != null) try { pt.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
///////////////////////////////------------------
public Vector getAllProductBatch(int id)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
//System.out.println("AS "+DistId);	
	
			pt = con.prepareStatement("SELECT NAME,mrp,CASE "
								      +"  WHEN disc_type = 1 THEN CONCAT(CAST(discount AS UNSIGNED), ' RS') "
								      +"  WHEN disc_type = 2 THEN CONCAT(CAST(discount AS UNSIGNED), ' %') "
								      +"  ELSE 'No Discount' END AS discount_display,id,stock,added_stock "
							+"	FROM prod_batch "
							+"	WHERE product_id = ?;");	
	
		pt.setInt(1,id);	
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
//////////////////////////--------------------------
public void blockProduct(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		pt=con.prepareStatement("update prod_product set is_active=0 where id=? ");
		pt.setInt(1,id);
		pt.executeUpdate();
		con.commit();
	}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
//////////////////////////////////////////////////
/*public void editProduct(int productId,String newProduct,String proCode,int categoryId,int brandId,double mrp,double cost,double discValue,int discType)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("UPDATE prod_product SET name=?,code=?,category_id=?,brand_id=? WHERE id=?");
		pt.setString(1,newProduct);
		pt.setString(2,proCode);
		pt.setInt(3,categoryId);
		pt.setInt(4,brandId);
		pt.setInt(5,productId);

		pt.executeUpdate();
		
		pt=con.prepareStatement("UPDATE `prod_batch` SET NAME = CONCAT('Z', ?),cost=?,mrp=?,disc_type=?,discount=? WHERE product_id=?");
		pt.setString(1,proCode);
		pt.setDouble(2,cost);
		pt.setDouble(3,mrp);
		pt.setInt(4,discType);
		pt.setDouble(5,discValue);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
}*/
public void editProduct(int productId, String newProduct, String proCode, int categoryId, int brandId,
                        double mrp, double cost, double discValue, int discType, int uid) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // start transaction


        pt = con.prepareStatement("UPDATE prod_product SET name=?, code=?, category_id=?, brand_id=? WHERE id=?");
        pt.setString(1, newProduct);
        pt.setString(2, proCode);
        pt.setInt(3, categoryId);
        pt.setInt(4, brandId);
        pt.setInt(5, productId);
        pt.executeUpdate();
        pt.close();

        pt = con.prepareStatement("SELECT * FROM prod_batch WHERE product_id=?");
        pt.setInt(1, productId);
        rs = pt.executeQuery();

        if (rs.next()) {
            // Insert old data into prod_batch_updated
            String insertSql = "INSERT INTO prod_batch_updated (product_id, name, cost, mrp, disc_type, discount, updatedUid,updatedDate,updatedTime) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?,now(),now())";
            PreparedStatement insertPt = con.prepareStatement(insertSql);
            insertPt.setInt(1, rs.getInt("product_id"));
            insertPt.setString(2, rs.getString("name"));
            insertPt.setDouble(3, rs.getDouble("cost"));
            insertPt.setDouble(4, rs.getDouble("mrp"));
            insertPt.setInt(5, rs.getInt("disc_type"));
            insertPt.setDouble(6, rs.getDouble("discount"));
            insertPt.setInt(7, uid);
            insertPt.executeUpdate();
            insertPt.close();
        }
        rs.close();
        pt.close();

        pt = con.prepareStatement("UPDATE prod_batch SET name = CONCAT('Z', ?), cost=?, mrp=?, disc_type=?, discount=? WHERE product_id=?");
        pt.setString(1, proCode);
        pt.setDouble(2, cost);
        pt.setDouble(3, mrp);
        pt.setInt(4, discType);
        pt.setDouble(5, discValue);
        pt.setInt(6, productId);
        pt.executeUpdate();
        pt.close();

        con.commit();
    } catch (Exception e) {
        if (con != null) con.rollback();
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException ignore) {}
        if (pt != null) try { pt.close(); } catch (SQLException ignore) {}
        if (con != null) try { con.close(); } catch (SQLException ignore) {}
    }
}

///////////////////////////////////
public int checkTheProductNameExistId(String name,int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_product WHERE NAME = ? AND id!=?");
		      pt.setString(1,name);
		      pt.setInt(2,id);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
public int checkTheProductCodeExistId(String code,int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int codeId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_product WHERE code = ? and id!=?");
		      pt.setString(1,code);
		      pt.setInt(2,id);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	codeId  = rs.getInt(1);

		      return codeId;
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
public int checkTheSuppNameExist(String name,int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_supplier WHERE NAME = ? AND id!=?");
		      pt.setString(1,name);
		      pt.setInt(2,id);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
/////////////////////////////////////////////////
public int getCurrentStock(int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT stock FROM prod_batch WHERE product_id=?;");
		      pt.setInt(1,id);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1); 

		      return prodId;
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
////////////////////////////------------------------
public void addProductStock(int prodId, int discValue, String reason, int curStock, int proBatch,int discType,int uid) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); 

        
        pt = con.prepareStatement("UPDATE `prod_batch` SET stock = stock + ? WHERE id = ?");
        pt.setInt(1, discValue);
        pt.setInt(2, proBatch); 
        pt.executeUpdate();
        pt.close(); 

        
        int stockNow = curStock + discValue;
        String reason1 = "Adding Stock - " + reason;

        pt = con.prepareStatement("INSERT INTO `prod_lifecycle` (batch_id, stock_in, stock_now, notes, DATE, TIME, product_id,uid,stockAdjType) VALUES (?, ?, ?, ?, NOW(), NOW(), ?,?,1)");
        pt.setInt(1, proBatch);
        pt.setInt(2, discValue);
        pt.setInt(3, stockNow);
        pt.setString(4, reason1); 
        pt.setInt(5, prodId);
        pt.setInt(6, uid);
        pt.executeUpdate();
        pt.close();
        
        pt = con.prepareStatement("INSERT INTO `prod_stock_adjustment` (product_id,batch_id,stockType,stock,DATE,TIME,notes,uid) VALUES (?,?,?,?,NOW(),NOW(),?,?);");
        pt.setInt(1, prodId);
        pt.setInt(2, proBatch);
        pt.setInt(3, discType);
        pt.setInt(4, discValue); 
        pt.setString(5, reason1);
        pt.setInt(6, uid); 
        pt.executeUpdate();

        con.commit(); 
    } catch (Exception e) {
        if (con != null) con.rollback();
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}
////////////////////////////------------------------
public void removeProductStock(int prodId, int discValue, String reason, int curStock, int proBatch,int discType,int uid) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); 

        
        pt = con.prepareStatement("UPDATE `prod_batch` SET stock = stock - ? WHERE id = ?");
        pt.setInt(1, discValue);
        pt.setInt(2, proBatch); 
        pt.executeUpdate();
        pt.close(); 

        
        int stockNow = curStock - discValue;
        String reason1 = "Removing Stock - " + reason;

        pt = con.prepareStatement("INSERT INTO `prod_lifecycle` (batch_id, stock_out, stock_now, notes, DATE, TIME, product_id,uid,stockAdjType) VALUES (?, ?, ?, ?, NOW(), NOW(), ?,?,2)");
        pt.setInt(1, proBatch);
        pt.setInt(2, discValue);
        pt.setInt(3, stockNow);
        pt.setString(4, reason1); 
        pt.setInt(5, prodId);
        pt.setInt(6, uid);
        pt.executeUpdate();
        pt.close();
        
        pt = con.prepareStatement("INSERT INTO `prod_stock_adjustment` (product_id,batch_id,stockType,stock,DATE,TIME,notes,uid) VALUES (?,?,?,?,NOW(),NOW(),?,?);");
        pt.setInt(1, prodId);
        pt.setInt(2, proBatch);
        pt.setInt(3, discType);
        pt.setInt(4, discValue); 
        pt.setString(5, reason1);
        pt.setInt(6, uid);
        pt.executeUpdate();

        con.commit(); 
    } catch (Exception e) {
        if (con != null) con.rollback();
        throw e;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}


/////////////////////////////////////////////////
public int getBatch(int id)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_batch WHERE product_id=?;");
		      pt.setInt(1,id);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
public int checkTheSupNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM prod_supplier WHERE name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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
///////////////////////////////--------------------------
public void AddSupplier(String name,String supDesc,String supPhn) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false); // IMPORTANT

        String sql = "INSERT INTO prod_supplier(NAME, date, time,description,phone_number) VALUES (?, NOW(), NOW(),?,?)";
        pt = con.prepareStatement(sql);
        pt.setString(1, name);
		pt.setString(2, supDesc);
		pt.setString(3, supPhn);
		
        int rows = pt.executeUpdate();
        if (rows > 0) {
            System.out.println("Supplier inserted successfully.");
        } else {
            System.out.println("No rows inserted.");
        }

        con.commit();
    } catch (Exception e) {
        if (con != null) {
            con.rollback();
        }
        System.err.println("Error inserting category: " + e.getMessage());
        throw e; // Rethrow so caller knows
    } finally {
        if (pt != null) try { pt.close(); } catch (SQLException e) { }
        if (con != null) try { con.close(); } catch (Exception e) { }
    }
}
////////////////////////////--------------------
public Vector getSupplierDetails() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT NAME,id, "
							 +"   CASE WHEN description = '' OR description IS NULL THEN '-' ELSE description END AS description, "
							+"    CASE WHEN phone_number = '' OR phone_number IS NULL THEN '-' ELSE phone_number END AS phone_number "
					+"		FROM prod_supplier "
					+"		WHERE is_active = 1;");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			vec.addElement(rs.getString(3) );
			vec.addElement(rs.getString(4) );
			

		major.addElement(vec);

		}
		return major;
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
//////////////////////////---------------------------
public Vector getCurrentStockDetails() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT b.`name`,b.`code`,a.stock,FORMAT(a.`cost`,2),FORMAT(a.`mrp`,2),FORMAT(CASE "
							+"	        WHEN disc_type = 1 THEN discount  "                
							+"	        WHEN disc_type = 2 THEN ROUND(mrp * (discount/100), 2)  "
							+"	        ELSE 0 END,2) AS discount_in_rs,a.discount,FORMAT(a.cost*a.stock,2) AS costTotal,FORMAT(a.mrp*a.stock,2) AS mrpTotal "
							+"	FROM `prod_batch` a "
							+"	JOIN `prod_product` b ON b.id=a.`product_id` "
							+"	WHERE a.`stock`>0;");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			vec.addElement(rs.getString(3) );
			vec.addElement(rs.getString(4) );
			vec.addElement(rs.getString(5) );
			vec.addElement(rs.getString(6) );
			vec.addElement(rs.getString(7) );
			vec.addElement(rs.getString(8) );
			vec.addElement(rs.getString(9) );
			

		major.addElement(vec);

		}
		return major;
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
///////////////////////-----------------------------
public Vector GetSupplier()throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec=new Vector();
		pt=con.prepareStatement("SELECT id,NAME FROM prod_supplier WHERE is_active=1 order by name");
		rs=pt.executeQuery();
		while(rs.next())
			{
			Vector vec1=new Vector();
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
public Vector getStockAdjReport(String from, String to, int productId) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        String sql = "SELECT psa.id, psa.product_id, p.name AS product_name, psa.batch_id, " +
                     "psa.stockType, psa.stock, psa.date, psa.time, psa.notes, " +
                     "psa.uid, u.user_name " +
                     "FROM prod_stock_adjustment psa " +
                     "JOIN prod_product p ON psa.product_id = p.id " +
                     "JOIN users u ON psa.uid = u.id " +
                     "WHERE psa.date BETWEEN ? AND ? ";

        if (productId > 0) {
            sql += " AND psa.product_id = ? ";
        }

        sql += " ORDER BY psa.date DESC, psa.time DESC";

        pt = con.prepareStatement(sql);
        pt.setString(1, from);
        pt.setString(2, to);

        if (productId > 0) {
            pt.setInt(3, productId);
        }

        rs = pt.executeQuery();
        while (rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1));  // id
            vec1.addElement(rs.getString(2));  // product_id
            vec1.addElement(rs.getString(3));  // product_name
            vec1.addElement(rs.getString(4));  // batch_id
            vec1.addElement(rs.getString(5));  // stockType
            vec1.addElement(rs.getString(6));  // stock
            vec1.addElement(rs.getString(7));  // date
            vec1.addElement(rs.getString(8));  // time
            vec1.addElement(rs.getString(9));  // notes
            vec1.addElement(rs.getString(10)); // uid
            vec1.addElement(rs.getString(11)); // user_name

            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}

public Vector getAllProduct()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();

	
			pt = con.prepareStatement("SELECT id,name FROM `prod_product` WHERE  is_active=1 ORDER BY NAME ");	
	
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
public boolean addUser(String fullName, String userName, String password, String[] modules) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con						= util.DBConnectionManager.getConnectionFromPool();
            con.setAutoCommit(false);

            // 1. Insert into users table
            ps = con.prepareStatement(
                "INSERT INTO users(user_name,password,is_active,fullName) VALUES(?,?,1,?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, userName);
            ps.setString(2, password);  
            ps.setString(3, fullName);
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            int uid = 0;
            if (rs.next()) {
                uid = rs.getInt(1);
            }
            rs.close();
            ps.close();

            // 2. Insert module permissions
            if (modules != null) {
                ps = con.prepareStatement("INSERT INTO user_permission(module_id, uid,date,time) VALUES(?, ?,now(),now())");
                for (String moduleId : modules) {
                    ps.setInt(1, Integer.parseInt(moduleId));
                    ps.setInt(2, uid);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            con.commit();
            return true;

        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
    
  public Vector getAllUser()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();

	
			pt = con.prepareStatement("SELECT id, CONCAT(fullName, ' (', user_name, ')') AS uname " +
                         "FROM users WHERE is_active=1 ORDER BY fullName ");	
	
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
public Vector getUserPermissions(int uid) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        Vector vec = new Vector();

        String sql = "SELECT module_id FROM user_permission WHERE uid=?";

        pt = con.prepareStatement(sql);
        pt.setInt(1, uid);

        rs = pt.executeQuery();
        while (rs.next()) {
            Vector vec1 = new Vector();
            vec1.addElement(rs.getString(1));  // id


            vec.addElement(vec1);
        }
        return vec;
    } finally {
        if (rs != null) try { rs.close(); } catch (SQLException e) {}
        if (pt != null) try { pt.close(); } catch (SQLException e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
}

public void clearUserPermissions(int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("DELETE FROM user_permission WHERE uid=?");
		
		pt.setInt(1,uid);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public void addUserPermission(int uid, int moduleId)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("INSERT INTO user_permission (uid, module_id,date,time) VALUES (?, ?,now(),now())");
		
		pt.setInt(1,uid);
		pt.setInt(2,moduleId);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
public int checkTheUserNameExist(String name)throws Exception
{
		Connection con			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;


		con						= util.DBConnectionManager.getConnectionFromPool();
		try
			{
			  int prodId  = 0;

		      pt = con.prepareStatement("SELECT id FROM users WHERE user_name = ?");
		      pt.setString(1,name);
		      rs = pt.executeQuery();
		      if(rs.next())
		      	prodId  = rs.getInt(1);

		      return prodId;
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

public boolean validateOldPassword(int uid, String oldPassword) {
        boolean isValid = false;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
		con						= util.DBConnectionManager.getConnectionFromPool();
            ps = con.prepareStatement("SELECT password FROM users WHERE id=? AND is_active=1");
            ps.setInt(1, uid);
            rs = ps.executeQuery();

            if (rs.next()) {
                String dbPassword = rs.getString("password");
                if (dbPassword.equals(oldPassword)) {
                    isValid = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
        return isValid;
    }

    // Update password using uid
    
  public void updatePassword(int uid, String newPassword)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		pt=con.prepareStatement("UPDATE users SET password=? WHERE id=?");
		
		pt.setString(1,newPassword);
		pt.setInt(2,uid);

		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		con.rollback();
		throw e;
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
///////////////////////-----------------------------
public Vector getAutoLoadDetails(String name,int typeId) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{	
		con					= util.DBConnectionManager.getConnectionFromPool();
	
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT a.name FROM `prod_product` a WHERE a.NAME LIKE ? AND a.is_active=1 ORDER BY a.NAME ASC LIMIT 50");
		pt.setString(1,"%"+name+"%");								
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1		= new Vector();
			vec1.addElement(rs.getString(1));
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
///////////////////////-----------------------------
public String getProductFullDetails(String productName) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null; 
	ResultSet rs			= null;
	ResultSet rs1			= null;
	try
		{	
		con					= util.DBConnectionManager.getConnectionFromPool();

		String productDetails	= "";
		String Qry				= "";
		

		pt = con.prepareStatement("SELECT a.name AS prodsName,b.name AS catName,c.name AS brandName,d.name AS batchNo,d.cost,d.mrp,a.id AS prodsId,b.id AS catId,c.id AS brandId,d.id AS batchId FROM prod_product a,prod_category b,prod_brands c,prod_batch d WHERE a.category_id=b.id AND a.brand_id=c.id AND a.id=d.product_id AND a.name=?");
		pt.setString(1,productName);									  
		rs = pt.executeQuery();
		if(rs.next())
			{	
			String prodName		= rs.getString(1);
			String catName		= rs.getString(2);
			String brandName	= rs.getString(3);
			String batchNo		= rs.getString(4);
			String cost			= rs.getString(5);
			String mrp			= rs.getString(6);
			String prodsId		= rs.getString(7);
			String catId		= rs.getString(8);
			String brandId		= rs.getString(9);
			String batchId		= rs.getString(10);
								
			productDetails		= prodName+"<#>"+catName+"<#>"+brandName+"<#>"+batchNo+"<#>"+cost+"<#>"+mrp+"<#>"+prodsId+"<#>"+catId+"<#>"+brandId+"<#>"+batchId+"<#>";
			}
		else
			productDetails		= "Invalid Input";
				
		return productDetails;
		}
	finally
		{
		if (rs != null)
			{
	  		try	 { rs.close(); } catch (SQLException e) { ; }
	  		rs = null;
			}
		
		if (rs1 != null)
			{
	  		try	 { rs1.close(); } catch (SQLException e) { ; }
	  		rs1 = null;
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
///////////////////////-----------------------------
public Vector getPaymentTypeDetails() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{	
		con					= util.DBConnectionManager.getConnectionFromPool();
	
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT id,NAME FROM configure_payment_type WHERE is_blocked=0");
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
///////////////////////-----------------------------
public Vector getBankDetails() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{	
		con					= util.DBConnectionManager.getConnectionFromPool();
	
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT id,NAME FROM configure_bank_details WHERE is_blocked=0");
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
	public Vector getProductName() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT NAME,id,code FROM prod_product WHERE is_active = 1");
	rs =pt.executeQuery();
	while(rs.next())
		{

		Vector vec = new Vector();

			vec.addElement(rs.getString(1) );
			vec.addElement(rs.getString(2) );
			vec.addElement(rs.getString(3) );
			

		major.addElement(vec);

		}
		return major;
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
///////////////////////-----------------------------
/*public String savePurchaseBill(String invArr,String payArr,String prodArr,int uid) throws Exception
	{
		Connection con = null;
		PreparedStatement pt = null;
		ResultSet rs = null;
		ResultSet rs1 = null;
		try {
			con = util.DBConnectionManager.getConnectionFromPool();

			String purchaseNo	= "";
			int bill	=	0;

			// Split invArr by <#>
			String[] invFields = invArr != null ? invArr.split("<#>") : new String[0];
			String supplier = invFields.length > 0 ? invFields[0] : "";
			String invoiceNo = invFields.length > 1 ? invFields[1] : "";
			String invoiceDate = invFields.length > 2 ? invFields[2] : "";

			// Split payArr by <#>
			String[] payFields = payArr != null ? payArr.split("<#>") : new String[0];
			String payType = payFields.length > 0 ? payFields[0] : "";
			String bank = payFields.length > 1 ? payFields[1] : "";
			String grandTotal = payFields.length > 2 ? payFields[2] : "";
			String paidAmount = payFields.length > 3 ? payFields[3] : "";
			String extraDisc = payFields.length > 4 ? payFields[4] : "";
			String balanceAmount = payFields.length > 5 ? payFields[5] : "";			
			
			pt = con.prepareStatement("SELECT COUNT(id)+1 FROM prod_purchase");
			rs = pt.executeQuery();
			if(rs.next())
				purchaseNo	= "PR"+rs.getString(1);
						
			pt = con.prepareStatement("INSERT INTO prod_purchase(prno,invno,invdate,total,paid,balance,discount,net,ent_uid,pay_type,bank_id,deal_id,ent_date,ent_time) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,NOW(),NOW())");
			pt.setString(1,purchaseNo);
			pt.setString(2,invoiceNo);
			pt.setString(3,invoiceDate);
			pt.setDouble(4,Double.parseDouble(grandTotal));
			pt.setDouble(5,Double.parseDouble(paidAmount));
			pt.setDouble(6,Double.parseDouble(balanceAmount));
			pt.setDouble(7,Double.parseDouble(extraDisc));
			pt.setDouble(8,Double.parseDouble(grandTotal));
			pt.setInt(9,uid);
			pt.setInt(10,Integer.parseInt(payType));
			pt.setInt(11,Integer.parseInt(bank));
			pt.setInt(12,Integer.parseInt(supplier));
			//pt.setDate(13,new java.sql.Date(System.currentTimeMillis()));
			//pt.setTime(14,new java.sql.Time(System.currentTimeMillis()));
			pt.executeUpdate();
			
			//////////////////////
			if (prodArr != null && !prodArr.trim().isEmpty()) 
			{
				String[] productRows = prodArr.split("<@>");
				for (String row : productRows) 
				{
					if (row.trim().isEmpty()) continue; 
					String[] fields = row.split("<#>");

				
					String productName = fields[0];
					double pack = Double.parseDouble(fields[1]);
					double qtyPerPack = Double.parseDouble(fields[2]);
					double totQty = Double.parseDouble(fields[3]);
					double freeQty = Double.parseDouble(fields[4]);
					double cost = Double.parseDouble(fields[5]);
					double mrp = Double.parseDouble(fields[6]);
					double disc = Double.parseDouble(fields[7]);
					double tax = Double.parseDouble(fields[8]);
					int purid = 0;
					int prodsid = 0;
					double totalamt	= totQty*cost;
					double taxamt	= totalamt*(tax/100);
					double netamt	= totalamt + taxamt;
					double discAmt	= 0;
					double sgstper	= tax/2;
					double cgstper	= tax/2;
					double sgstAmt 	= taxamt/2;
					double cgstAmt 	= taxamt/2;
					double unitcost	= cost/totQty;
					double unitmrp	= mrp/totQty;


					pt = con.prepareStatement("SELECT MAX(id) FROM prod_purchase");
					rs = pt.executeQuery();
					if(rs.next())
						purid	= rs.getInt(1);
					
					pt = con.prepareStatement("SELECT id FROM prod_product WHERE NAME =?");
					pt.setString(1,productName);
					rs = pt.executeQuery();
					if(rs.next())
						prodsid	= rs.getInt(1);

					pt = con.prepareStatement("INSERT INTO prod_purchase_details(prid,prods_id,pack,qtypack,quantity,free,rate,mrp,totalamt,tax,tax_amt,disc_per,disc,netamt,isinvoicereceived,sgst_per,cgst_per,sgst_amt,cgst_amt,unitrate,unitmrp) "
									+"VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
					pt.setInt(1,purid);
					pt.setInt(2,prodsid);
					pt.setInt(3, (int) pack);
					pt.setInt(4, (int) qtyPerPack);
					pt.setInt(5, (int) totQty);
					pt.setInt(6, (int) freeQty);
					pt.setDouble(7,cost);
					pt.setDouble(8,mrp);
					pt.setDouble(9,totalamt);
					pt.setDouble(10,tax);
					pt.setDouble(11,taxamt);
					pt.setDouble(12,disc);
					pt.setDouble(13,discAmt);
					pt.setDouble(14,netamt);
					pt.setInt(15,1);
					pt.setDouble(16,sgstper);
					pt.setDouble(17,cgstper);
					pt.setDouble(18,cgstAmt);
					pt.setDouble(19,cgstAmt);
					pt.setDouble(20,unitcost);
					pt.setDouble(21,unitmrp);
					bill=pt.executeUpdate();
					
					double stock	= totQty+freeQty;
					int stock1		= (int)stock;
					String userNotes= "While Stock Added Through Purchase Entry";
									
					int prodTotId	= 0;
					
					pt = con.prepareStatement("SELECT id FROM prod_stock_totals WHERE prods_id =?");
					pt.setString(1,productName);
					rs = pt.executeQuery();
					if(rs.next())
						prodTotId	= rs.getInt(1);
					
					int stockin	= 0;
					int stocknow= 0;
					
					pt = con.prepareStatement("SELECT stock_in,stock_now FROM prod_lifecycle WHERE product_id =? ORDER BY id DESC LIMIT 1");
					pt.setInt(1,prodsid);
					rs = pt.executeQuery();
					if(rs.next())
						stockin	= rs.getInt(1);
						stocknow= rs.getInt(2);
					
					pt = con.prepareStatement("INSERT INTO prod_lifecycle(batch_id,product_id,stock_in,stock_now,is_zero_stock_bill,notes,uid,stock_type,DATE,TIME) VALUES(?,?,?,?,?,?,?,?,NOW(),NOW())");
					pt.setInt(1,1);
					pt.setInt(2,prodsid);
					pt.setDouble(3,stock);
					pt.setInt(4,stock1+stocknow);
					pt.setInt(5,2);  ///2 is just assigned
					pt.setString(6,userNotes);
					pt.setInt(7,uid);
					pt.setInt(8,2); ///2 is assigned as stock type
					pt.executeUpdate();
						
					if(prodTotId==0)
					{
						pt = con.prepareStatement("INSERT INTO prod_stock_totals(prods_id,stock,userlog) VALUES(?,?,?)");
						pt.setInt(1,prodsid);
						pt.setDouble(2,stock);
						pt.setString(3,userNotes);
						pt.executeUpdate();					
						
					}
					else
					{
						pt = con.prepareStatement("UPDATE prod_stock_totals SET stock=stock+?,userlog=? WHERE prods_id=?");						
						pt.setDouble(1,stock);
						pt.setString(2,userNotes);
						pt.setInt(3,prodsid);
						pt.executeUpdate();					
						
					}
					
				}
			}
			//////////////////////
			con.commit();
			
			return bill+"";
		} finally {
			if (rs != null) {
				try { rs.close(); } catch (SQLException e) { ; }
				rs = null;
			}
			if (rs1 != null) {
				try { rs1.close(); } catch (SQLException e) { ; }
				rs1 = null;
			}
			if (pt != null) {
				try { pt.close(); } catch (SQLException e) { ; }
				pt = null;
			}
			if (con != null) {
				try { con.close(); } catch (Exception e) {}
				con = null;
			}
		}
	}*/
public String savePurchaseBill(String invArr, String payArr, String prodArr, int uid) throws Exception {
    Connection con = null;
    PreparedStatement pt = null;
    ResultSet rs = null;
    ResultSet rs1 = null;
    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        con.setAutoCommit(false);  // Start the transaction

        String purchaseNo = "";
        int bill = 0;

        // Split invArr by <#>
        String[] invFields = invArr != null ? invArr.split("<#>") : new String[0];
        String supplier = invFields.length > 0 ? invFields[0] : "";
        String invoiceNo = invFields.length > 1 ? invFields[1] : "";
        String invoiceDate = invFields.length > 2 ? invFields[2] : "";

        // Split payArr by <#>
        String[] payFields = payArr != null ? payArr.split("<#>") : new String[0];
        String payType = payFields.length > 0 ? payFields[0] : "";
        String bank = payFields.length > 1 ? payFields[1] : "";
        String grandTotal = payFields.length > 2 ? payFields[2] : "";
        String paidAmount = payFields.length > 3 ? payFields[3] : "";
        String extraDisc = payFields.length > 4 ? payFields[4] : "";
        String balanceAmount = payFields.length > 5 ? payFields[5] : "";  

        pt = con.prepareStatement("SELECT COUNT(id)+1 FROM prod_purchase");
        rs = pt.executeQuery();
        if (rs.next())
            purchaseNo = "PR" + rs.getString(1);

        pt = con.prepareStatement("INSERT INTO prod_purchase(prno,invno,invdate,total,paid,balance,discount,net,ent_uid,pay_type,bank_id,deal_id,ent_date,ent_time) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,NOW(),NOW())");
        pt.setString(1, purchaseNo);
        pt.setString(2, invoiceNo);
        pt.setString(3, invoiceDate);
        pt.setDouble(4, Double.parseDouble(grandTotal));
        pt.setDouble(5, Double.parseDouble(paidAmount));
        pt.setDouble(6, Double.parseDouble(balanceAmount));
        pt.setDouble(7, Double.parseDouble(extraDisc));
        pt.setDouble(8, Double.parseDouble(grandTotal));
        pt.setInt(9, uid);
        pt.setInt(10, Integer.parseInt(payType));
        pt.setInt(11, Integer.parseInt(bank));
        pt.setInt(12, Integer.parseInt(supplier));
        pt.executeUpdate();
        // Get the latest `prod_purchase` id
        int purids = 0;
        pt = con.prepareStatement("SELECT MAX(id) FROM prod_purchase");
        rs = pt.executeQuery();
        if (rs.next()) purids = rs.getInt(1);

        // Insert into prod_purchase_supplier_payment table
        pt = con.prepareStatement("INSERT INTO prod_purchase_supplier_payment(prid, deal_id, total, paid, balance, is_active) VALUES(?,?,?,?,?,?)");
        pt.setInt(1, purids);
        pt.setInt(2, Integer.parseInt(supplier)); // Assuming supplier is `deal_id`
        pt.setDouble(3, Double.parseDouble(grandTotal));
        pt.setDouble(4, Double.parseDouble(paidAmount));
        pt.setDouble(5, Double.parseDouble(balanceAmount));
        pt.setInt(6, 1);  // Set `is_active` as 1 (active)
        pt.executeUpdate();

        // Get the latest `prod_purchase_supplier_payment` id
        int supPayId = 0;
        pt = con.prepareStatement("SELECT MAX(id) FROM prod_purchase_supplier_payment");
        rs = pt.executeQuery();
        if (rs.next()) supPayId = rs.getInt(1);

        // Insert into prod_purchase_supplier_payment_details table
        pt = con.prepareStatement("INSERT INTO prod_purchase_supplier_payment_details(supPayId, payable, paid, balance, pay_type, uid, notes,date,time) VALUES(?,?,?,?,?,?,?,now(),now())");
        pt.setInt(1, supPayId);
        pt.setDouble(2, Double.parseDouble(grandTotal));
        pt.setDouble(3, Double.parseDouble(paidAmount));
        pt.setDouble(4, Double.parseDouble(balanceAmount));
        pt.setInt(5, Integer.parseInt(payType));
        pt.setInt(6, uid);
        pt.setString(7, "Payment for Purchase Bill");  // You can customize this message as needed
        pt.executeUpdate();
        // Process product details
        if (prodArr != null && !prodArr.trim().isEmpty()) {
            String[] productRows = prodArr.split("<@>");
            for (String row : productRows) {
                if (row.trim().isEmpty()) continue;
                String[] fields = row.split("<#>");

                String productName = fields[0];
                double pack = Double.parseDouble(fields[1]);
                double qtyPerPack = Double.parseDouble(fields[2]);
                double totQty = Double.parseDouble(fields[3]);
                double freeQty = Double.parseDouble(fields[4]);
                double cost = Double.parseDouble(fields[5]);
                double mrp = Double.parseDouble(fields[6]);
                double disc = Double.parseDouble(fields[7]);
                double tax = Double.parseDouble(fields[8]);
                int purid = 0;
                int prodsid = 0;
                double totalamt = totQty * cost;
                double taxamt = totalamt * (tax / 100);
                double netamt = totalamt + taxamt;
                double discAmt = 0;
                double sgstper = tax / 2;
                double cgstper = tax / 2;
                double sgstAmt = taxamt / 2;
                double cgstAmt = taxamt / 2;
                double unitcost = cost / totQty;
                double unitmrp = mrp / totQty;

                pt = con.prepareStatement("SELECT MAX(id) FROM prod_purchase");
                rs = pt.executeQuery();
                if (rs.next()) purid = rs.getInt(1);

                pt = con.prepareStatement("SELECT id FROM prod_product WHERE NAME =?");
                pt.setString(1, productName);
                rs = pt.executeQuery();
                if (rs.next()) prodsid = rs.getInt(1);

                pt = con.prepareStatement("INSERT INTO prod_purchase_details(prid,prods_id,pack,qtypack,quantity,free,rate,mrp,totalamt,tax,tax_amt,disc_per,disc,netamt,isinvoicereceived,sgst_per,cgst_per,sgst_amt,cgst_amt,unitrate,unitmrp) "
                        + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                pt.setInt(1, purid);
                pt.setInt(2, prodsid);
                pt.setInt(3, (int) pack);
                pt.setInt(4, (int) qtyPerPack);
                pt.setInt(5, (int) totQty);
                pt.setInt(6, (int) freeQty);
                pt.setDouble(7, cost);
                pt.setDouble(8, mrp);
                pt.setDouble(9, totalamt);
                pt.setDouble(10, tax);
                pt.setDouble(11, taxamt);
                pt.setDouble(12, disc);
                pt.setDouble(13, discAmt);
                pt.setDouble(14, netamt);
                pt.setInt(15, 1);
                pt.setDouble(16, sgstper);
                pt.setDouble(17, cgstper);
                pt.setDouble(18, cgstAmt);
                pt.setDouble(19, cgstAmt);
                pt.setDouble(20, unitcost);
                pt.setDouble(21, unitmrp);
                bill = pt.executeUpdate();

                double stock = totQty + freeQty;
                int stock1 = (int) stock;
                String userNotes = "While Stock Added Through Purchase Entry";
                
                pt = con.prepareStatement("UPDATE prod_product SET gst=? WHERE id = ?");
                pt.setDouble(1, tax);  // Update gst
                pt.setInt(2, prodsid);  // Product ID
                pt.executeUpdate();

                // Update stock in ph_batch table
                pt = con.prepareStatement("UPDATE prod_batch SET stock = stock + ? WHERE product_id = ?");
                pt.setDouble(1, stock);  // Update stock
                pt.setInt(2, prodsid);  // Product ID
                pt.executeUpdate();

                int prodTotId = 0;
                pt = con.prepareStatement("SELECT id FROM prod_stock_totals WHERE prods_id =?");
                pt.setInt(1, prodsid);
                rs = pt.executeQuery();
                if (rs.next()) prodTotId = rs.getInt(1);

                pt = con.prepareStatement("SELECT stock_in,stock_now FROM prod_lifecycle WHERE product_id =? ORDER BY id DESC LIMIT 1");
                pt.setInt(1, prodsid);
                rs = pt.executeQuery();
                int stockin = 0;
                int stocknow = 0;
                if (rs.next()) {
                    stockin = rs.getInt(1);
                    stocknow = rs.getInt(2);
                }

                pt = con.prepareStatement("INSERT INTO prod_lifecycle(batch_id,product_id,stock_in,stock_now,is_zero_stock_bill,notes,uid,stock_type,DATE,TIME) VALUES(?,?,?,?,?,?,?,?,NOW(),NOW())");
                pt.setInt(1, 1);
                pt.setInt(2, prodsid);
                pt.setDouble(3, stock);
                pt.setInt(4, stock1 + stocknow);
                pt.setInt(5, 2);  // 2 is just assigned
                pt.setString(6, userNotes);
                pt.setInt(7, uid);
                pt.setInt(8, 2);  // 2 is assigned as stock type
                pt.executeUpdate();

                if (prodTotId == 0) {
                    pt = con.prepareStatement("INSERT INTO prod_stock_totals(prods_id,stock,userlog) VALUES(?,?,?)");
                    pt.setInt(1, prodsid);
                    pt.setDouble(2, stock);
                    pt.setString(3, userNotes);
                    pt.executeUpdate();
                } else {
                    pt = con.prepareStatement("UPDATE prod_stock_totals SET stock=stock+?,userlog=? WHERE prods_id=?");
                    pt.setDouble(1, stock);
                    pt.setString(2, userNotes);
                    pt.setInt(3, prodsid);
                    pt.executeUpdate();
                }
            }
        }

        // Commit the transaction
        con.commit();
        return bill + "";

    } catch (Exception e) {
        // Rollback on error
        if (con != null) {
            con.rollback();
        }
        throw e;
    } finally {
        // Close resources
        if (rs != null) try { rs.close(); } catch (SQLException e) { ; }
        if (rs1 != null) try { rs1.close(); } catch (SQLException e) { ; }
        if (pt != null) try { pt.close(); } catch (SQLException e) { ; }
        if (con != null) try { con.close(); } catch (SQLException e) { ; }
    }
}

///////////////////////-----------------------------
public Vector getProductList(String searchKey) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector list = new Vector();   // <-- no <String>

    try {
        con = util.DBConnectionManager.getConnectionFromPool();
        String sql = "SELECT name FROM prod_product WHERE is_active=1 AND name LIKE ? ORDER BY name";
        ps = con.prepareStatement(sql);
        ps.setString(1, "%" + searchKey + "%");
        rs = ps.executeQuery();

        while (rs.next()) {
            list.add(rs.getString("name"));
        }
    } finally {
        if (rs != null) try { rs.close(); } catch (Exception e) {}
        if (ps != null) try { ps.close(); } catch (Exception e) {}
        if (con != null) try { con.close(); } catch (Exception e) {}
    }
    return list;
}

public Vector getPurchaseReport(String from, String to, int supId) throws Exception {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    Vector vec = new Vector();
    try {
        con = util.DBConnectionManager.getConnectionFromPool();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT a.`invno`,a.`invdate`,a.`total`,a.`paid`,a.`balance`,a.`ent_date`,a.`ent_time`,b.user_name,c.name ");
        sql.append("FROM `prod_purchase` a, users b ,prod_supplier c ");
        sql.append("WHERE a.`ent_uid` = b.id AND c.id=a.deal_id ");
        sql.append("AND a.`ent_date` BETWEEN ? AND ? ");
        sql.append("AND a.is_cancelled = 0 ");
        
        if (supId > 0) {
            sql.append("AND a.deal_id = ? ");
        }

        ps = con.prepareStatement(sql.toString());
        ps.setString(1, from);
        ps.setString(2, to);

        if (supId > 0) {
            ps.setInt(3, supId);
        }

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

public Vector getGSTSummary(String from,String to)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.gst AS gst_rate, SUM(a.total / (1 + a.gst/100)) AS taxable_value,  "
						 +"      a.gst/2 AS sgst_percent, SUM((a.total / (1 + a.gst/100)) * a.gst / 200) AS sgst_amount, "
						 +"      a.gst/2 AS cgst_percent, SUM((a.total / (1 + a.gst/100)) * a.gst / 200) AS cgst_amount, "
						 +"      SUM((a.total / (1 + a.gst/100)) * a.gst / 100) AS total_gst,SUM(a.total) AS total,SUM(a.`total`) AS inoice_total "
					+"	FROM prod_bill_details a JOIN prod_bill b ON a.bill_id = b.id "
					+"	WHERE b.is_cancelled = 0 AND a.is_cancelled=0 AND b.date BETWEEN ? AND ? "
					+"	GROUP BY a.gst ORDER BY a.gst;");	
	
		pt.setString(1,from);
		pt.setString(2,to);	
	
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
///////////////////////-----------------------------
}