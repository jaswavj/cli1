package accounts;
import java.sql.*;
import java.util.*;
import com.sun.rowset.*; 	
import javax.sql.rowset.*;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.text.SimpleDateFormat;

public class AccountBean_2
{

   public AccountBean_2()
   		{}
    

	public Connection check() throws java.sql.SQLException
	   	{
		return util.DBConnectionManager.getConnectionFromPool();
		}



public ResultSet getSupplierAccountDetails(int deal_id,int org_id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	
	pt = con.prepareStatement("select a.id,a.name from acc_config_head a,acc_ph_config_supplier_heads b where a.id = b.head_id and b.org_id = ? and b.deal_id = ?");
	pt.setInt(1,org_id);
	pt.setInt(2,deal_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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

public ResultSet getSupplierAccountDetails_general(int deal_id,int org_id) throws Exception
{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	
	pt = con.prepareStatement("select a.id,a.name from acc_config_head a,acc_gn_config_supplier_heads b where a.id = b.head_id and b.org_id = ? and b.deal_id = ?");
	pt.setInt(1,org_id);
	pt.setInt(2,deal_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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

public ResultSet getPurchaseReturnHeadByGoodsReturn(int gr_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select a.id,a.name from acc_ph_goods_returns c,ph_config_stores b,acc_config_head a where c.store_id = b.id and b.purchase_head_id = a.id and c.id = ?");
	pt.setInt(1,gr_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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

public ResultSet getPurchaseReturnHeadByGoodsReturn_general(int gr_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select a.id,a.name from acc_gn_goods_returns c,gn_config_stores b,acc_config_head a where c.store_id = b.id and b.purchase_head_id = a.id and c.id = ?");
	pt.setInt(1,gr_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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

public String confirmandDebitSupplierGoodsReturnNote(int org_id,int deal_id,int grid,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select amt_payable from acc_ph_goods_returns where id = ? and isconfirmed = ?");
	pt.setInt(1,grid);
	pt.setBoolean(2,false);
	 rs = pt.executeQuery();
	if(rs.next())
		total = rs.getDouble(1);
	else
		return "Note Already Confirmed";

	pt = con.prepareStatement("update acc_ph_goods_returns set isconfirmed = ? where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,grid);
	pt.executeUpdate();
	

	int vrtype	= 8;

	int period_id 	= 0;

	//pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and orgid = ? ");
	pt.setString(1,date_db);
	pt.setString(2,date_db);
	//pt.setBoolean(3,false);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0");
	pt.setString(19,"0");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);


	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	



	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	

	con.commit();
	return "Debit Voucher No :"+vr_no;
	 }
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
/////////////////.......................
public String confirmandDebitSupplierGoodsReturnNote_general(int org_id,int deal_id,int grid,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	 pt = con.prepareStatement("select amt_payable from acc_gn_goods_returns where id = ? and isconfirmed = ?");
	pt.setInt(1,grid);
	pt.setBoolean(2,false);
	 rs = pt.executeQuery();
	if(rs.next())
		total = rs.getDouble(1);
	else
		return "Note Already Confirmed";

	pt = con.prepareStatement("update acc_gn_goods_returns set isconfirmed = ? where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,grid);
	pt.executeUpdate();
	

	int vrtype	= 8;

	int period_id 	= 0;

	//pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and orgid = ? ");
	pt.setString(1,date_db);
	pt.setString(2,date_db);
	//pt.setBoolean(3,false);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);


	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
	pt.setString(2,year);
	pt.setString(3,month);
	pt.setString(4,day);
	pt.setString(5,day_week);
	pt.setString(6,day_month);
	pt.setString(7,day_year);
	pt.setString(8,week_year);
	pt.setString(9,week_month);

	pt.execute();
	

	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	
	
	con.commit();


	return "Debit Voucher No :"+vr_no;
		}
catch(Exception e)
	{
	System.out.println("Error "+e);
	con.rollback();
	throw e;	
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
//////////////////////.................
public String confirmandReceiveMoneyForSupplierGoodsReturnNote_general(int org_id,int deal_id,int grid,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	//System.out.println("Gr Id:"+grid);
	pt = con.prepareStatement("select amt_payable from acc_gn_goods_returns where id = ? and isconfirmed = ?");
	pt.setInt(1,grid);
	pt.setBoolean(2,false);
	rs = pt.executeQuery();
	if(rs.next())
		total = rs.getDouble(1);
	else
		return "Note Already Confirmed";

	pt = con.prepareStatement("update acc_gn_goods_returns set isconfirmed = ?,amt_payable = 0 where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,grid);
	pt.executeUpdate();
	

	int vrtype	= 1;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setString(1,date_db);
	pt.setString(2,date_db);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);

	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);


	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	


	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	


	pt = con.prepareStatement("insert into acc_gn_supplier_preturns_debited values (null,?,?,?,?,?,?,?,?,?) ");
	pt.setInt(1,grid);
	pt.setDouble(2,total);
	pt.setBoolean(3,false);
	pt.setInt(4,0);
	pt.setInt(5,trans_id); //accounts Number
	pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
	pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
	pt.setInt(8,uid);
	pt.setBoolean(9,true);

	pt.execute();
	
	
	con.commit();



	return "Receipt Voucher No :"+vr_no;


		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
///
public String confirmandReceiveMoneyForSupplierGoodsReturnNote(int org_id,int deal_id,int grid,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select amt_payable from acc_ph_goods_returns where id = ? and isconfirmed = ?");
	pt.setInt(1,grid);
	pt.setBoolean(2,false);
	rs = pt.executeQuery();
	if(rs.next())
		total = rs.getDouble(1);
	else
		return "Note Already Confirmed";

	pt = con.prepareStatement("update acc_ph_goods_returns set isconfirmed = ?,amt_payable = 0 where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,grid);
	pt.executeUpdate();
	

	int vrtype	= 1;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and orgid = ? ");
	pt.setString(1,date_db);
	pt.setString(2,date_db);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0");
	pt.setString(19,"0");;
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);


	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	


	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	


	pt = con.prepareStatement("insert into acc_ph_supplier_preturns_debited values (null,?,?,?,?,?,?,?,?,?) ");
	pt.setInt(1,grid);
	pt.setDouble(2,total);
	pt.setBoolean(3,false);
	pt.setInt(4,0);
	pt.setInt(5,trans_id); //accounts Number
	pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
	pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
	pt.setInt(8,uid);
	pt.setBoolean(9,true);

	pt.execute();
	
	con.commit();



	return "Receipt Voucher No :"+vr_no;


		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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

public String receiveMoneyForSupplierGoodsReturnNote(int org_id,int deal_id,Vector details,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();


	int vrtype	= 1;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0");
	pt.setString(19,"0");
	pt.execute();

	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);

	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	


	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	


	for(int i=0;i<details.size();i++)
		{
	Vector in = (Vector)details.elementAt(i);

	int grid 		= Integer.parseInt(in.elementAt(0).toString());
	double received		= Double.parseDouble(in.elementAt(1).toString());

	pt = con.prepareStatement("update acc_ph_goods_returns set isconfirmed = ?,amt_payable = amt_payable - ? where id = ?");
	pt.setBoolean(1,true);
	pt.setDouble(2,received);
	pt.setInt(3,grid);
	pt.executeUpdate();
	


	pt = con.prepareStatement("insert into acc_ph_supplier_preturns_debited values (null,?,?,?,?,?,?,?,?,?) ");
	pt.setInt(1,grid);
	pt.setDouble(2,received);
	pt.setBoolean(3,false);
	pt.setInt(4,0);
	pt.setInt(5,trans_id); //accounts Number
	pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
	pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
	pt.setInt(8,uid);
	pt.setBoolean(9,true);

	pt.execute();
	
	con.commit();



		}


	return "Receipt Voucher No :"+vr_no;


		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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

public String receiveMoneyForSupplierGoodsReturnNote_general(int org_id,int deal_id,Vector details,double total,int head_id,int purchase_head_id,int uid,int sesid,String narration,String date_db) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();


	int vrtype	= 1;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,deal_id);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);

	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
	pt.setString(2,year);
	pt.setString(3,month);
	pt.setString(4,day);
	pt.setString(5,day_week);
	pt.setString(6,day_month);
	pt.setString(7,day_year);
	pt.setString(8,week_year);
	pt.setString(9,week_month);

	pt.execute();
	


	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	


	for(int i=0;i<details.size();i++)
		{
		Vector in = (Vector)details.elementAt(i);

		int grid 		= Integer.parseInt(in.elementAt(0).toString());
		double received		= Double.parseDouble(in.elementAt(1).toString());

		pt = con.prepareStatement("update acc_gn_goods_returns set isconfirmed = ?,amt_payable = amt_payable - ? where id = ?");
		pt.setBoolean(1,true);
		pt.setDouble(2,received);
		pt.setInt(3,grid);
		pt.executeUpdate();
		


		pt = con.prepareStatement("insert into acc_gn_supplier_preturns_debited values (null,?,?,?,?,?,?,?,?,?) ");
		pt.setInt(1,grid);
		pt.setDouble(2,received);
		pt.setBoolean(3,false);
		pt.setInt(4,0);
		pt.setInt(5,trans_id); //accounts Number
		pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
		pt.setInt(8,uid);
		pt.setBoolean(9,true);

		pt.execute();
		
		con.commit();
		}

	return "Receipt Voucher No :"+vr_no;
		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
///////////////////////......................
public ResultSet getSuppliersHavingGoodsReturn(String start,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();

	 	pt = con.prepareStatement("select distinct a.id,a.name from ph_dealers a,acc_ph_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
		CachedRowSet crs = new CachedRowSetImpl();
		crs.populate(pt.executeQuery());	
		return crs ;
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
////////////////////....................

public ResultSet getSuppliersHavingGoodsReturn_general(String start,int org_id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

 	pt = con.prepareStatement("select distinct a.id,a.name from gn_dealers a,acc_gn_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0");
	pt.setInt(1,org_id);
	pt.setString(2,start+"%");
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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

public ResultSet getSuppliersReturnBills(int deal_id,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
 		pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_ph_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0");
		pt.setInt(1,deal_id);
		pt.setInt(2,org_id);
		CachedRowSet crs = new CachedRowSetImpl();
		crs.populate(pt.executeQuery());	
		return crs ;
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
//////////////////.................

public ResultSet getSuppliersReturnBills_general(int deal_id,int org_id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_gn_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0");
	pt.setInt(1,deal_id);
	pt.setInt(2,org_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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

public ResultSet getPurchaseHeads(int org_id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select distinct a.id,a.name from acc_config_head a,ph_config_stores b where a.id = b.purchase_head_id and b.org_id = ?");
	pt.setInt(1,org_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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
public ResultSet getPurchaseHeads_general(int org_id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select distinct a.id,a.name from acc_config_head a,gn_config_stores b where a.id = b.purchase_head_id and b.org_id = ?");
	pt.setInt(1,org_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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
////////////////................
public ResultSet getUnSubmittedBills_registration(int org_id,String user,String date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		if(date.trim().equals(""))
			{
			pt=con.prepareStatement("select c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name from rec_patient a,rec_patient_details b,(rec_bills c left join acc_config_head d on c.disc_id = d.id left join acc_config_head e on  e.id = c.debit_id),admin_users f  where a.id = b.pat_id and a.id = c.pat_id  and c.uid = f.id and c.is_submitted = ? and c.org_id = ? and f.name like ?");
			pt.setBoolean(1,false);
			pt.setInt(2,org_id);
			pt.setString(3,user+"%");
			CachedRowSet crs = new CachedRowSetImpl();
			crs.populate(pt.executeQuery());	
			return crs ;
			}
		else
			{
			pt=con.prepareStatement("select c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name from rec_patient a,rec_patient_details b,(rec_bills c left join acc_config_head d on c.disc_id = d.id left join acc_config_head e on  e.id = c.debit_id),admin_users f  where a.id = b.pat_id and a.id = c.pat_id  and c.uid = f.id and c.is_submitted = ? and c.org_id = ? and f.name like ? and date = ?");
			pt.setBoolean(1,false);
			pt.setInt(2,org_id);
			pt.setString(3,user+"%");
			pt.setString(4,date);
			CachedRowSet crs = new CachedRowSetImpl();
			crs.populate(pt.executeQuery());	
			return crs ;
			}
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
//////////////////......................
public int ins_registration_amt_collected(Vector vec,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

int period_id = 0;

pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
pt.setBoolean(3,false);
pt.setInt(4,org_id);
rs  =  pt.executeQuery();
if(rs.next())
	period_id = rs.getInt(1);
else
	return period_id;

int count = 0;

pt=con.prepareStatement("select count(*) from acc_cash_collected where is_receipts = ? and period_id = ? and acc_mod_id = ?");
pt.setBoolean(1,is_receipt);
pt.setInt(2,period_id);
pt.setInt(3,acc_mod_id);
rs = pt.executeQuery();
if(rs.next())
	count = rs.getInt(1);

count++;

String note_disp = "";

	if(is_receipt)
		note_disp = "R/"+code+count;
	else
		note_disp = "P/"+code+count;



pt=con.prepareStatement("insert into acc_cash_collected values(null,?,?,?,?,?,?,?,?,?,?)");
pt.setString(1,note_disp);
pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
pt.setInt(4,uid);
pt.setDouble(5,tot);
pt.setInt(6,org_id);
pt.setInt(7,acc_mod_id);
pt.setBoolean(8,is_receipt);
pt.setBoolean(9,false);
pt.setInt(10,period_id);
pt.execute();


int collection_id=0;
pt=con.prepareStatement("select max(id) from acc_cash_collected");
rs=pt.executeQuery();
if(rs.next())
	collection_id=rs.getInt(1);


for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update rec_bills set is_submitted = 1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
	pt.executeUpdate();
	
	}


	con.commit();
	
	return collection_id;
	}
 catch(Exception e)
	{
	System.out.println("Error "+e);
	con.rollback();
	return 0;
	//throw e;	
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
/////......
public ResultSet  getCollectionNotestoPost(int mod_id,int org_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.id,is_receipts,coll_note_no,date_format(a.date,'%d/%m/%y'),b.name,a.amt from acc_cash_collected a,admin_users b where a.uid = b.id and a.is_submitted = ? and a.acc_mod_id = ? and a.org_id = ?");
	pt.setBoolean(1,false);
	pt.setInt(2,mod_id);
	pt.setInt(3,org_id);

	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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

public ResultSet getRegistrationReceiptsHeadTotals(int coll_id ) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.name,sum(c.total),a.id from acc_config_head a,rec_config_acc_heads b,rec_bills c where a.id = b.head_id and  b.org_id = c.org_id and c.service_id = b.service_id  and c.collection_id = ? group by a.id");
	pt.setInt(1,coll_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public ResultSet getRegistrationReceiptsDiscountTotals(int coll_id)throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.name,sum(b.disc),a.id from acc_config_head a,rec_bills b where a.id = b.disc_id  and b.collection_id = ? group by a.name");
	pt.setInt(1,coll_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;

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
public ResultSet getRegistrationReceiptsDebitTotals(int coll_id)throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.name,sum(b.balance),a.id from acc_config_head a,rec_bills b where a.id = b.debit_id and b.collection_id = ? group by a.name");
	pt.setInt(1,coll_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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

public String completeAccountsPosting_Registration(double total,int head_id_chosen,double head_amt,int col_id,String type,String narration,int org_id,int uid,int sesid,String date_db) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();


	pt = con.prepareStatement("select id from acc_cash_collected where is_submitted = ? and id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,col_id);
	rs = pt.executeQuery();
	if(rs.next())
		return "Check Details";


	int vrtype	= 1;


	int period_id 	= 0;


	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;

	pt = con.prepareStatement("select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,col_id);
	pt.setInt(14,0);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);

	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	


	rs = getRegistrationReceiptsHeadTotals(col_id);

	while(rs.next())
		{

	double amt 	= rs.getDouble(2);
	int head_id	= rs.getInt(3);

	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,amt);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,amt);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	

		}

	rs = getRegistrationReceiptsDiscountTotals(col_id);

	while(rs.next())
		{

	double amt 	= rs.getDouble(2);
	int head_id	= rs.getInt(3);

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,amt);
	pt.setString(4,"Amount Discounted");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,amt);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	

		}

	rs = getRegistrationReceiptsDebitTotals(col_id);

	while(rs.next())
		{

	double amt 	= rs.getDouble(2);
	int head_id	= rs.getInt(3);

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,amt);
	pt.setString(4,"Amount Debited");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,amt);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	

		}

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id_chosen);
	pt.setDouble(3,head_amt);
	pt.setString(4,"Amount Recived");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,head_amt);
	pt.setInt(2,head_id_chosen);
	pt.executeUpdate();
	


	pt = con.prepareStatement("update acc_cash_collected set is_submitted =  ? where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,col_id);
	pt.executeUpdate();
	
con.commit();
	String code ="";

	pt = con.prepareStatement("select code from acc_config_vrtypes where vid = ?");
	pt.setInt(1,vrtype);
	rs = pt.executeQuery();
	if(rs.next())
		code = rs.getString(1);

	return code+" "+vr_no;


		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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

public ResultSet getUsageNotestoPost(int org_id)throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.id,a.damage_no,b.name,date_format(a.open_date,'%d/%m/%y'),c.name from gn_damages a,gn_config_stores b,admin_users c where a.store_id = b.id and a.uid = c.id and a.is_accounts_affected = ? and b.org_id = ?");
	pt.setBoolean(1,false);
	pt.setInt(2,org_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public ResultSet getCostTotalforUsageNote(int id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.name,c.cost*f.stock,a.id from acc_config_head a,acc_gn_store_cost_centres b,gn_batch c,gn_prods d,gn_generic e,gn_damages_details f,gn_damages  g where g.id = f.damage_id and f.batch_id = c.id and c.prods_id = d.id and d.generic_id = e.id and e.id = b.gen_id and b.head_id = a.id and g.id = ? group by a.id");
	pt.setInt(1,id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public ResultSet getPurchaseHeadByDamageId(int id) throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
 pt = con.prepareStatement("select a.name,a.id from acc_config_head a,gn_config_stores b,gn_damages c where c.store_id = b.id and b.purchase_head_id  = a.id and c.id = ?");
	pt.setInt(1,id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public String postUsageNoteIntoAccounts(int org_id,double total,int use_id,int uid,int sesid,String narration,String date_db)throws Exception
{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	 pt = con.prepareStatement("select id from gn_damages where is_accounts_affected = ? and id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,use_id);
	 rs = pt.executeQuery();
	if(rs.next())
		return "Done , Check Details";

	pt = con.prepareStatement("update gn_damages set is_accounts_affected = ? where id = ? ");
	pt.setBoolean(1,true);
	pt.setInt(2,use_id);
	pt.executeUpdate();
	


	int vrtype	= 9;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,0);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);


	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	

	int purchase_head_id = 0;

	pt = con.prepareStatement("select a.id from acc_config_head a,gn_config_stores b,gn_damages c where c.store_id = b.id and b.purchase_head_id  = a.id and c.id = ?");
	pt.setInt(1,use_id);
	rs = pt.executeQuery();
	if(rs.next())
		purchase_head_id = rs.getInt(1);

	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,purchase_head_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,purchase_head_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("select a.name,c.cost*f.stock,a.id from acc_config_head a,acc_gn_store_cost_centres b,gn_batch c,gn_prods d,gn_generic e,gn_damages_details f,gn_damages  g where g.id = f.damage_id and f.batch_id = c.id and c.prods_id = d.id and d.generic_id = e.id and e.id = b.gen_id and b.head_id = a.id and g.id = ? group by a.id");
	pt.setInt(1,use_id);
	rs = pt.executeQuery();

	while(rs.next())
		{
	int head_id = 	rs.getInt(3);

	double val  =   rs.getDouble(2);

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,head_id);
	pt.setDouble(3,val);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,val);
	pt.setInt(2,head_id);
	pt.executeUpdate();
	
	con.commit();

		}//end of while loop


	return "Usage Voucher No :"+vr_no;

		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
public ResultSet getCompanyReceiptNotestoPost(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();

		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_receipt_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ?");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
	
		CachedRowSet crs = new CachedRowSetImpl();
		crs.populate(pt.executeQuery());	
		return crs ;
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
/////////////..............

public String postCompanyReceiptNotesIntoAccounts(int org_id,double total,int id,int db_id,int cr_id,int uid,int sesid,String narration,String date_db) throws Exception
{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
	
		con						= util.DBConnectionManager.getConnectionFromPool();
		
		
		
		pt = con.prepareStatement("select id from acc_company_receipt_note where id = ? and is_submitted_in_accounts = ?");
		pt.setInt(1,id);
		pt.setBoolean(2,true);
		rs = pt.executeQuery();
		if(rs.next())
			return "Note Already Confirmed";
		
		pt = con.prepareStatement("update acc_company_receipt_note  set is_submitted_in_accounts = ? where id = ?");
		pt.setBoolean(1,true);
		pt.setInt(2,id);
		pt.executeUpdate();
		
		int vrtype	= 1;		
		int period_id 	= 0;
		
	
			
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
		pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
		pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
		pt.setBoolean(3,false);
		pt.setInt(4,org_id);
		rs  =  pt.executeQuery();
		if(rs.next())
			period_id = rs.getInt(1);		
		else
			return "Failed";
		
		int vr_no = 0;
		
		pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
		pt.setInt(1,period_id);
		pt.setInt(2,vrtype);
		pt.setInt(3,org_id);
		rs  =  pt.executeQuery();
		if(rs.next())
			vr_no = rs.getInt(1);
		
		vr_no++;
		
		pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
		pt.setInt(1,vrtype);
		pt.setInt(2,vr_no);
		pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
		pt.setString(4,date_db);
		pt.setInt(5,uid);
		pt.setBoolean(6,true);
		pt.setInt(7,sesid);
		pt.setInt(8,0);
		pt.setDouble(9,total);
		pt.setString(10,narration);
		pt.setInt(11,org_id);
		pt.setInt(12,period_id);
		pt.setInt(13,0);
		pt.setInt(14,0);
		pt.setInt(15,0);
		pt.setInt(16,0);
		pt.setInt(17,0);
		pt.setInt(18,0);
		pt.setInt(19,0);
		pt.execute();
		
		int trans_id = 0;
		
		pt = con.prepareStatement("select max(id) from acc_trans");
		rs  = pt.executeQuery();
		if(rs.next())
			trans_id =  rs.getInt(1);
		
		StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");
		
		int yy			=	Integer.parseInt(stk.nextToken());
		int mm			=	Integer.parseInt(stk.nextToken());
		int dd			=	Integer.parseInt(stk.nextToken());
		
		Calendar cal		= 	new GregorianCalendar();
		cal.set(yy,mm-1,dd);
		
		java.util.Date date	=	cal.getTime();
		
		String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
		String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
		String day	  = new java.text.SimpleDateFormat ("dd").format(date);
		String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
		String day_year   = new java.text.SimpleDateFormat ("D").format(date);
		String day_month  = new java.text.SimpleDateFormat ("F").format(date);
		String week_year  = new java.text.SimpleDateFormat ("w").format(date);
		String week_month = new java.text.SimpleDateFormat ("W").format(date);
		
		
		
		pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
		pt.setInt(1,(int)trans_id);
		pt.setString(2,year);
		pt.setString(3,month);
		pt.setString(4,day);
		pt.setString(5,day_week);
		pt.setString(6,day_month);
		pt.setString(7,day_year);
		pt.setString(8,week_year);
		pt.setString(9,week_month);
		pt.execute();
		
		pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
		pt.setInt(1,trans_id);
		pt.setInt(2,cr_id);
		pt.setDouble(3,total);
		pt.setString(4,"Amount Received");
		pt.execute();
		
		pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
		pt.setDouble(1,total);
		pt.setInt(2,cr_id);
		pt.executeUpdate();
		
		pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
		pt.setInt(1,trans_id);
		pt.setInt(2,db_id);
		pt.setDouble(3,total);
		pt.setString(4,"Amount Purchased");
		pt.execute();
		
		pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
		pt.setDouble(1,total);
		pt.setInt(2,db_id);
		pt.executeUpdate();
		
		con.commit();
		
		return "Receipt Voucher No :"+vr_no;
		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
//////////////////...............

public ResultSet getCompanyPaymentNotestoPost(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
	
		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_payment_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ?");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
		CachedRowSet crs = new CachedRowSetImpl();
		crs.populate(pt.executeQuery());	
		return crs ;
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
///////////////.................

public String postCompanyPaymentNotesIntoAccounts(int org_id,double total,int id,int db_id,int cr_id,int uid,int sesid,String narration,String date_db) throws Exception
{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	 pt = con.prepareStatement("select id from acc_company_payment_note where id = ? and is_submitted_in_accounts = ?");
	pt.setInt(1,id);
	pt.setBoolean(2,true);
	rs = pt.executeQuery();
	if(rs.next())
		return "Note Already Confirmed";

	pt = con.prepareStatement("update acc_company_payment_note  set is_submitted_in_accounts = ? where id = ?");
	pt.setBoolean(1,true);
	pt.setInt(2,id);
	pt.executeUpdate();
	

	int vrtype	= 4;

	int period_id 	= 0;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);

	else
		return "Failed";

	int vr_no = 0;


	pt = con.prepareStatement("  select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	pt.setInt(1,period_id);
	pt.setInt(2,vrtype);
	pt.setInt(3,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		vr_no = rs.getInt(1);

	vr_no++;


	pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
	pt.setInt(1,vrtype);
	pt.setInt(2,vr_no);
	pt.setDate(3,new java.sql.Date(System.currentTimeMillis() ));
	pt.setString(4,date_db);
	pt.setInt(5,uid);
	pt.setBoolean(6,true);
	pt.setInt(7,sesid);
	pt.setInt(8,0);
	pt.setDouble(9,total);
	pt.setString(10,narration);
	pt.setInt(11,org_id);
	pt.setInt(12,period_id);
	pt.setInt(13,0);
	pt.setInt(14,0);
	pt.setInt(15,0);
	pt.setInt(16,0);
	pt.setInt(17,0);
	pt.setString(18,"0000-00-00");
	pt.setString(19,"00:00:00");
	pt.execute();
	


	int trans_id = 0;

	pt = con.prepareStatement("select max(id) from acc_trans");
	rs  = pt.executeQuery();
	if(rs.next())
		trans_id =  rs.getInt(1);


	StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");

	int yy			=	Integer.parseInt(stk.nextToken());
	int mm			=	Integer.parseInt(stk.nextToken());
	int dd			=	Integer.parseInt(stk.nextToken());

	Calendar cal		= 	new GregorianCalendar();
	cal.set(yy,mm-1,dd);

	java.util.Date date	=	cal.getTime();


	String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
	String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
	String day	  = new java.text.SimpleDateFormat ("dd").format(date);
	String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
	String day_year   = new java.text.SimpleDateFormat ("D").format(date);
	String day_month  = new java.text.SimpleDateFormat ("F").format(date);
	String week_year  = new java.text.SimpleDateFormat ("w").format(date);
	String week_month = new java.text.SimpleDateFormat ("W").format(date);



	pt = con.prepareStatement("insert into acc_trans_details values(null,?,?,?,?,?,?,?,?,?)");
	pt.setInt(1,(int)trans_id);
        pt.setString(2,year);
        pt.setString(3,month);
        pt.setString(4,day);
        pt.setString(5,day_week);
        pt.setString(6,day_month);
        pt.setString(7,day_year);
        pt.setString(8,week_year);
        pt.setString(9,week_month);

	pt.execute();
	



	pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,cr_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Received");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,cr_id);
	pt.executeUpdate();
	

	pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
	pt.setInt(1,trans_id);
	pt.setInt(2,db_id);
	pt.setDouble(3,total);
	pt.setString(4,"Amount Purchased");
	pt.execute();
	

	pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
	pt.setDouble(1,total);
	pt.setInt(2,db_id);
	pt.executeUpdate();
	
	con.commit();

	return "Payment Voucher No :"+vr_no;

		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
		con.rollback();
		throw e;	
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
public Vector getIncomeHeads(int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec = new Vector();
	 pt = con.prepareStatement("select a.id,a.name from acc_config_head a,acc_config_maj_types b where a.type_id = b.id and b.class=? and a.org_id=?");
	pt.setString(1,"I");
	pt.setInt(2,org_id);
	 rs = pt.executeQuery();
	while(rs.next())
		{
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(rs.getString(2));
		vec.addElement(sub);
		}
	return vec;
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
public Vector getExpenseHeads(int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec = new Vector();
	 pt = con.prepareStatement("select a.id,a.name from acc_config_head a,acc_config_maj_types b where a.type_id = b.id and b.class=? and a.org_id=?");
	pt.setString(1,"E");
	pt.setInt(2,org_id);
	rs = pt.executeQuery();
	while(rs.next())
		{
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(rs.getString(2));
		vec.addElement(sub);
		}
	return vec;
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
public Hashtable getMonthlyDetails(int head_id,int year)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
Hashtable hash = new Hashtable();
double db_amt=0;
double cr_amt=0;
double tot=0;
	for(int i=1;i<13;i++)
		{
	pt = con.prepareStatement("select sum(a.amt) from acc_trans_db a,acc_trans b,acc_trans_details c,acc_config_head d where a.tid=b.id and b.id = c.trans_id and a.headid=d.id and a.headid=? and c.year=? and c.month=?");
	pt.setInt(1,head_id);
	pt.setInt(2,year);
	pt.setInt(3,i);
	rs = pt.executeQuery();
	if(rs.next())
		{
		db_amt = rs.getDouble(1);
		}
	pt = con.prepareStatement("select sum(a.amt) from acc_trans_cr a,acc_trans b,acc_trans_details c,acc_config_head d where a.tid=b.id and b.id = c.trans_id and a.headid=d.id and a.headid=? and c.year=? and c.month=?");
	pt.setInt(1,head_id);
	pt.setInt(2,year);
	pt.setInt(3,i);
	rs = pt.executeQuery();
	if(rs.next())
		{
		cr_amt = rs.getDouble(1);
		}

	double diff = db_amt - cr_amt;
	tot+=diff;
	hash.put(i+"",diff+"");
		}

	hash.put("13",tot+"");

return hash;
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
public String getheadName(int head_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select name from acc_config_head where id=?");
	pt.setInt(1,head_id);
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
public ResultSet get_all_heads(int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select id,name from acc_config_head where org_id=?");
	pt.setInt(1,org_id);
	
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public ResultSet get_org_period(int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select b.id,b.period_start,b.period_end from acc_config_organisation a,acc_config_org_periods b where b.orgid=a.id and b.is_period_closed=0 and b.orgid=?");
	pt.setInt(1,org_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
public ResultSet getPatDue(int org_id,String date1,String date2)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select b.name,b.display_number,sum(a.due),sum(a.pending_amt),a.pat_id from acc_pat_due a,rec_patient b,admin_users c where b.id=a.pat_id and a.uid=c.id and pending_amt!=0 and a.org_id=? and a.date between ? and ? group by a.pat_id order by b.display_number");
	pt.setInt(1,org_id);
	pt.setString(2,date1);
	pt.setString(3,date2);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////.......................
public ResultSet getPatBills(int org_id,String date1,String date2)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select b.name,b.display_number,sum(a.total),a.pat_id from acc_pat_pay_receipts a, rec_patient b where b.id=a.pat_id  and a.org_id=? and a.date between ? and ? group by a.pat_id order by b.display_number");
	pt.setInt(1,org_id);
	pt.setString(2,date1);
	pt.setString(3,date2);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
/////////////............................

public ResultSet getPatDueDetails(int org_id,String date1,String date2,int pat_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	pt = con.prepareStatement("select a.bill_no,a.due,a.pending_amt,date_format(a.date,'%d/%m/%Y'),a.time,b.name from acc_pat_due a,admin_users b where a.org_id=? and a.date between ? and ? and a.pat_id=? and a.uid=b.id and pending_amt!=0 order by a.date");
	pt.setInt(1,org_id);
	pt.setString(2,date1);
	pt.setString(3,date2);
	pt.setInt(4,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
//////////............................
public ResultSet getPatBillsDetails(int org_id,String date1,String date2,int pat_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select bill_display,date_format(date,'%d/%m/%Y'), time from acc_pat_pay_receipts  where org_id=? and date between ? and ? and pat_id=? order by date");
	pt.setInt(1,org_id);
	pt.setString(2,date1);
	pt.setString(3,date2);
	pt.setInt(4,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
//////////...........................

public Vector getPharmaSaleHeads(int disp_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec = new Vector();
	pt = con.prepareStatement("select a.id,a.name from acc_config_head a,ph_config_stores b where a.id = b.sales_head_id and b.id=? and b.org_id=a.org_id");
	pt.setInt(1,disp_id);
	rs = pt.executeQuery();
	while(rs.next())
		{
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(rs.getString(2));
		vec.addElement(sub);
		}
	return vec;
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
public Vector getUserDebitHeadTotals_pharma(int uid,int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
double tot=0;
	Vector vec = new Vector();
	pt = con.prepareStatement("select sum(paid) from ph_bills where uid=? and org_id=? and is_submitted=0");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	if(rs.next())
		{
		double amt=rs.getDouble(1);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement("Counter Cash");
		sub.addElement(amt+"");
		vec.addElement(sub);
		}

	pt=con.prepareStatement("select b.name,sum(a.disc) from ph_bills a,acc_config_head b where a.disc_id=b.id and a.is_submitted=0 and a.uid=? and a.org_id=? group by a.disc_id");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	while(rs.next())
		{
		double amt=rs.getDouble(2);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(amt+"");
		vec.addElement(sub);
		}
	pt=con.prepareStatement("select b.name,sum(a.balance) from ph_bills a,acc_config_head b where a.debit_id=b.id and a.is_submitted=0 and a.uid=? and a.org_id=? group by a.debit_id");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	while(rs.next())
		{
		double amt=rs.getDouble(2);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(amt+"");
		vec.addElement(sub);
		}
	Vector sub=new Vector();
	sub.addElement("Collection");
	sub.addElement(tot+"");
	vec.addElement(sub);

	return vec;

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
//////////................
public Vector getUserDebitHeadTotals_pharma1(int uid,int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
double tot=0;
	Vector vec = new Vector();
	pt = con.prepareStatement("select sum(paid) from ph_bills_returns where uid=? and org_id=? and is_submitted=0");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	if(rs.next())
		{
		double amt=rs.getDouble(1);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement("Counter Cash");
		sub.addElement(amt+"");
		vec.addElement(sub);
		}

	pt=con.prepareStatement("select b.name,sum(a.disc) from ph_bills_returns a,acc_config_head b where a.disc_id=b.id and a.is_submitted=0 and a.uid=? and a.org_id=? group by a.disc_id");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	while(rs.next())
		{
		double amt=rs.getDouble(2);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(amt+"");
		vec.addElement(sub);
		}
	pt=con.prepareStatement("select b.name,sum(a.balance) from ph_bills_returns a,acc_config_head b where a.debit_id=b.id and a.is_submitted=0 and a.uid=? and a.org_id=? group by a.debit_id");
	pt.setInt(1,uid);
	pt.setInt(2,org_id);
	rs=pt.executeQuery();
	while(rs.next())
		{
		double amt=rs.getDouble(2);
		tot+=amt;
		Vector sub = new Vector();
		sub.addElement(rs.getString(1));
		sub.addElement(amt+"");
		vec.addElement(sub);
		}
	Vector sub=new Vector();
	sub.addElement("Collection");
	sub.addElement(tot+"");
	vec.addElement(sub);

	return vec;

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
///////////................
public String getAge(java.sql.Date dob)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	long diff = System.currentTimeMillis()-dob.getTime();

	double days = diff/(24*3600000);

	days = Math.ceil(days);
//System.out.println("Days:"+days);
	if(days<123)
		return new Double(days).toString()+" Days";
	else if( days< ((3650/2)+2) )
		{
		int totalmonths =(int) days/30;

		int years = totalmonths/12;
		int remain_months = totalmonths % 12;
		String summary = "";

		if(years>0)
			summary += years +"Yrs ";

		if(remain_months>0)
			summary += remain_months +"Months";

		return summary;
		}

	else
		{
		return new Integer((int)(days/365)).toString()+" Years";
		}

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

public Vector getPatientDetails(String reg_no)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();

	pt=con.prepareStatement("select a.id,a.name,b.dob,b.sex from rec_patient a,rec_patient_details b where a.id=b.pat_id and a.display_number=?");
	pt.setString(1,reg_no);
	rs=pt.executeQuery();
	if(rs.next())
		{
		vec.addElement(rs.getString(1));
		vec.addElement(rs.getString(2));
		vec.addElement(getAge(rs.getDate(3)));
		vec.addElement(rs.getString(4));
		}
	else
		{
		vec.addElement("");
		vec.addElement("");
		vec.addElement("");
		vec.addElement("");
		}
	return vec;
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
///////////....................
public Vector getTotalPatientBills(String pat_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();

	pt=con.prepareStatement("select sum(b.total) from rec_patient a, rec_bills b where a.id=b.pat_id and pat_id =? and paid=0 ");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	pt = con.prepareStatement("select sum(b.total) from rec_patient a,ph_bills b where a.id=b.pat_id and paid=0 and pat_id =?");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	pt=con.prepareStatement("select sum(b.total) from rec_patient a,ip_bills b where a.id=b.pat_id and paid=0 and pat_id =?");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	return vec;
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
////////////////..................................................
public ResultSet getConsultationDetails(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,display_number from rec_patient a,rec_bills b where a.id=b.pat_id and pat_id =? and paid=0");
	pt.setString(1,pat_id);
	//pt.setInt(2,acc_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////..................................................
public ResultSet getPharmacyBillDetails(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,bill_display from rec_patient a,ph_bills b where a.id=b.pat_id and pat_id =?");
	pt.setString(1,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////..................................................
public ResultSet getIpBillDetails(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,bill_display from rec_patient a,ip_bills b where a.id=b.pat_id and pat_id =?");
	pt.setString(1,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////.................................................
public ResultSet getIpBillDetailsNoWise(String pat_id,String bill_disp) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,bill_display,particulars,amt from rec_patient a,ip_bills b,ser_ip_pat_bill_contents c where b.bill_id =c.bill_id and a.id=b.pat_id and pat_id =? and bill_display=?");
	pt.setString(1,pat_id);
	pt.setString(2,bill_disp);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////.................................................
public ResultSet getPharmacyBillWiseDetails(String pat_id,String display_no) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select c.total,b.date,bill_display,e.name,display_number from rec_patient a,ph_bills b,ph_bills_order_details c,ph_batch d,ph_prods e where e.id=d.prods_id and c.batch_id=d.id and a.id=b.pat_id and b.order_id=c.order_id and pat_id =? and bill_display=?");
	pt.setString(1,pat_id);
	pt.setString(2,display_no);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////...........
public Vector getCompanyWisePatientBills(String pat_id,int head_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();

	pt=con.prepareStatement("select sum(b.total),c.id from rec_patient a, rec_bills b,acc_company_account_receivables c where c.pat_id=a.id and c.bill_id=b.id and a.id=b.pat_id and c.pat_id =? and c.head_id=? group by a.id");
	pt.setString(1,pat_id);
	pt.setInt(2,head_id);
	rs=pt.executeQuery();
	if(rs.next())
	{
		vec.addElement(rs.getString(1));
		vec.addElement(rs.getString(2));
	}
	else
	{
	vec.addElement("");	
		vec.addElement("");	
	}

	pt = con.prepareStatement("select sum(b.total),c.id from rec_patient a,ph_bills b, acc_company_account_receivables c where c.pat_id=a.id and c.bill_id=b.id and a.id=b.pat_id and c.pat_id =? and c.head_id=? group by a.id");
	pt.setString(1,pat_id);
	pt.setInt(2,head_id);
	rs=pt.executeQuery();
	if(rs.next())
	{

		vec.addElement(rs.getString(1));
		vec.addElement(rs.getString(2));
		}
		else
		{
			vec.addElement("");
				vec.addElement("");	
			}

	pt=con.prepareStatement("select sum(b.total),c.id from rec_patient a,ip_bills b,acc_company_account_receivables c where a.id=b.pat_id and c.bill_id=b.id and a.id= b.pat_id and c.pat_id =? and c.head_id=? group by a.id");
	pt.setString(1,pat_id);
	pt.setInt(2,head_id);
	rs=pt.executeQuery();
	if(rs.next())
		{	
		vec.addElement(rs.getString(1));
		vec.addElement(rs.getString(2));
		}
		else
		{
			vec.addElement("");
				vec.addElement("");	
			}
	return vec;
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
////////////////........................
public ResultSet getAccPharmacyBillDetails(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,bill_display,display_number from rec_patient a,ph_bills b, acc_company_account_receivables c where c.pat_id=a.id and c.bill_id=b.id and a.id=b.pat_id and c.pat_id =?");
	pt.setString(1,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
///////////......................
public Vector getCompanyWisePatientBills(int head_id,String date1,String date2)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();
		double rec=0;
			pt=con.prepareStatement("select sum(b.total) from rec_patient a, rec_bills b,acc_company_account_receivables c where a.id=b.pat_id and b.pat_id =c.pat_id and c.head_id=? and c.date between ? and ? group by a.id and c.date");
			pt.setInt(1,head_id);
			pt.setString(2,date1);
			pt.setString(3,date2);
			rs=pt.executeQuery();
			if(rs.next())
			{
				rec=rs.getDouble(1);
			vec.addElement(rec+"");
			}
			else
			{		
			vec.addElement("0");	
			}

		double pharm=0;
			pt = con.prepareStatement("select sum(b.total) from rec_patient a,ph_bills b,acc_company_account_receivables c where a.id=b.pat_id and b.pat_id =c.pat_id and c.head_id=? and c.date between ? and ?  group by a.id and c.date");
			pt.setInt(1,head_id);
			pt.setString(2,date1);
			pt.setString(3,date2);
			rs=pt.executeQuery();
			if(rs.next())
			{
				pharm=rs.getDouble(1);
			vec.addElement(pharm+"");
			}
			else
			{
			vec.addElement("0");
			}


		double lab=0;
			pt = con.prepareStatement("select sum(b.total) from rec_patient a,lab_bills b,acc_company_account_receivables c where a.id=b.pat_id and b.pat_id =c.pat_id and c.head_id=? and c.date between ? and ? group by a.id and c.date");
			pt.setInt(1,head_id);
			pt.setString(2,date1);
			pt.setString(3,date2);
			rs=pt.executeQuery();
			if(rs.next())
			{	
				lab=rs.getDouble(1);
			vec.addElement(lab+"");
			}
			else
			{
			vec.addElement("0");
			}

/*
		double ip=0;
			pt = con.prepareStatement("");
			pt.setInt(1,head_id);
			rs=pt.executeQuery();
			if(rs.next())
				ip=rs.getDouble(1);
		vec.addElement(ip+"");


	double oper=0;
		pt = con.prepareStatement("select sum(b.total) from rec_patient a,ph_bills b where a.id=b.pat_id and pat_id =?");
		pt.setInt(1,head_id);
		rs=pt.executeQuery();
			if(rs.next())
		 oper=rs.getDouble(1);

	 vec.addElement(oper+"");



	double ip=0;
	pt=con.prepareStatement("select sum(b.total) from rec_patient a,ip_bills b where a.id=b.pat_id and pat_id =?");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		ip=rs.getDouble(1);
		vec.addElement(ip+"");
	*/
	return vec;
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
//////////...................
public Vector getGeneralDetails(String pat_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec1=new Vector();
	pt=con.prepareStatement("select a.display_number_2,a.name1,d.name,b.time,c.paid,e.name,f.name,a.dob,a.sex,g.name,h.name,i.name from rec_patient_details a,rec_config_msc_consultants e,rec_config_msc_departments f,rec_config_ad_village d,rec_config_ad_taluk g,rec_config_ad_district h,rec_config_ad_state i,(rec_patient_opvisits b left join rec_bills c on b.pat_id=c.pat_id and c.visit_id=b.id) where a.pat_id = b.pat_id and b.doctor_id=e.id and b.service_id=f.id and a.village_id = d.id and a.taluk_id=g.id and a.district_id=h.id and a.state_id=i.id  and b.pat_id=? ");
	pt.setString(1,pat_id);
	 rs=pt.executeQuery();
	if(rs.next())
		{
		vec1.addElement(rs.getString(1));			///OP Number		--->0
		vec1.addElement(rs.getString(2));			///Patient Name		--->1
		vec1.addElement(rs.getString(3));			///Village Name		--->2
		vec1.addElement(rs.getString(4));			///Visit Time		--->3
		vec1.addElement(rs.getString(5));			///Bill Amt			--->4
		vec1.addElement(rs.getString(6));			///Consultant		--->5
		vec1.addElement(rs.getString(7));			///Department		--->6
		vec1.addElement(getAge(rs.getDate(8)));		///Age				--->7
		vec1.addElement(rs.getString(9));			///Sex				--->8
		vec1.addElement(rs.getString(10));			///Taluk			--->9
		vec1.addElement(rs.getString(11));			///District			--->10
		vec1.addElement(rs.getString(12));			///State			--->11
		}
	return vec1;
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
//////////////////..............
public Vector getTotalBillsParticular(String pat_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();

	pt=con.prepareStatement("select sum(b.total) from rec_patient a, rec_bills b where a.id=b.pat_id and pat_id =? ");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	pt = con.prepareStatement("select sum(b.total) from rec_patient a,ph_bills b where a.id=b.pat_id  and pat_id =?");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	pt=con.prepareStatement("select sum(b.total) from rec_patient a,ip_bills b where a.id=b.pat_id and pat_id =?");
	pt.setString(1,pat_id);
	rs=pt.executeQuery();
	if(rs.next())
		vec.addElement(rs.getString(1));

	return vec;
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
////////////////..................................................
public ResultSet getTotalBillConsultation(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,display_number from rec_patient a,rec_bills b where a.id=b.pat_id and pat_id =?");
	pt.setString(1,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////..................................................
////////////////..................................................
public ResultSet getCompanyWiseIpBillDetails(String pat_id) throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.total,b.date,bill_display from rec_patient a,ip_bills b,acc_company_account_receivables c where c.bill_id=b.id and a.id=b.pat_id and b.pat_id =?");
	pt.setString(1,pat_id);
	CachedRowSet crs = new CachedRowSetImpl();
	crs.populate(pt.executeQuery());	
	return crs ;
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
////////////////..............................
/*public Vector getUnSubmittedRegBillsToday(int org_id,String user)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		pt=con.prepareStatement("select c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name from rec_patient a,rec_patient_details b,(rec_bills c left join acc_config_head d on c.disc_id = d.id left join acc_config_head e on  e.id = c.debit_id),admin_users f  where a.id = b.pat_id and a.id = c.pat_id  and c.uid = f.id and c.is_submitted = ? and c.org_id = ? and f.name like ? and date = current_date");
		pt.setBoolean(1,false);
		pt.setInt(2,org_id);
		pt.setString(3,user+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
			vec1.addElement(rs.getString(12));
			vec1.addElement(rs.getString(13));
			vec.addElement(vec1);
			}
			
		return vec ;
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
	}*/
	
public Vector getUnSubmittedRegBillsToday(int org_id,String user)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		pt=con.prepareStatement("SELECT c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name FROM rec_patient a,rec_patient_details b,rec_bills c LEFT OUTER JOIN acc_config_head d ON c.disc_id = d.id LEFT OUTER JOIN acc_config_head e ON  e.id = c.debit_id,admin_users f  WHERE a.id = b.pat_id AND a.id = c.pat_id  AND c.uid = f.id AND c.is_submitted = ? AND c.org_id = ? AND c.is_cancelled=0 AND f.name LIKE ? AND c.date = CURRENT_DATE");
		pt.setBoolean(1,false);
		pt.setInt(2,org_id);
		pt.setString(3,user+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
			vec1.addElement(rs.getString(12));
			vec1.addElement(rs.getString(13));
			vec.addElement(vec1);
			}
			
		return vec ;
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
	
//////////////////......................
public Vector getUnSubmittedOlderRegBills(int org_id,String user,String date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		if(date.trim().equals(""))
			{
			pt=con.prepareStatement("SELECT c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name,DATE_FORMAT(c.date,'%d/%m/%Y') FROM rec_patient a,rec_patient_details b,rec_bills c LEFT OUTER JOIN acc_config_head d ON c.disc_id = d.id LEFT OUTER JOIN acc_config_head e ON  e.id = c.debit_id,admin_users f  WHERE a.id = b.pat_id AND a.id = c.pat_id  AND c.uid = f.id AND c.is_cancelled=0 AND c.is_submitted = ? AND c.org_id = ? AND f.name LIKE ? AND DATE < CURRENT_DATE ORDER BY DATE");
			pt.setBoolean(1,false);
			pt.setInt(2,org_id);
			pt.setString(3,user+"%");
			rs = pt.executeQuery();
			while(rs.next())
				{
				Vector vec1	= new Vector();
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
				vec1.addElement(rs.getString(12));
				vec1.addElement(rs.getString(13));
				vec1.addElement(rs.getString(14));
				vec.addElement(vec1);
				}
			}
		else
			{
			StringTokenizer stk	= new StringTokenizer(date,"-");
			int year	= Integer.parseInt(stk.nextToken());
			int month	= Integer.parseInt(stk.nextToken());
			int day		= Integer.parseInt(stk.nextToken());
			
			Calendar cal = new GregorianCalendar();
		  	cal.set(year,month-1,day);
		  	cal.add(Calendar.DATE,-1);
		  	String prev_date	= new java.text.SimpleDateFormat ("yyyy/MM/dd").format(cal.getTime());
  	
			pt=con.prepareStatement("select c.id,f.name,a.display_number,b.name1,b.name2,c.bill_display,c.total,c.disc,d.name,c.pay,c.paid,c.balance,e.name,date_format(c.date,'%d/%m/%Y') from rec_patient a,rec_patient_details b,rec_bills c left outer join acc_config_head d on c.disc_id = d.id left outer join acc_config_head e on  e.id = c.debit_id,admin_users f  where a.id = b.pat_id and a.id = c.pat_id  and c.uid = f.id and c.is_cancelled=0 and c.is_submitted = ? and c.org_id = ? and f.name like ? and (date = ? and time>'16:00:00' or date = ? and time<='16:00:00') order by date");
			pt.setBoolean(1,false);
			pt.setInt(2,org_id);
			pt.setString(3,user+"%");
			pt.setString(4,prev_date);
			pt.setString(5,date);
			rs = pt.executeQuery();
			while(rs.next())
				{
				Vector vec1	= new Vector();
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
				vec1.addElement(rs.getString(12));
				vec1.addElement(rs.getString(13));
				vec1.addElement(rs.getString(14));
				vec.addElement(vec1);
				}
			}
			
		return vec ;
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

//////////////////......................

public Vector getCompanyOlderReceiptNotes(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec		= new Vector();

		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_receipt_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ? and a.date != current_date");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
		rs	= pt.executeQuery();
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
/////////////..............

public Vector getCompanyReceiptNotesToday(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec		= new Vector();

		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_receipt_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ? and a.date = current_date");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
		rs	= pt.executeQuery();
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
/////////////..............

public Vector getPharmaReturnOlderBills(String start,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
	 	pt = con.prepareStatement("select distinct a.id,a.name from ph_dealers a,acc_ph_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0 and b.date != current_date");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec.addElement(vec1);
			}
			
		return vec;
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
////////////////////....................

public Vector getPharmaReturnBillsToday(String start,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
	 	pt = con.prepareStatement("select distinct a.id,a.name from ph_dealers a,acc_ph_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0 and b.date = current_date");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec.addElement(vec1);
			}
			
		return vec;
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
////////////////////....................

public Vector getPharmaSuppliersReturnOlderBills(int deal_id,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
 		pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_ph_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0 and a.date != current_date");
		pt.setInt(1,deal_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();	
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
//////////////////////////////////////////////////////////////////////////////////////////
public Vector getPharmaSuppliersReturnBillsToday(int deal_id,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
 		pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_ph_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0 and a.date = current_date");
		pt.setInt(1,deal_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();	
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
//////////////////.................

public Vector getGeneralReturnOlderBills(String start,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
	 	pt = con.prepareStatement("select distinct a.id,a.name from gn_dealers a,acc_gn_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0 and b.date != current_date");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec.addElement(vec1);
			}
			
		return vec;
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
////////////////////....................

public Vector getGeneralReturnBillsToday(String start,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
	 	pt = con.prepareStatement("select distinct a.id,a.name from gn_dealers a,acc_gn_goods_returns b where a.id = b.deal_id and b.org_id = ? and a.name like ? and  b.amt_payable > 0 and b.date = current_date");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec.addElement(vec1);
			}
			
		return vec;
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
////////////////////....................

public Vector getGeneralSuppliersReturnOlderBills(int deal_id,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
 		pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_gn_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0 and a.date != current_date");
		pt.setInt(1,deal_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();	
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
//////////////////.................
public Vector getGeneralSuppliersReturnBillsToday(int deal_id,int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
 		pt = con.prepareStatement("select a.id,a.return_no,date_format(a.date,'%d/%m/%Y'),b.name,a.total,a.amt_payable from acc_gn_goods_returns a,admin_users b where a.uid = b.id and a.deal_id = ? and a.org_id = ? and amt_payable > 0 and a.date = current_date");
		pt.setInt(1,deal_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();	
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
//////////////////.................

public Vector getCompanyPaymentPendingNotes(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_payment_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ? and a.date != current_date");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
///////////////.................

public Vector getCompanyPaymentNotesToday(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
		pt = con.prepareStatement("select a.id,a.note_no,b.name,a.date,c.name,a.total,a.head_id from acc_company_payment_note a,acc_config_head b,admin_users c where a.head_id = b.id and a.uid = c.id and a.org_id = ? and a.is_submitted_in_accounts = ? and a.date = current_date");
		pt.setInt(1,org_id);
		pt.setBoolean(2,false);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
///////////////.................
public Vector get_vouchers() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
	   	con			= util.DBConnectionManager.getConnectionFromPool();
		Vector vec 	= new Vector();
			
		pt  = con.prepareStatement("SELECT a.id,a.cash_voucher_no,b.name,a.voucher_amt,a.narration,c.name,DATE_FORMAT(a.entry_date,'%d-%m-%Y') FROM cash_vouchers a,acc_config_head b,admin_users c WHERE a.cash_head_id=b.id  AND a.entry_uid=c.id AND a.is_approved_1=0 and a.is_rejected_1 = 0");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
			sub.addElement(rs.getString(2));
			sub.addElement(rs.getString(3));
			sub.addElement(rs.getString(4));
			sub.addElement(rs.getString(5));
			sub.addElement(rs.getString(6));
			sub.addElement(rs.getString(7));
			sub.addElement("0");
			vec.addElement(sub);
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
//////////////...................
public Vector get_vouchers_2() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
	   	con			= util.DBConnectionManager.getConnectionFromPool();
		Vector vec 	= new Vector();

		//pt  = con.prepareStatement("SELECT a.id,a.cash_voucher_no,b.name,a.voucher_amt,a.narration,c.name,DATE_FORMAT(a.entry_date,'%d-%m-%Y'),d.name,DATE_FORMAT(a.approved_date_1,'%d-%m-%Y') FROM cash_vouchers a,cash_config_head b,admin_users c,admin_users d WHERE a.cash_head_id=b.id AND a.entry_uid=c.id AND a.approved_uid_1=d.id AND a.is_approved_1=1 AND a.is_approved_2=0");
		pt  = con.prepareStatement("SELECT a.id,a.cash_voucher_no,b.name,a.voucher_amt,a.narration,c.name,DATE_FORMAT(a.entry_date,'%d-%m-%Y'),d.name,DATE_FORMAT(a.approved_date_1,'%d-%m-%Y') FROM cash_vouchers a,acc_config_head b,admin_users c,admin_users d WHERE a.cash_head_id=b.id  AND a.entry_uid=c.id AND a.approved_uid_1=d.id AND a.is_approved_1=1 and is_approved_2=0 and a.is_rejected_1 = 0 and a.is_rejected_2 = 0");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
			sub.addElement(rs.getString(2));
			sub.addElement(rs.getString(3));
			sub.addElement(rs.getString(4));
			sub.addElement(rs.getString(5));
			sub.addElement(rs.getString(6));
			sub.addElement(rs.getString(7));
			sub.addElement(rs.getString(8));
			sub.addElement(rs.getString(9));
			sub.addElement("0");
			vec.addElement(sub);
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
////////////////.................
public Vector Get_Account_Heads(int org_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT NAME,id FROM acc_config_head WHERE grp = 0 AND is_active = 1 AND org_id = ? ORDER BY NAME");
		pt.setInt(1,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1 = new Vector();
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
/////////////////////////////////////////////////..........................
public Vector get_vouchers_preapprove() throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
	   	con			= util.DBConnectionManager.getConnectionFromPool();
		Vector vec 	= new Vector();
			
		pt  = con.prepareStatement("SELECT a.id,a.cash_voucher_no,b.name,a.voucher_amt,a.narration,c.name,DATE_FORMAT(a.entry_date,'%d-%m-%Y'),d.name,DATE_FORMAT(a.cheque_date,'%d-%m-%Y') FROM cash_vouchers a,acc_config_head b,admin_users c,acc_config_head d WHERE a.cash_head_id = b.id AND d.id = a.pay_head_id AND a.entry_uid = c.id AND a.is_pre_approved = 0");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
			sub.addElement(rs.getString(2));
			sub.addElement(rs.getString(3));
			sub.addElement(rs.getString(4));
			sub.addElement(rs.getString(5));
			sub.addElement(rs.getString(6));
			sub.addElement(rs.getString(7));
			sub.addElement("0");
			sub.addElement(rs.getString(8));
			sub.addElement(rs.getString(9));
			vec.addElement(sub);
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
////////////////...........................
public Vector Get_SubHeads(int head_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con			= util.DBConnectionManager.getConnectionFromPool();	
		Vector vec	= new Vector();	
			
		pt = con.prepareStatement("SELECT NAME,id FROM acc_config_head WHERE grp = ? AND is_active = 1 ORDER BY NAME");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1 = new Vector();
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
///////////////////////////////////////..................................
public Vector getCashHandoverDetails(String mode,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();

		if(mode.equals("0"))
			{
			pt  = con.prepareStatement("SELECT a.id,b.name,DATE_FORMAT(a.date,'%d/%m/%Y'),a.time,a.amount FROM acc_cashier_collection a,admin_users b WHERE a.uid=b.id AND a.is_submitted=0 AND a.date = CURRENT_DATE");
	    	rs = pt.executeQuery();
			while(rs.next())
				{
				Vector vec1	= new Vector();
				vec1.addElement(rs.getString(1));
				vec1.addElement(rs.getString(2));
				vec1.addElement(rs.getString(3));
				vec1.addElement(rs.getString(4));
				vec1.addElement(rs.getString(5));
				vec.addElement(vec1);
				}
			}
		else
			{
			pt  = con.prepareStatement("SELECT a.id,b.name,DATE_FORMAT(a.date,'%d/%m/%Y'),a.time,a.amount FROM acc_cashier_collection a,admin_users b WHERE a.uid=b.id AND a.is_submitted=0 AND  a.date < CURRENT_DATE");
	    	rs = pt.executeQuery();
			while(rs.next())
				{
				Vector vec1	= new Vector();
				vec1.addElement(rs.getString(1));
				vec1.addElement(rs.getString(2));
				vec1.addElement(rs.getString(3));
				vec1.addElement(rs.getString(4));
				vec1.addElement(rs.getString(5));
				vec.addElement(vec1);
				}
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

///////////////////////////////////////////////////////END OF FUNCTION////////////////////////////////////////////////////////////////////////////

public void postCashHandover(Vector vec,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		for(int i=0;i<vec.size();i++)
			{
			pt = con.prepareStatement("update acc_cashier_collection set is_submitted=1,post_uid=?,post_date=?,post_time=? where id=?");
			pt.setInt(1,uid);
			pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
			pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
			pt.setInt(4,Integer.parseInt(vec.elementAt(i).toString()));
			pt.executeUpdate();
			}
		con.commit();
			}

		catch(Exception e)
		{
		con.rollback();
		throw e;	
		}
	finally
		{
	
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
///////////...................
public Vector GetVoucherDetails(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
	    con					= util.DBConnectionManager.getConnectionFromPool();
	    Vector vec			= new Vector();

		pt = con.prepareStatement("SELECT b.id,a.cash_voucher_no,c.name,a.voucher_amt,a.narration,DATE_FORMAT(a.entry_date,'%d-%m-%Y'),TIME_FORMAT(a.entry_time,'%h:%m %p'),d.name FROM cash_vouchers a,cash_vouchers_photo b,cash_config_head c,admin_users d WHERE a.id = b.vr_id AND a.cash_head_id = c.id AND d.id = a.entry_uid AND a.id = ?");	 
		pt.setInt(1,id);   
		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			vec.addElement(rs.getString(4));
			vec.addElement(rs.getString(5));
			vec.addElement(rs.getString(6));
			vec.addElement(rs.getString(7));
			vec.addElement(rs.getString(8));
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
///////////////////.................
public void pre_approve_voucher(int id,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	try
		{
		con			= util.DBConnectionManager.getConnectionFromPool();
		
		pt = con.prepareStatement("UPDATE cash_vouchers SET is_pre_approved = 1,pre_approved_date = CURRENT_DATE,pre_approved_time = CURRENT_TIME,pre_approved_uid = ? WHERE id = ?");
		pt.setInt(1,uid);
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
///////////////////////////////////////////...................
public void reject_voucher_1(int id,int uid,String reason)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{

	    con			= util.DBConnectionManager.getConnectionFromPool();
	    
		pt = con.prepareStatement("update cash_vouchers set is_rejected_1=1,rejected_date_1=current_date,rejected_time_1=current_time,rejected_uid_1=?,rejected_reason_1=? where id=?");
		pt.setInt(1,uid);
		pt.setString(2,reason);
		pt.setInt(3,id);
		pt.executeUpdate();
		
		Vector vec = new Vector();
		pt=con.prepareStatement("Select vr_id,bill_id,bill_type,paid_amt from cash_voucher_details where vr_id=?");
		pt.setInt(1,id);
		rs=pt.executeQuery();
		while(rs.next())
			{
			Vector vec1 =new Vector();
			vec1.addElement(rs.getString(1)); ////...0
			vec1.addElement(rs.getString(2)); ////...1
			vec1.addElement(rs.getString(3)); ////...2
			vec1.addElement(rs.getString(4)); ////...3
			vec.addElement(vec1);
			}
			
		if(!vec.isEmpty())
			{	
			for(int i=0;i<vec.size();i++)
				{
					Vector vec1 =(Vector)vec.elementAt(i);
					int vr_id 		= Integer.parseInt(vec1.elementAt(0).toString());
					int bill_id 	= Integer.parseInt(vec1.elementAt(1).toString());
					int bill_type	= Integer.parseInt(vec1.elementAt(2).toString());
					double paid		= Double.parseDouble(vec1.elementAt(3).toString());
								
				if(bill_type == 1)
					{
					pt=con.prepareStatement("Update acc_ph_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 2)
					{
					pt=con.prepareStatement("Update acc_gn_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 3)
					{
					pt=con.prepareStatement("Update acc_lab_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 4)
					{
					pt=con.prepareStatement("Update acc_other_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ?,voucher_ID = 0 where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}					
					
					pt=con.prepareStatement("Update cash_voucher_details set is_rejected=1 where vr_id=?");
					pt.setInt(1,vr_id);
					pt.executeUpdate();
				}
			}				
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
/////////////////////////////////////.....................................
public void approve_voucher_1(int id,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	try
		{
		con			= util.DBConnectionManager.getConnectionFromPool();
		
		pt = con.prepareStatement("update cash_vouchers set is_pre_approved = 1,pre_approved_date = CURRENT_DATE,pre_approved_time = CURRENT_TIME,pre_approved_uid = ?,is_approved_1=1,approved_date_1=current_date,approved_time_1=current_time,approved_uid_1=? where id=?");
		pt.setInt(1,uid);
		pt.setInt(2,uid);
		pt.setInt(3,id);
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
///////////////////////////.....................................
public void approve_voucher_2(int id,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{

	    con			= util.DBConnectionManager.getConnectionFromPool();
		pt = con.prepareStatement("update cash_vouchers set is_approved_2=1,approved_date_2=current_date,approved_time_2=current_time,approved_uid_2=? where id=?");
		pt.setInt(1,uid);
		pt.setInt(2,id);
		pt.executeUpdate();
		
		Vector vec = new Vector();
		
		pt = con.prepareStatement("Select vr_id,bill_id,bill_type,paid_amt from cash_voucher_details where vr_id=?");
		pt.setInt(1,id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1 =new Vector();
			vec1.addElement(rs.getString(1)); ////...0
			vec1.addElement(rs.getString(2)); ////...1
			vec1.addElement(rs.getString(3)); ////...2
			vec1.addElement(rs.getString(4)); ////...3
			vec.addElement(vec1);
			}
					
		for(int i=0;i<vec.size();i++)
			{
				Vector vec1 =(Vector)vec.elementAt(i);
				int vr_id 		= Integer.parseInt(vec1.elementAt(0).toString());
				int bill_id 	= Integer.parseInt(vec1.elementAt(1).toString());
				int bill_type	= Integer.parseInt(vec1.elementAt(2).toString());
				double paid		= Double.parseDouble(vec1.elementAt(3).toString());
							
							
				
			if(bill_type == 1)
				{
				pt=con.prepareStatement("Update acc_ph_supplier_bills set temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,paid);
				pt.setInt(2,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 2)
				{
				pt=con.prepareStatement("Update acc_gn_supplier_bills set temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,paid);
				pt.setInt(2,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 3)
				{
				pt=con.prepareStatement("Update acc_lab_supplier_bills set temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,paid);
				pt.setInt(2,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 5)
				{
				pt=con.prepareStatement("Update acc_ass_supplier_bills set temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,paid);
				pt.setInt(2,bill_id);
				pt.executeUpdate();
				}	
			}		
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
////////////................	
public void reject_voucher_2(int id,int uid,String reason)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
	    con			= util.DBConnectionManager.getConnectionFromPool();
	    
		pt = con.prepareStatement("update cash_vouchers set is_rejected_2=1,rejected_date_2=current_date,rejected_time_2=current_time,rejected_uid_2=?,rejected_reason_2=? where id=?");
		pt.setInt(1,uid);
		pt.setString(2,reason);
		pt.setInt(3,id);
		pt.executeUpdate();
		
		Vector vec = new Vector();	
		pt=con.prepareStatement("Select vr_id,bill_id,bill_type,paid_amt from cash_voucher_details where vr_id=?");
		pt.setInt(1,id);
		rs=pt.executeQuery();
		while(rs.next())
			{
			Vector vec1 =new Vector();
			vec1.addElement(rs.getString(1)); ////...0
			vec1.addElement(rs.getString(2)); ////...1
			vec1.addElement(rs.getString(3)); ////...2
			vec1.addElement(rs.getString(4)); ////...3
			vec.addElement(vec1);
			}
						
		if(!vec.isEmpty())
			{		
			for(int i=0;i<vec.size();i++)
				{
				Vector vec1 =(Vector)vec.elementAt(i);
				int vr_id 		= Integer.parseInt(vec1.elementAt(0).toString());
				int bill_id 	= Integer.parseInt(vec1.elementAt(1).toString());
				int bill_type	= Integer.parseInt(vec1.elementAt(2).toString());
				double paid		= Double.parseDouble(vec1.elementAt(3).toString());
								
				if(bill_type == 1)
					{
					pt=con.prepareStatement("Update acc_ph_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 2)
					{
					pt=con.prepareStatement("Update acc_gn_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 3)
					{
					pt=con.prepareStatement("Update acc_lab_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}
				if(bill_type == 4)
					{
					pt=con.prepareStatement("Update acc_other_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ?,voucher_ID = 0 where id=?");
					pt.setDouble(1,paid);
					pt.setDouble(2,paid);
					pt.setInt(3,bill_id);
					pt.executeUpdate();
					}					
					
				pt=con.prepareStatement("Update cash_voucher_details set is_rejected=1 where vr_id=?");
				pt.setInt(1,vr_id);
				pt.executeUpdate();
				}
			}		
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
///////////////////////////////////////...............................................
/*
public Vector unsubmittedstaffadvancereceipts(int org_id,String user,String date,String previous_date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec		= new Vector();
		if(date.trim().equals(""))
			{
			int staffadv_tot=0;
			pt = con.prepareStatement("SELECT COUNT(id) FROM cash_receipt WHERE is_received=1 AND org_id=? AND ent_date<?");
			pt.setString(1,previous_date);
			pt.setInt(2,org_id);
			rs = pt.executeQuery();
			if(rs.next())
				staffadv_tot=rs.getInt(1);	
			
			if(staffadv_tot>0)
				{
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.adv_amount,c.name,a.ent_date FROM cash_advance b,emp_details c,cash_receipt a LEFT OUTER JOIN admin_users d ON  a.ent_uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id AND b.id=a.adv_id AND a.is_received=1 AND a.org_id=? AND a.ent_date < ?  ORDER BY a.ent_date");
				pt.setString(1,user+"%");
System.out.println("pp2:"+user);				
				pt.setInt(2,org_id);				
				pt.setString(3,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
					vec1.addElement(rs.getString(1));
					vec1.addElement(rs.getString(2));
					vec1.addElement(rs.getString(3));
					vec1.addElement(rs.getString(4));
					vec1.addElement(rs.getString(5));
					vec1.addElement(rs.getString(6));
					vec1.addElement(rs.getString(7));
					vec.addElement(vec1);
					}
				
				//pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.entry_date FROM cash_advance_payment_details b,emp_details c,cash_advance a left outer join admin_users d on a.entry_uid=d.id AND d.name like ? WHERE a.id=b.bill_id AND a.recived_emp_id=c.id  AND a.is_closed=0 AND a.extra_2=? AND a.entry_date < ? and a.entry_time<='16:00:00' GROUP BY a.bill_display ORDER BY a.entry_date");
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.adv_amount,c.name,a.ent_date FROM cash_advance b,emp_details c,cash_receipt a LEFT OUTER JOIN admin_users d ON  a.ent_uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id AND b.id=a.adv_id AND a.is_received=1 AND a.org_id=? AND a.ent_date < ? and a.ent_time<='16:00:00'  ORDER BY a.ent_date");
				pt.setString(1,user+"%");
				pt.setInt(2,org_id);				
				pt.setString(3,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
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
			else
				{
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.adv_amount,c.name,a.ent_date FROM cash_advance b,emp_details c,cash_receipt a LEFT OUTER JOIN admin_users d ON  a.ent_uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id AND b.id=a.adv_id AND a.is_received=1 AND a.org_id=? AND a.ent_date < ? and a.ent_time<='16:00:00'  ORDER BY a.ent_date");
				pt.setString(1,user+"%");
				pt.setInt(2,org_id);				
				pt.setString(3,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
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
			}
		else
			{
			//pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.entry_date FROM cash_advance_payment_details b,emp_details c cash_advance a left outer join admin_users d on a.entry_uid=d.id AND d.name like ? WHERE a.id=b.bill_id AND a.recived_emp_id=c.id  AND a.is_closed=0 AND a.extra_2=? AND a.entry_date =?  GROUP BY a.bill_display ORDER BY a.entry_date");
			pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.adv_amount,c.name,a.ent_date FROM cash_advance b,emp_details c,cash_receipt a LEFT OUTER JOIN admin_users d ON  a.ent_uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id AND b.id=a.adv_id AND a.is_received=1 AND a.org_id=? AND a.ent_date < ? ORDER BY a.ent_date");
			pt.setString(1,user+"%");
			pt.setInt(2,org_id);			
			pt.setString(3,date);
System.out.println("pp2:"+date);			
			rs = pt.executeQuery();
			}
		
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
	}.*/

//////////////........................
/*
public Vector unsubmittedcashpayment(String user,String date,String previous_date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec		= new Vector();
		if(date.trim().equals(""))
			{
			int staffadv_tot=0;
			pt = con.prepareStatement("SELECT COUNT(id) FROM cash_payment WHERE is_submitted=0  AND DATE<?");
			pt.setString(1,previous_date);
			//pt.setInt(2,org_id);
			rs = pt.executeQuery();
			if(rs.next())
				staffadv_tot=rs.getInt(1);	
			
			if(staffadv_tot>0)
				{
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.date FROM emp_details c,cash_payment a LEFT OUTER JOIN admin_users d ON  a.uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id  AND a.is_submitted=0  AND a.date < ?  ORDER BY a.date");
				pt.setString(1,user+"%");
				//pt.setInt(2,org_id);				
				pt.setString(2,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
					vec1.addElement(rs.getString(1));
					vec1.addElement(rs.getString(2));
					vec1.addElement(rs.getString(3));
					vec1.addElement(rs.getString(4));
					vec1.addElement(rs.getString(5));
					vec1.addElement(rs.getString(6));
					vec1.addElement(rs.getString(7));
					vec.addElement(vec1);
					}
				
				//pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.entry_date FROM cash_advance_payment_details b,emp_details c,cash_advance a left outer join admin_users d on a.entry_uid=d.id AND d.name like ? WHERE a.id=b.bill_id AND a.recived_emp_id=c.id  AND a.is_closed=0 AND a.extra_2=? AND a.entry_date < ? and a.entry_time<='16:00:00' GROUP BY a.bill_display ORDER BY a.entry_date");
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.date FROM emp_details c,cash_payment a LEFT OUTER JOIN admin_users d ON  a.uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id  AND a.is_submitted=0  AND a.date < ?  and a.time<='16:00:00' ORDER BY a.date");
				pt.setString(1,user+"%");
				//pt.setInt(2,org_id);				
				pt.setString(2,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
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
			else
				{
				//pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.entry_date FROM cash_advance_payment_details b,emp_details c,cash_advance a left outer join admin_users d on a.entry_uid=d.id AND d.name like ? WHERE a.id=b.bill_id AND a.recived_emp_id=c.id  AND a.is_closed=0 AND a.extra_2=? AND a.entry_date < ? and a.entry_time<='16:00:00' GROUP BY a.bill_display ORDER BY a.entry_date");
				pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.date FROM emp_details c,cash_payment a LEFT OUTER JOIN admin_users d ON  a.uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id  AND a.is_submitted=0  AND a.date < ?  and a.time<='16:00:00' ORDER BY a.date");
				pt.setString(1,user+"%");
				//pt.setInt(2,org_id);				
				pt.setString(2,previous_date);
				rs = pt.executeQuery();	
				
				while(rs.next())
					{
					Vector vec1	= new Vector();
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
			}
		else
			{
			//pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.entry_date FROM cash_advance_payment_details b,emp_details c cash_advance a left outer join admin_users d on a.entry_uid=d.id AND d.name like ? WHERE a.id=b.bill_id AND a.recived_emp_id=c.id  AND a.is_closed=0 AND a.extra_2=? AND a.entry_date =?  GROUP BY a.bill_display ORDER BY a.entry_date");
			pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.date FROM emp_details c,cash_payment a LEFT OUTER JOIN admin_users d ON  a.uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id  AND a.is_submitted=0  AND a.date < ?  ORDER BY a.date");
			pt.setString(1,user+"%");
			//pt.setInt(2,org_id);			
			pt.setString(2,date);
System.out.println("pp2:"+date);			
			rs = pt.executeQuery();
			}
		
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
*/
//////////////..........................


public Vector unsubmittedcashpayment(String user)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();

		pt = con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.amount,c.name,a.date FROM emp_details c,cash_payment a LEFT OUTER JOIN admin_users d ON  a.uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id  AND a.is_submitted=0  AND a.date <  CURRENT_DATE  ORDER BY a.date");
		pt.setString(1,user+"%");
		rs=pt.executeQuery();		
		while(rs.next())
			{
			Vector vec1	= new Vector();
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

///////////////////////////////////////////////////////////////..........


public int ins_voucher_amount(Vector vec,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{

	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();

int period_id = 0;

pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
pt.setBoolean(3,false);
pt.setInt(4,org_id);
rs  =  pt.executeQuery();
if(rs.next())
	period_id = rs.getInt(1);
else
	return period_id;

int count = 0;

pt=con.prepareStatement("select count(*) from acc_cash_collected where is_receipts = ? and period_id = ? and acc_mod_id = ?");
pt.setBoolean(1,is_receipt);
pt.setInt(2,period_id);
pt.setInt(3,acc_mod_id);
rs = pt.executeQuery();
if(rs.next())
	count = rs.getInt(1);

count++;

String note_disp = "";

	if(is_receipt)
		note_disp = "R/"+code+count;
	else
		note_disp = "P/"+code+count;



pt=con.prepareStatement("insert into acc_cash_collected values(null,?,?,?,?,?,?,?,?,?,?)");
pt.setString(1,note_disp);
pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
pt.setInt(4,uid);
pt.setDouble(5,tot);
pt.setInt(6,org_id);
pt.setInt(7,acc_mod_id);
pt.setBoolean(8,is_receipt);
pt.setBoolean(9,false);
pt.setInt(10,period_id);
pt.execute();
//System.out.println("vec34:"+vec);

int collection_id=0;
pt=con.prepareStatement("select max(id) from acc_cash_collected");
rs=pt.executeQuery();
if(rs.next())
	collection_id=rs.getInt(1);
//System.out.println("is_receipt:"+is_receipt);

/*(if(is_receipt)
	{

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_payment set is_submitted=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
System.out.println("vec35:"+Integer.parseInt(vec.elementAt(i).toString()));
	
	pt.executeUpdate();
	
	}

	}// if it is receipt
else
	{*/

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_payment set is_submitted=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
	pt.executeUpdate();
	
	}


	//}// end of if it is not receipt
con.commit();

return collection_id;
}
catch(Exception e)
		{
		con.rollback();
		//throw e;	
		return 0;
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
///////////////............


public Vector unsubmittedstaffadvancereceipts(int org_id,String user,String date,String previous_date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();

		pt=con.prepareStatement("SELECT a.id,d.name,a.bill_display,c.emp_no,a.adv_amount,c.name,a.ent_date FROM cash_advance b,emp_details c,cash_receipt a LEFT OUTER JOIN admin_users d ON  a.ent_uid=d.id AND d.name LIKE ?  WHERE a.emp_id=c.id AND b.id=a.adv_id AND a.is_received=0 AND a.org_id=? AND a.ent_date < ?  ORDER BY a.ent_date");
		pt.setString(1,user+"%");
		pt.setInt(2,org_id);				
		pt.setString(3,previous_date);
//System.out.println("previous_date:"+previous_date);		
		rs = pt.executeQuery();	
		
		while(rs.next())
			{
			Vector vec1	= new Vector();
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

///////////////////////////////////////////////////////////////..........


public Vector getUnstaffadvanceBillsToday(int org_id,String user,String previous_date,String current_date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		Vector vec	= new Vector();
		
		//pt=con.prepareStatement("SELECT b.amount,b.entry_date,b.bill_display,b.id,a.name,a.emp_no,c.name FROM emp_details a, cash_advance b LEFT OUTER JOIN admin_users c ON b.entry_uid=c.id WHERE a.id=b.recived_emp_id AND is_closed=? AND b.extra_2=? AND (b.entry_date =? AND b.entry_time BETWEEN '16:00:00' AND '24:00:00' OR b.entry_date =? AND b.entry_time BETWEEN '00:00:00' AND '16:00:00')");
		//pt = con.prepareStatement("SELECT b.amount,b.entry_date,b.bill_display,b.id,a.name,a.emp_no,c.name FROM emp_details a,cash_advance b LEFT OUTER JOIN admin_users c ON b.entry_uid = c.id WHERE a.id = b.recived_emp_id AND b.is_submitted = 0 AND b.org_id = ? AND b.entry_date = CURRENT_DATE");
		
		pt = con.prepareStatement("SELECT b.amount,b.entry_date,b.bill_display,b.id,a.name,a.emp_no,c.name,1 AS 'is_advance' FROM emp_details a,cash_advance b LEFT OUTER JOIN admin_users c ON b.entry_uid = c.id WHERE a.id = b.recived_emp_id AND b.is_submitted = 0 AND b.org_id = ? AND b.entry_date = CURRENT_DATE UNION ALL "
								 +"SELECT b.amount,b.date,b.bill_display,b.id,a.name,a.emp_no,c.name,0 AS 'is_advance' FROM emp_details a,cash_payment b LEFT OUTER JOIN admin_users c ON b.uid = c.id WHERE a.id = b.emp_id AND b.is_submitted = 0 AND b.date = CURRENT_DATE");
		pt.setInt(1,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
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
//////////////..........................

public void staff_adv_amt_paid_today(Vector vec,Vector vec1,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{
Connection con 			= null;
PreparedStatement pt 	= null;
ResultSet rs			= null;
try
	{
	con						= util.DBConnectionManager.getConnectionFromPool();
	
	int period_id = 0;
	
	pt = con.prepareStatement("SELECT id FROM acc_config_org_periods WHERE period_start <= ? AND period_end  >=  ? AND is_period_closed = ? AND orgid = ?");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);
	else
		return;
	
	int count = 0;
	
	pt=con.prepareStatement("SELECT COUNT(*) FROM acc_cash_collected WHERE is_receipts = ? AND period_id = ? AND acc_mod_id = ?");
	pt.setBoolean(1,is_receipt);
	pt.setInt(2,period_id);
	pt.setInt(3,acc_mod_id);
	rs = pt.executeQuery();
	if(rs.next())
		count = rs.getInt(1);
	
	count++;
	
	String note_disp = "";
	
	if(is_receipt)
		note_disp = "R/"+code+count;
	else
		note_disp = "P/"+code+count;
	
	pt=con.prepareStatement("INSERT INTO acc_cash_collected VALUES(NULL,?,?,?,?,?,?,?,?,?,?)");
	pt.setString(1,note_disp);
	pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
	pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
	pt.setInt(4,uid);
	pt.setDouble(5,tot);
	pt.setInt(6,org_id);
	pt.setInt(7,acc_mod_id);
	pt.setBoolean(8,is_receipt);
	pt.setBoolean(9,false);
	pt.setInt(10,period_id);
	pt.execute();	
	
	int collection_id=0;
	pt=con.prepareStatement("SELECT MAX(id) FROM acc_cash_collected");
	rs=pt.executeQuery();
	if(rs.next())
		collection_id=rs.getInt(1);
		
	if(!vec.isEmpty())	
		{
		for(int i=0;i<vec.size();i++)
			{
			//pt=con.prepareStatement("UPDATE cash_advance SET is_submitted=1,is_closed=1,collectionid=? WHERE id=?");
			pt=con.prepareStatement("UPDATE cash_advance SET is_submitted=1,collectionid=? WHERE id=?");
			pt.setInt(1,collection_id);
			pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
			pt.executeUpdate();		
			}
		}
	if(!vec1.isEmpty())
		{
		for(int i=0;i<vec1.size();i++)
			{
			pt=con.prepareStatement("UPDATE cash_payment SET is_submitted=1,collection_id=? WHERE id=?");
			pt.setInt(1,collection_id);
			pt.setInt(2,Integer.parseInt(vec1.elementAt(i).toString()));
			pt.executeUpdate();		
			}	
		}
		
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
////////////////////////////////////////////////////////////////////////////////////////////////

public void ins_return_receipt(Vector vec,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{

	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();

int period_id = 0;

pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
pt.setBoolean(3,false);
pt.setInt(4,org_id);
rs  =  pt.executeQuery();
if(rs.next())
	period_id = rs.getInt(1);
else
	return;

int count = 0;

pt=con.prepareStatement("select count(*) from acc_cash_collected where is_receipts = ? and period_id = ? and acc_mod_id = ?");
pt.setBoolean(1,is_receipt);
pt.setInt(2,period_id);
pt.setInt(3,acc_mod_id);
rs = pt.executeQuery();
if(rs.next())
	count = rs.getInt(1);

count++;

String note_disp = "";

	if(is_receipt)
		note_disp = "R/"+code+count;
	else
		note_disp = "P/"+code+count;



pt=con.prepareStatement("insert into acc_cash_collected values(null,?,?,?,?,?,?,?,?,?,?)");
pt.setString(1,note_disp);
pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
pt.setInt(4,uid);
pt.setDouble(5,tot);
pt.setInt(6,org_id);
pt.setInt(7,acc_mod_id);
pt.setBoolean(8,is_receipt);
pt.setBoolean(9,false);
pt.setInt(10,period_id);
pt.execute();

int collection_id=0;
pt=con.prepareStatement("select max(id) from acc_cash_collected");
rs=pt.executeQuery();
if(rs.next())
	collection_id=rs.getInt(1);
//System.out.println("is_receipt:"+is_receipt);

/*(if(is_receipt)
	{

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_payment set is_submitted=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
System.out.println("vec35:"+Integer.parseInt(vec.elementAt(i).toString()));
	
	pt.executeUpdate();
	
	}

	}// if it is receipt
else
	{*/
//System.out.println("vec33:"+vec);

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_receipt set is_submitted=1,is_received=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
//System.out.println("vec37:"+Integer.parseInt(vec.elementAt(i).toString()));
	
	pt.executeUpdate();
	
	}


	//}// end of if it is not receipt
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
///////////////............


public Vector getUnSubmittedstaffadvancereciptToday(int org_id,String user)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("SELECT a.vr_amount,b.emp_no,b.name,a.bill_display,c.name,a.id FROM cash_receipt a,emp_details b, admin_users c WHERE a.emp_id =b.id AND a.ent_uid=c.id AND a.is_received=0 AND a.org_id=? AND c.name LIKE ? AND a.ent_date = CURRENT_DATE ORDER BY a.id");
		pt.setInt(1,org_id);
		pt.setString(2,user+"%");
		rs=pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));	///.....advance_bill_id
			sub.addElement(rs.getString(2));	///.....pat_opno
			sub.addElement(rs.getString(3));	///.....bill_display
			sub.addElement(rs.getString(4));	///.....total
			sub.addElement(rs.getString(5));	///.....user
			sub.addElement(rs.getString(6));	///.....user
			vec.addElement(sub);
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
	
///////////////..........

public void ins_ins_staff_recei_today(Vector vec,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{

	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try{
		con						= util.DBConnectionManager.getConnectionFromPool();

int period_id = 0;

pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
pt.setBoolean(3,false);
pt.setInt(4,org_id);
rs  =  pt.executeQuery();
if(rs.next())
	period_id = rs.getInt(1);
else
	return;

int count = 0;

pt=con.prepareStatement("select count(*) from acc_cash_collected where is_receipts = ? and period_id = ? and acc_mod_id = ?");
pt.setBoolean(1,is_receipt);
pt.setInt(2,period_id);
pt.setInt(3,acc_mod_id);
rs = pt.executeQuery();
if(rs.next())
	count = rs.getInt(1);

count++;

String note_disp = "";

	if(is_receipt)
		note_disp = "R/"+code+count;
	else
		note_disp = "P/"+code+count;



pt=con.prepareStatement("insert into acc_cash_collected values(null,?,?,?,?,?,?,?,?,?,?)");
pt.setString(1,note_disp);
pt.setDate(2,new java.sql.Date(System.currentTimeMillis()));
pt.setTime(3,new java.sql.Time(System.currentTimeMillis()));
pt.setInt(4,uid);
pt.setDouble(5,tot);
pt.setInt(6,org_id);
pt.setInt(7,acc_mod_id);
pt.setBoolean(8,is_receipt);
pt.setBoolean(9,false);
pt.setInt(10,period_id);
pt.execute();

int collection_id=0;
pt=con.prepareStatement("select max(id) from acc_cash_collected");
rs=pt.executeQuery();
if(rs.next())
	collection_id=rs.getInt(1);
//System.out.println("is_receipt:"+is_receipt);

/*(if(is_receipt)
	{

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_payment set is_submitted=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
System.out.println("vec35:"+Integer.parseInt(vec.elementAt(i).toString()));
	
	pt.executeUpdate();
	
	}

	}// if it is receipt
else
	{*/
//System.out.println("vec33:"+vec);

for(int i=0;i<vec.size();i++)
	{
	pt=con.prepareStatement("update cash_receipt set is_submitted=1,is_received=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
//System.out.println("vec37:"+Integer.parseInt(vec.elementAt(i).toString()));
	
	pt.executeUpdate();
	
	}


	//}// end of if it is not receipt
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
///////////////............

/*	public class DemoScheduler {
 
    public static void main(String[] args) {
 
        // Create a calendar instance
        Calendar calendar = Calendar.getInstance();
 
        // Set time of execution. Here, we have to run every day 4:20 PM; so,
        // setting all parameters.
        calendar.set(Calendar.HOUR, 8);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.AM_PM, Calendar.AM);
 
        Long currentTime = new Date().getTime();
 
        // Check if current time is greater than our calendar's time. If So,
        // then change date to one day plus. As the time already pass for
        // execution.
        if (calendar.getTime().getTime() < currentTime) {
            calendar.add(Calendar.DATE, 1);
        }
 
        // Calendar is scheduled for future; so, it's time is higher than
        // current time.
        long startScheduler = calendar.getTime().getTime() - currentTime;
 
        // Setting stop scheduler at 4:21 PM. Over here, we are using current
        // calendar's object; so, date and AM_PM is not needed to set
        calendar.set(Calendar.HOUR, 5);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.AM_PM, Calendar.PM);
 
        // Calculation stop scheduler
        long stopScheduler = calendar.getTime().getTime() - currentTime;
 
        // Executor is Runnable. The code which you want to run periodically.
        Runnable task = new Runnable() {
 
            @Override
            public void run() {
 
                System.out.println("test");
            }
        };
 
        // Get an instance of scheduler
        final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        // execute scheduler at fixed time.
        scheduler.scheduleAtFixedRate(task, startScheduler, stopScheduler, MILLISECONDS);
    }
}
///////////////////////.................
public class ReschedulingDailyTask implements Runnable {

    private final ScheduledExecutorService service;

    private final Runnable task;
    private final int hour;
    private final int min;
    private final int sec;

    private final AtomicBoolean active = new AtomicBoolean(false);
    private final AtomicBoolean scheduled = new AtomicBoolean(false);

    public ReschedulingDailyTask(final ScheduledExecutorService service,
            final Runnable task, final int hour) {
        this (service, task, hour, 0, 0);
    }

    public ReschedulingDailyTask(final ScheduledExecutorService service,
            final Runnable task, final int hour, final int min, final int sec) {
        this.service = service;
        this.task = task;
        this.hour = hour;
        this.min = min;
        this.sec = sec;

    }

    public void enable() {
        if (!active.getAndSet(true)) {
            // was not enabled:
            reSchedule();
        }
    }

    public void disable() {
        active.getAndSet(false);
    }

    private void reSchedule() {
        if (!scheduled.getAndSet(true)) {
            Calendar calendar = Calendar.getInstance();
            long now = calendar.getTimeInMillis();
            calendar.set(Calendar.HOUR, hour);
            calendar.set(Calendar.MINUTE, min);
            calendar.set(Calendar.SECOND, sec);
            calendar.set(Calendar.MILLISECOND, 0);
            while (calendar.getTimeInMillis() < now) {
                // scheduled in the past, go forward one day....
                calendar.add(Calendar.DAY_OF_MONTH, 1);
            }

            // for debug, if needed....
            System.out.println("Reschedule for " + calendar.getTimeInMillis() 
                    + " (in " + (calendar.getTimeInMillis() - now) + "ms)" );

            // set ourselves up to run at a given time.
            service.schedule(this, calendar.getTimeInMillis() - now, TimeUnit.MILLISECONDS);
        }

    }

    @Override
    public void run() {
        // since we are running, we are no longer scheduled...
         System.out.println("Time is " + Calendar.getInstance().getTimeInMillis());
          
        scheduled.set(false);

        // we may have been disabled after we were enabled ...
        // you can't cancel the schedule, but you can ignore the task...
        if (!active.get()) {
            return;
        }

        // we were active, and we run the task, and force the reschedule.
        try {
            task.run();
        } finally {
            reSchedule();
        }
    }

}*/
//////////////////////...............
public static void main(String[] args) throws InterruptedException {
//System.out.println("Jebin -1");	
    final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    Runnable task = new Runnable() {
        @Override
        public void run() {
            //System.out.println("Starting task");
            scheduler.schedule(stopTask(),500, TimeUnit.MILLISECONDS);
            try {
                //System.out.println("Sleeping now");
                Thread.sleep(Integer.MAX_VALUE);
            } catch (InterruptedException ex) {
                System.out.println("I've been interrupted, bye bye");
            }
        }
    };

    scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.SECONDS); //run task every second
    Thread.sleep(3000);
    scheduler.shutdownNow();
}

private static Runnable stopTask() {
    final Thread taskThread = Thread.currentThread();
    return new Runnable() {

        @Override
        public void run() {
            taskThread.interrupt();
        }
    };
}
////////////.................................................................

/*public void ins_ins_staff_recei_today(Vector vec,double tot,int uid,int org_id,int acc_mod_id,String code,boolean is_receipt)throws Exception
{

	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();

	int period_id = 0;
	int tid		  = 0;
	int is_cheque=0;
	int inv_head_id=0;
	int acc_bank_id=0;
	pt=con.prepareStatement("SELECT bank_id FROM  acc_config_bank WHERE is_valid=1");
        rs = pt.executeQuery();
        if(rs.next())
            acc_bank_id   = rs.getInt(1);
	
	if(chequeAmt  > 0)
            is_cheque=1;

	pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end  >=  ? and is_period_closed = ? and orgid = ? ");
	pt.setDate(1,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setDate(2,new java.sql.Date( System.currentTimeMillis() ) );
	pt.setBoolean(3,false);
	pt.setInt(4,org_id);
	rs  =  pt.executeQuery();
	if(rs.next())
		period_id = rs.getInt(1);
	else
		return;

	 pt=con.prepareStatement("SELECT id FROM acc_trans WHERE user_date=? AND is_prg=1 AND vrtype=1"); 
     pt.setDate(1,new java.sql.Date(System.currentTimeMillis()));
     rs = pt.executeQuery();
     if(rs.next())
       tid = rs.getInt(1);
       
      if(tid ==0)
        {
      
     	 int vr_no = 0;		
	     pt = con.prepareStatement("select  max(vrno) from acc_trans where period_id = ? and vrtype = ? and orgid = ?  ");
	     pt.setInt(1,period_id);
	     pt.setInt(2,1);
	     pt.setInt(3,org_id);
	     rs  =  pt.executeQuery();
	     if(rs.next())
		vr_no = rs.getInt(1);				
		  vr_no++;
                  
              pt = con.prepareStatement("insert into acc_trans values (null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0,?,?)");
              pt.setInt(1,1);
              pt.setInt(2,vr_no);
              pt.setDate(3,new java.sql.Date(System.currentTimeMillis()));
              pt.setDate(4,new java.sql.Date(System.currentTimeMillis()));
              pt.setInt(5,uid);
              pt.setBoolean(6,true);
              pt.setInt(7,sesid);
              pt.setInt(8,0);
              pt.setDouble(9,total);
              pt.setString(10,"Billing on"+""+cur_date);
              pt.setInt(11,1);
              pt.setInt(12,period_id);
              pt.setInt(13,0);
              pt.setInt(14,0);
              pt.setInt(15,0);
              pt.setInt(16,0);
              pt.setInt(17,is_cheque);
              pt.setInt(18,0);
              pt.setString(19,"");
              pt.execute();     
       			
       			
       		 pt = con.prepareStatement("select max(id) from acc_trans");
              rs  = pt.executeQuery();
              if(rs.next())
                tid = rs.getInt(1);	
                	
        	}
       else
       {
       	pt = con.prepareStatement("update acc_trans set vamt=vamt+? where id=? "); 
        pt.setDouble(1,total);
        pt.setInt(2,tid);
        pt.executeUpdate(); 
       }
       
       
       

	


for(int i=0;i<vec.size();i++)
	{
		
	 pt = con.prepareStatement("SELECT income_head FROM cash_config_head  WHERE NAME=?");
     pt.setString(1,vec1.elementAt(1).toString().trim());
     rs  =  pt.executeQuery();
      if(rs.next())
       inv_head_id = rs.getInt(1);
                
     inv_total= Double.parseDouble(vec1.elementAt(4).toString());
	pt=con.prepareStatement("update cash_receipt set is_submitted=1,is_received=1,collection_id=? where id=?");
	pt.setInt(1,collection_id);
	pt.setInt(2,Integer.parseInt(vec.elementAt(i).toString()));
	
	account_credit_details(con,tid,inv_head_id,inv_total);
	pt.executeUpdate();
	
	}

	if(cash  > 0)
       account_debit_details(con,tid,3,cash);
    if(company >0)
       account_debit_details(con,tid,credit_id,company);
    if(staff > 0)
       account_debit_details(con,tid,staff_id,staff);
    if(general_disc > 0) ////...Autho Disc
        account_debit_details(con,tid,2,general_disc);         
    if(advance_adj > 0)
        account_debit_details(con,tid,10,advance_adj);
    if(balance  > 0)
        account_debit_details(con,tid,11,balance);
    if(chequeAmt  > 0)
        account_debit_details(con,tid,acc_bank_id,chequeAmt);


	//}// end of if it is not receipt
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
///////////////............

public void account_debit_details(Connection con,int trans_id,int head_id,double amt)throws Exception
    {
    PreparedStatement pt    = null;
    ResultSet rs            = null;
    try
        {
            
         int head_id1=0;
         pt=con.prepareStatement("SELECT id FROM acc_trans_db WHERE tid=? AND headid=?");
         pt.setInt(1,trans_id);
         pt.setInt(2,head_id);
         rs  = pt.executeQuery();
         if(rs.next())
         head_id1= rs.getInt(1);
            
            
          if(head_id1 > 0)
           {
           pt = con.prepareStatement("update acc_trans_db set amt=amt+? where tid=? and headid=? "); 
           pt.setDouble(1,amt);
           pt.setInt(2,trans_id);
           pt.setInt(3,head_id);
           pt.executeUpdate();
           }   
           else
           {
           pt = con.prepareStatement("insert into acc_trans_db values (null,?,?,?,?)");
           pt.setInt(1,trans_id);
           pt.setInt(2,head_id);
           pt.setDouble(3,amt);
           pt.setString(4,"");
           pt.execute();
           }
        }
    catch(Exception e)
        {
       // Logger.log("account_credit_details : "+e);
        e.printStackTrace();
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
        }        
    }
//////////////////...................
public void account_credit_details(Connection con,int trans_id,int head_id,double amt)throws Exception
    {
    PreparedStatement pt    = null;
    ResultSet rs            = null;
    try
        {
            
         int head_id1=0;
         pt=con.prepareStatement("SELECT id FROM acc_trans_cr WHERE tid=? AND headid=?");
         pt.setInt(1,trans_id);
         pt.setInt(2,head_id);
         rs  = pt.executeQuery();
         if(rs.next())
         head_id1= rs.getInt(1);
            
            
          if(head_id1 > 0)
           {
           pt = con.prepareStatement("update acc_trans_cr set amt=amt+? where tid=? and headid=? "); 
           pt.setDouble(1,amt);
           pt.setInt(2,trans_id);
           pt.setInt(3,head_id);
           pt.executeUpdate();
           }   
           else
           {
           pt = con.prepareStatement("insert into acc_trans_cr values (null,?,?,?,?)");
           pt.setInt(1,trans_id);
           pt.setInt(2,head_id);
           pt.setDouble(3,amt);
           pt.setString(4,"");
           pt.execute();
           }
        }
    catch(Exception e)
        {
       //Logger.log("account_credit_details : "+e);
        e.printStackTrace();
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
        }        
    }
/////////....................................................................
public String print1(double amt)
    {
    if(amt == 0)
        return "";

    int balc    = (int)amt;
    String s    = "";

    while(balc > 0)
        {
        if(balc >= 11 && balc <= 19)  /// If Amount is betwen Eleven and Nineteen
            {
            if(balc == 11)
            s   = "eleven ";
            else if(balc == 12)
                s   = "twelve ";
            else if(balc == 13)
                s   = "thirteen ";
            else if(balc == 14)
                s   = "fourteen ";
            else if(balc == 15)
                s   = "fifteen ";
            else if(balc == 16)
                s   = "sixteen ";
            else if(balc == 17)
                s   = "seventeen ";
            else if(balc == 18)
                s   = "eighteen ";
            else if(balc == 19)
                s   = "nineteen ";
            balc    = 0;
            }
        else if(balc >= 10)
            {
            int balc_temp   = balc/10;
            balc            = balc%10;

            if(balc_temp == 1)
                s   = "ten";
            else if(balc_temp == 2)
                s   = "twenty";
            else if(balc_temp == 3)
                s   = "thirty";
            else if(balc_temp == 4)
                s   = "fourty";
            else if(balc_temp == 5)
                s   = "fifty";
            else if(balc_temp == 6)
                s   = "sixty";
            else if(balc_temp == 7)
                s   = "seventy";
            else if(balc_temp == 8)
                s   = "eighty";
            else if(balc_temp == 9)
                s   = "ninety";

            if(balc == 0)
                s   += " ";
            }
        else
            {
            if(balc == 1)
                s   += "one ";
            else if(balc == 2)
                s   += "two ";
            else if(balc == 3)
                s   += "three ";
            else if(balc == 4)
                s   += "four ";
            else if(balc == 5)
                s   += "five ";
            else if(balc == 6)
                s   += "six ";
            else if(balc == 7)
                s   += "seven ";
            else if(balc == 8)
                s   += "eight ";
            else if(balc == 9)
                s   += "nine ";
            balc    = 0;
            }
        }
    return s;
    }


////////////////////...............
public String VoucherPrint(double amt) throws Exception
    {
    if(amt == 0)
        return "";
    
    int balc    = (int)amt;
    String s    = "";
    int no_loop = 0;
    
    while(balc > 0)
        {
        if(balc >= 100000)  /// If Amount is in Lakh
            {
            int balc_temp   = balc/100000;
            balc            = balc%100000;
            s               += print1(balc_temp)+"Lakh ";
            }
        else if(balc >= 1000)     /// If Amount is in Thousands
            {
            int balc_temp   = balc/1000;
            balc            = balc%1000;
            s               += print1(balc_temp)+"Thousand ";
            }
        else if(balc >= 100)     /// If Amount is in Hundred
            {
            int balc_temp   = balc/100;
            balc            = balc%100;
            s               += print1(balc_temp)+"Hundred ";
            }
        else    /// If Amount is Less than Hundred
            {
            if(no_loop != 0)
                s   += "and ";
            s       += print1(balc);
            balc    = 0;
            }
        
        no_loop++;
        }
    
    return s;
    }

///////////....................
} // end of class