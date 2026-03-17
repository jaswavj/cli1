
package user;
import java.sql.*;
import java.util.*;
import java.text.*;

import com.sun.rowset.*; 	
import javax.sql.rowset.*;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

public class userBean {

    public userBean() {
    }
    
    public Connection check() throws SQLException
   		{
		return util.DBConnectionManager.getConnectionFromPool();
		}
//////////////////////////----------------------------
public Vector getUserCredential() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	Vector major = new Vector();

	pt = con.prepareStatement("SELECT user_name,PASSWORD,id FROM `users` WHERE is_active=1;");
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
//////////////////////////--------------------------
public Vector getUserPermission(int uid)throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT module_id FROM `user_permission` WHERE uid=?;");	
	
		pt.setInt(1,uid);
		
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
                ps = con.prepareStatement("INSERT INTO user_permission(module_id, uid) VALUES(?, ?)");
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
    public Vector getUserModules()throws Exception
{
		Connection con 			= null;
		PreparedStatement pt 	= null;
		ResultSet rs			= null;
	try
	  {
	   con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
	
	
			pt = con.prepareStatement("SELECT a.id,a.`module_name` FROM `user_modules` a;");	
	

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
public String getUserName(int id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("SELECT fullName FROM `users` WHERE id=?;");
	pt.setInt(1,id);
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