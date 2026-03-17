package accounts;
import java.sql.*;
import java.util.*;
import java.text.*;

import com.sun.rowset.*;
import javax.sql.rowset.*;



public class StatementBean
{
 
   public StatementBean()
   {}
   
	public Connection check() throws java.sql.SQLException
	   	{
		return util.DBConnectionManager.getConnectionFromPool();
		}

//................................................................................................
//................................................................................................


public Vector getBankCashHeads(int orgid,int cash_group,int bank_group)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector major = new Vector();

		pt = con.prepareStatement("select id,name from acc_config_head where  is_group = ?  and org_id = ?  and ( type_id = ? or type_id = ? )  ");
		pt.setBoolean(1,false);
		pt.setInt(2,orgid);
		pt.setInt(3,cash_group);
		pt.setInt(4,bank_group);
	 	rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
			sub.addElement(rs.getString(2));
			major.addElement(sub);
			}
		return major;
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
	}//end of method
	

public double getOpeningBalance(int head_id,String date) throws Exception
    {
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
	   {

	   con						= util.DBConnectionManager.getConnectionFromPool();
	   double amt = 0;

	   int period_id  	= -1;
	   int org_id     	= -1;
	   double opn_bal	= 0;

	   pt = con.prepareStatement("select period_id,org_id,opn_Dr-opn_Cr from acc_config_head  where  id = ?");
	   pt.setInt(1,head_id);
	   rs = pt.executeQuery();
	   if(rs.next())
	       {
		   period_id 	= rs.getInt(1);
		   org_id 		= rs.getInt(2);
		   opn_bal		= rs.getDouble(3);
	       }
		int date_period = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
		date_period 	= rs.getInt(1);

		if(date_period >= period_id)
		amt = opn_bal;

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.user_date < ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
		amt += rs.getDouble(1);

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.user_date < ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
		amt = amt- rs.getDouble(1);

		return amt;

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

//////////////////////////////////////////////
public double getClosingBalance(int head_id,String date) throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs		= null;
	try
		{

		con					= util.DBConnectionManager.getConnectionFromPool();
		double amt = 0;

		int period_id  	= -1;
		int org_id     	= -1;
		double opn_bal	= 0;
	
		pt = con.prepareStatement("select period_id,org_id,opn_Dr-opn_Cr from acc_config_head  where  id = ?");
		
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}

		int date_period = -1;
		
		pt = con.prepareStatement("select id,period_start,period_end from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period 	= rs.getInt(1);
			}

		if(date_period >= period_id)
			amt = opn_bal;

	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.period_id = ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setInt(2,date_period);
		rs = pt.executeQuery();
		if(rs.next())
			amt += rs.getDouble(1);
	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.period_id = ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setInt(2,date_period);
		rs = pt.executeQuery();
		if(rs.next())
			amt = amt- rs.getDouble(1);
	
		return amt;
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

///////////////////////////////////////////////
public double getHeadTotalOpeningBalance(int org_id,int period_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double open_bal	= 0;
		/*
		pt = con.prepareStatement("select sum(a.open_bal) from acc_trans_period_totals a,acc_config_head b where a.head_id=b.id and b.org_id=? and a.period_id=? and a.open_bal!=0");
		pt.setInt(1,org_id);
		pt.setInt(2,period_id);
		rs = pt.executeQuery();
		if(rs.next())
			open_bal	= rs.getDouble(1);
		*/

		pt = con.prepareStatement("select sum(opn_Dr),sum(opn_Cr) from acc_config_head  where period_id=? and org_id=?");
		pt.setInt(1,period_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			open_bal	= (rs.getDouble(1) - rs.getDouble(2));

		return open_bal;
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

/////////////////////////////////////////////
public Vector getDebitTransaction(int head_id,String date) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector trans = new Vector();

	pt = con.prepareStatement("select distinct a.id,c.amt,e.code,a.vrno,b.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_db c,acc_trans_cr d,acc_config_vrtypes e where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and c.headid = ? and a.user_date = ? AND a.bounced_cheque=0");
	pt.setInt(1,head_id);
	pt.setString(2,date);
	rs = pt.executeQuery();

	int tid = 0;

	while(rs.next())
		{

		int temp_id = rs.getInt(1);

		if(tid==temp_id)
			continue;
		else
			tid = temp_id;


		Vector sub = new Vector();
		sub.addElement(rs.getString(2));

		sub.addElement(rs.getString(3));
		sub.addElement(rs.getString(4));
		sub.addElement(rs.getString(5));
		sub.addElement(rs.getString(6));

		trans.addElement(sub);

		}

	return trans;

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

public Vector getCreditTransaction(int head_id,String date) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	
	Vector trans = new Vector();

	pt = con.prepareStatement("select distinct a.id,c.amt,e.code,a.vrno,b.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_cr c,acc_trans_db d,acc_config_vrtypes e where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and c.headid = ? and a.user_date = ? AND a.bounced_cheque=0");
	pt.setInt(1,head_id);
	pt.setString(2,date);
	rs = pt.executeQuery();

	int tid = 0;

	while(rs.next())
		{

		int temp_id = rs.getInt(1);

		if(tid==temp_id)
			continue;
		else
			tid = temp_id;

		Vector sub = new Vector();
		sub.addElement(rs.getString(2));

		sub.addElement(rs.getString(3));
		sub.addElement(rs.getString(4));
		sub.addElement(rs.getString(5));
		sub.addElement(rs.getString(6));

		trans.addElement(sub);

		}

	return trans;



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
////////////..........................
public int InsertBankReconcilliation(int year,int month,String bank,double close_bal,double unpre_chq,double cre_amt,double first_tot,double deb_amt,double dep_amt,double second_tot,double rec_state,double bank_bal,double different,int userid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		pt = con.prepareStatement("insert into acc_bank_reconcilliation values(null,?,?,?,?,?,?,?,?,?,?,?,?,?,0,?,?,?)");
		pt.setInt(1,year);
		pt.setInt(2,month);
		pt.setInt(3,getBankId(bank.trim()));
		pt.setDouble(4,close_bal);
		pt.setDouble(5,unpre_chq);
		pt.setDouble(6,cre_amt);
		pt.setDouble(7,first_tot);
		pt.setDouble(8,deb_amt);
		pt.setDouble(9,dep_amt);
		pt.setDouble(10,second_tot);
		pt.setDouble(11,rec_state);
		pt.setDouble(12,bank_bal);
		pt.setDouble(13,different);
		pt.setInt(14,userid);
		pt.setDate(15,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(16,new java.sql.Time(System.currentTimeMillis()));
		pt.execute();
		
		int reconcilliation_id	= 0;	
		pt = con.prepareStatement("select max(id) from acc_bank_reconcilliation");
		rs = pt.executeQuery();
		if(rs.next())
			reconcilliation_id	= rs.getInt(1);

		//con.commit();
		
		return reconcilliation_id;
		}
	catch(Exception e)
		{
		System.out.println("Error While Reconcillation Entry : "+e);
		//con.rollback();
		return 0;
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
////////////////..................	
public Vector getBetDateDebitTransaction(int head_id,String date,String date1) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector trans = new Vector();

	pt = con.prepareStatement("select distinct a.id,c.amt,e.code,a.vrno,b.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_db c,acc_trans_cr d,acc_config_vrtypes e where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and c.headid = ? and a.user_date between ? and ? AND a.bounced_cheque=0");//bdd
	pt.setInt(1,head_id);
	pt.setString(2,date);
	pt.setString(3,date1);
	rs = pt.executeQuery();

	int tid = 0;

	while(rs.next())
		{

		int temp_id = rs.getInt(1);

		if(tid==temp_id)
			continue;
		else
			tid = temp_id;


		Vector sub = new Vector();
		sub.addElement(rs.getString(2));

		sub.addElement(rs.getString(3));
		sub.addElement(rs.getString(4));
		sub.addElement(rs.getString(5));
		sub.addElement(rs.getString(6));

		trans.addElement(sub);

		}

	return trans;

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

public Vector getBetDateCreditTransaction(int head_id,String date,String date1) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector trans = new Vector();

	pt = con.prepareStatement("select distinct a.id,c.amt,e.code,a.vrno,b.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_cr c,acc_trans_db d,acc_config_vrtypes e where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and c.headid = ? and a.user_date between ? and ? AND a.bounced_cheque=0");
	pt.setInt(1,head_id);
	pt.setString(2,date);
	pt.setString(3,date1);
	rs = pt.executeQuery();

	int tid = 0;

	while(rs.next())
		{

		int temp_id = rs.getInt(1);

		if(tid==temp_id)
			continue;
		else
			tid = temp_id;

		Vector sub = new Vector();
		sub.addElement(rs.getString(2));

		sub.addElement(rs.getString(3));
		sub.addElement(rs.getString(4));
		sub.addElement(rs.getString(5));
		sub.addElement(rs.getString(6));

		trans.addElement(sub);

		}

	return trans;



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
/////////////////........................ hide on 2016-12-14


/*public HashMap Reconcillation(String date1,String date2,int org_id)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
int trans_id=0;
HashMap major = new HashMap();

	int count = 0;

	pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from (acc_trans a left join acc_trans_db b on a.id and b.tid left join acc_trans_cr c on  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? order by a.user_date");
	pt.setString(1,date1);
	pt.setString(2,date2);
	pt.setInt(3,org_id);
	pt.setInt(4,org_id);

	rs = pt.executeQuery();
	while(rs.next())
		{
		int temp_trans =rs.getInt(1);

		if(trans_id != temp_trans)
			{

		trans_id = temp_trans;

		Vector maj_vec = new Vector();
		Vector trans_detail = new Vector();
		trans_detail.addElement(rs.getString(11));
		trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
		trans_detail.addElement(rs.getString(4));

		Hashtable db_hash = new Hashtable();
		Hashtable cr_hash = new Hashtable();

		maj_vec.addElement(trans_detail);
		maj_vec.addElement(db_hash);
		maj_vec.addElement(cr_hash);
		maj_vec.addElement(count+"");


		major.put(""+trans_id,maj_vec);

		count++;

			}



		Vector maj_vec 		=  (Vector)major.get(""+trans_id);

		Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
		Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);

		Vector db_details 	= new Vector();
		db_details.addElement(rs.getString(6));
		db_details.addElement(rs.getString(7));

		Vector cr_details 	= new Vector();
		cr_details.addElement(rs.getString(9));
		cr_details.addElement(rs.getString(10));


		db_hash.put(rs.getString(5),db_details);
		cr_hash.put(rs.getString(8),cr_details);



	}// end of while loop
return major;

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
public void update_reconcillation(int trans_id,Vector debit,Vector credit,String date_db,boolean check)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();


	if(debit.size()!=0)
		{
System.out.println("Check by arasu");
		for(int i=0;i<debit.size();i++)
			{
System.out.println("Inside Debit");
			Vector temp = (Vector)debit.elementAt(i);
			int id		= Integer.parseInt(temp.elementAt(0).toString());
			int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
			int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
			double amt	= Double.parseDouble(temp.elementAt(3).toString());

			pt = con.prepareStatement("update acc_trans_db set headid=? where id=? and tid=? and headid=?");
			pt.setInt(1,new_headid);
			pt.setInt(2,id);
			pt.setInt(3,trans_id);
			pt.setInt(4,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,new_headid);
			pt.executeUpdate();
			

			}///End of For Loop for Debit

		}///End of If Loop for Debit

	if(credit.size()!=0)
		{
		for(int i=0;i<credit.size();i++)
			{
System.out.println("Inside Credit");
			Vector temp = (Vector)credit.elementAt(i);
			int id		= Integer.parseInt(temp.elementAt(0).toString());
			int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
			int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
			double amt	= Double.parseDouble(temp.elementAt(3).toString());

			pt = con.prepareStatement("update acc_trans_cr set headid=? where id=? and tid=? and headid=?");
			pt.setInt(1,new_headid);
			pt.setInt(2,id);
			pt.setInt(3,trans_id);
			pt.setInt(4,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,new_headid);
			pt.executeUpdate();
			

			}///End of For Loop for Credit

		}///End of If Loop for Credit

	if(check)
		{
System.out.println("Inside Date Change");
		pt = con.prepareStatement("update acc_trans set user_date=? where id=?");
		pt.setString(1,date_db);
		pt.setInt(2,trans_id);
		pt.executeUpdate();
		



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



		pt = con.prepareStatement("update acc_trans_details set year=?,month=?,day=?,day_week =?,day_month = ?,day_year = ?,week_year = ?,week_month = ?  where trans_id = ?");
        		pt.setString(1,year);
        		pt.setString(2,month);
        		pt.setString(3,day);
       		pt.setString(4,day_week);
        		pt.setString(5,day_month);
        		pt.setString(6,day_year);
        		pt.setString(7,week_year);
        		pt.setString(8,week_month);
		pt.setInt(9,trans_id);
		pt.executeUpdate();
		
		con.commit();
		}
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

public void update_reconcillation(int trans_id,Vector debit,Vector credit,String date_db,boolean check,String nar,int no,double amount,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();	

		if(debit.size()!=0)
			{
			for(int i=0;i<debit.size();i++)
				{
System.out.println("Inside Debit");
				Vector temp = (Vector)debit.elementAt(i);
				int id		= Integer.parseInt(temp.elementAt(0).toString());
				int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
				int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
				double amt	= Double.parseDouble(temp.elementAt(3).toString());

				pt = con.prepareStatement("update acc_trans_db set headid=?,amt=? where id=? and tid=? and headid=? ");
				pt.setInt(1,new_headid);
				pt.setDouble(2,amount);
				pt.setInt(3,id);
				pt.setInt(4,trans_id);
				pt.setInt(5,old_headid);
				pt.executeUpdate();
			

				pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
				pt.setDouble(1,amt);
				pt.setInt(2,old_headid);
				pt.executeUpdate();
				
	
				pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
				pt.setDouble(1,amount);
				pt.setInt(2,new_headid);
				pt.executeUpdate();
			
				}///End of For Loop for Debit

			}///End of If for Debit

		if(credit.size()!=0)
			{
			for(int i=0;i<credit.size();i++)
				{
System.out.println("Inside Credit");
				Vector temp = (Vector)credit.elementAt(i);
				int id		= Integer.parseInt(temp.elementAt(0).toString());
				int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
				int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
				double amt	= Double.parseDouble(temp.elementAt(3).toString());

				pt = con.prepareStatement("update acc_trans_cr set headid=?,amt=? where id=? and tid=? and headid=?");
				pt.setInt(1,new_headid);
				pt.setDouble(2,amount);
				pt.setInt(3,id);
				pt.setInt(4,trans_id);
				pt.setInt(5,old_headid);
				pt.executeUpdate();
			
				pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
				pt.setDouble(1,amt);
				pt.setInt(2,old_headid);
				pt.executeUpdate();
				
				pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
				pt.setDouble(1,amount);
				pt.setInt(2,new_headid);
				pt.executeUpdate();
				
				}///End of For Loop for Credit

			}///End of If Loop for Credit

		if(check)
			{
System.out.println("Inside Date Change");
			pt = con.prepareStatement("update acc_trans set user_date=? where id=?");
			pt.setString(1,date_db);
			//pt.setString(2,vpat);
			pt.setInt(2,trans_id);
			pt.executeUpdate();

			StringTokenizer stk 	= 	new StringTokenizer(date_db,"/");
	
			int yy			=	Integer.parseInt(stk.nextToken());
			int mm			=	Integer.parseInt(stk.nextToken());
			int dd			=	Integer.parseInt(stk.nextToken());
	
			Calendar cal		= 	new GregorianCalendar();
			cal.set(yy,mm-1,dd);
	
			java.util.Date date	=	cal.getTime();

			String year 	  = new java.text.SimpleDateFormat ("yyyy").format(date);
			String month 	  = new java.text.SimpleDateFormat ("MM").format(date);
			String day	  	  = new java.text.SimpleDateFormat ("dd").format(date);
			String day_week   = new java.text.SimpleDateFormat ("EEEE").format(date);
			String day_year   = new java.text.SimpleDateFormat ("D").format(date);
			String day_month  = new java.text.SimpleDateFormat ("F").format(date);
			String week_year  = new java.text.SimpleDateFormat ("w").format(date);
			String week_month = new java.text.SimpleDateFormat ("W").format(date);
	
			pt = con.prepareStatement("update acc_trans_details set year=?,month=?,day=?,day_week =?,day_month = ?,day_year = ?,week_year = ?,week_month = ?  where trans_id = ?");
	        pt.setString(1,year);
	        pt.setString(2,month);
	        pt.setString(3,day);
	       	pt.setString(4,day_week);
	        pt.setString(5,day_month);
	        pt.setString(6,day_year);
	        pt.setString(7,week_year);
	        pt.setString(8,week_month);
			pt.setInt(9,trans_id);
			pt.executeUpdate();
			}

		pt = con.prepareStatement("update acc_trans set vrno=?,vpat=?,vamt=?,edited_uid=?,edited_date=?,edited_time=? where id = ?");
	    pt.setInt(1,no);
	    pt.setString(2,nar);
	    pt.setDouble(3,amount);
	    pt.setInt(4,uid);
	    pt.setDate(5,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(6,new java.sql.Time(System.currentTimeMillis()));
		pt.setInt(7,trans_id);
		pt.executeUpdate();
		con.commit();	
		}
	catch(Exception e)
		{
		System.out.println("Error "+e);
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

/*public ResultSet getAccountingPeriods(int org_id) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
		{
	
		con					= util.DBConnectionManager.getConnectionFromPool();

	 pt = con.prepareStatement("select date_format(period_start,'%d/%m/%Y'),date_format(period_end,'%d/%m/%Y'),date_format(period_start,'%Y/%m/%d'),date_format(period_end,'%Y/%m/%d'),id from acc_config_org_periods where orgid = ?");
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
*/

///////////////////////////////////////.........................................................................

public Vector getAccountingPeriods1(int org_id) throws Exception
{
	Connection con          =null;
	PreparedStatement pt    =null;
	ResultSet rs            =null;
	try
	{
		con           =util.DBConnectionManager.getConnectionFromPool();
		Vector vec =new Vector();
		pt = con.prepareStatement("select date_format(period_start,'%d/%m/%Y'),date_format(period_end,'%d/%m/%Y'),date_format(period_start,'%Y/%m/%d'),date_format(period_end,'%Y/%m/%d'),id from acc_config_org_periods where orgid = ?");
		pt.setInt(1,org_id);
		rs=pt.executeQuery();
		while(rs.next())
		{
		
			Vector vec1 =new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
			vec1.addElement(rs.getString(5));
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

//////////////////////////////////////...........................................................................
	public String getOrgName(int id) throws Exception
		{
			Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	 pt = con.prepareStatement("select name from acc_config_organisation where id = ?");
	pt.setInt(1,id);
	 rs = pt.executeQuery();
	if(rs.next())

		return 	rs.getString(1);

	else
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
public Hashtable getHeadTotals(String type,String start_db,String end_db,boolean is_period,int period_id,int org_id) throws Exception
{
Connection con 			= null;
PreparedStatement pt	= null;
ResultSet rs			= null;
try
	{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	
	Hashtable hash = new Hashtable();
		
	if(!is_period)
		{
		pt = con.prepareStatement(" select a.id,a.name,sum(c.amt),d.id from acc_config_head a,acc_trans b,acc_trans_db c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ? and b.user_date between ? and ? and a.org_id=?  and b.orgid=a.org_id AND b.bounced_cheque=0 group by a.name ");
		pt.setString(1,type);
		pt.setString(2,start_db);
		pt.setString(3,end_db);
		pt.setInt(4,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec = new Vector();
			vec.addElement(rs.getString(2));
			vec.addElement(new Double(rs.getDouble(3)));
			vec.addElement(rs.getInt(4)+"");
			hash.put(rs.getString(1),vec);
			}
		}// end of if
	else
		{
		pt = con.prepareStatement("select a.id,a.name,sum(c.amt),d.id from acc_config_head a,acc_trans b,acc_trans_db c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ?  and b.period_id = ? and a.org_id=?  and b.orgid=a.org_id AND b.bounced_cheque=0 group by a.name ");
		pt.setString(1,type);
		pt.setInt(2,period_id);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec = new Vector();
			vec.addElement(rs.getString(2));
			vec.addElement(new Double(rs.getDouble(3)));
			vec.addElement(rs.getInt(4)+"");
			hash.put(rs.getString(1),vec);			
			}
		}// end of else	
	if(!is_period)
		{
		pt = con.prepareStatement("select a.id,a.name,sum(c.amt),d.id from acc_config_head a,acc_trans b,acc_trans_cr c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ? and b.user_date between ? and ?  and a.org_id=?   and b.orgid=a.org_id AND b.bounced_cheque=0 group by a.name");
		pt.setString(1,type);
		pt.setString(2,start_db);
		pt.setString(3,end_db);
		pt.setInt(4,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{		
			String id	= rs.getString(1);
			
			Vector vec = (Vector)hash.get(id);
			if(vec==null)
				{
				vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(-rs.getDouble(3)));
				vec.addElement(rs.getInt(4)+"");
				hash.put(id,vec);
				}		
			else
				{
				double val = ((Double)vec.elementAt(1)).doubleValue();
				vec.setElementAt(new Double(val-rs.getDouble(3)),1);
				hash.put(id,vec);
				}
			} // end of while loop
		} // end of if not period
	else
		{		
		pt = con.prepareStatement("select a.id,a.name,sum(c.amt),d.id from acc_config_head a,acc_trans b,acc_trans_cr c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ?  and b.period_id = ? and a.org_id=?   and b.orgid=a.org_id AND b.bounced_cheque=0 group by a.name");
		pt.setString(1,type);
		pt.setInt(2,period_id);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{		
			String id	= rs.getString(1);
			
			Vector vec = (Vector)hash.get(id);
			if(vec==null)
				{
				vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(-rs.getDouble(3)));
				vec.addElement(rs.getInt(4)+"");
				hash.put(id,vec);
				}			
			else
				{
				double val = ((Double)vec.elementAt(1)).doubleValue();
				vec.setElementAt(new Double(val-rs.getDouble(3)),1);
				hash.put(id,vec);
				}
			} // end of while loop		
		}// end of else		
	if(is_period)
		{		
		pt = con.prepareStatement("select a.id,opn_Dr,opn_Cr,a.name,b.id from acc_config_head a,acc_config_maj_types b where b.id = a.type_id and b.class = ? and a.create_date between ? and ?  and a.org_id=?");
		pt.setString(1,type);
		pt.setString(2,start_db);
		pt.setString(3,end_db);
		pt.setInt(4,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			String id	= rs.getString(1);
			Vector vec 	= (Vector)hash.get(id);
			
			if(vec!=null)
				{
				double val 	= ((Double)vec.elementAt(1)).doubleValue()+rs.getDouble(2)-rs.getDouble(3);
				vec.setElementAt(new Double(val),1);
				hash.put(id,vec);
				}
			else
				{
				vec = new Vector();
				vec.addElement(rs.getString(4));
				vec.addElement(new Double(rs.getDouble(2)-rs.getDouble(3)));
				vec.addElement(rs.getString(5));
				hash.put(id,vec);			
				}
			}
		}
//System.out.println("hashtab  "+hash);		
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
/////////////////////////
	// end of method
/// Get Head's Opening Balance [27.09.2004] /////

public ResultSet get_head_openingbalance(int org_id,int period_id) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select id,name,opn_Dr,opn_Cr from acc_config_head where org_id=? and period_id=? and (opn_Dr!=0 or opn_Cr!=0)");
	pt.setInt(1,org_id);
	pt.setInt(2,period_id);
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
public Hashtable year_comparison_cr(String year,int headid)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Hashtable hash = new Hashtable();
	pt = con.prepareStatement("select sum(a.amt),monthname(b.enter_date) from acc_trans_cr a,acc_trans b,acc_trans_details c,acc_config_head d where a.tid=b.id and b.id = c.trans_id and a.headid=d.id and a.headid=? and c.year=? group by month(b.enter_date) AND b.bounced_cheque=0");
	pt.setInt(1,headid);
	pt.setString(2,year);
	rs=pt.executeQuery();
	while(rs.next())
		{
		hash.put(rs.getString(2),rs.getString(1));
		}
	pt = con.prepareStatement("select budget_amt from acc_budget where head_id=? and year=?");
	pt.setInt(1,headid);
	pt.setString(2,year);
	rs=pt.executeQuery();
	while(rs.next())
		hash.put("budget",rs.getString(1));
	return	hash;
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
public Hashtable year_comparison_db(String year,int headid)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Hashtable hash = new Hashtable();
	pt = con.prepareStatement("select sum(a.amt),monthname(b.enter_date) from acc_trans_cr a,acc_trans b,acc_trans_details c,acc_config_head d where a.tid=b.id and b.id = c.trans_id and a.headid=d.id and a.headid=? and c.year=? group by month(b.enter_date) AND b.bounced_cheque=0");
	pt.setInt(1,headid);
	pt.setString(2,year);
	rs=pt.executeQuery();
	while(rs.next())
		{
		hash.put(rs.getString(2),rs.getString(1));
		}
	pt = con.prepareStatement("select budget_amt from acc_budget where head_id=? and year=?");
	pt.setInt(1,headid);
	pt.setString(2,year);
	rs=pt.executeQuery();
	while(rs.next())
		hash.put("budget",rs.getString(1));
	return	hash;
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
public ResultSet getmonths() throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	 pt = con.prepareStatement("select id,name from admin_months");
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
public Hashtable month_comparison_cr(String year,int disp_id,int month)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Hashtable hash = new Hashtable();
pt = con.prepareStatement("select sum(a.paid),dayofmonth(a.date) from ph_bills a,ph_bills_order b where a.order_id=b.id and a.year=? and a.store_id=? and  a.month=? and a.is_submitted=1 group by dayofmonth(a.date)");
	pt.setString(1,year);
	pt.setInt(2,disp_id);
	pt.setInt(3,month);
	rs=pt.executeQuery();
	while(rs.next())
		{
		hash.put(rs.getString(2),rs.getString(1));
		}
	return	hash;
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
public Hashtable month_comparison_db(String year,int headid,int month)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Hashtable hash = new Hashtable();
	pt = con.prepareStatement("select sum(a.amt),dayofmonth(b.enter_date) from acc_trans_db a,acc_trans b,acc_trans_details c,acc_config_head d where a.tid=b.id and b.id = c.trans_id and a.headid=d.id and a.headid=? and c.year=? and c.month=? group by dayofmonth(b.enter_date) AND b.bounced_cheque=0");
	pt.setInt(1,headid);
	pt.setString(2,year);
	pt.setInt(3,month);
	rs=pt.executeQuery();
	while(rs.next())
		{
		hash.put(rs.getString(2),rs.getString(1));
		}
	return	hash;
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
public Vector budget_income(int year,int headid,int org_id)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();
	for(int i=year-3;i<year;i++)
		{
		double total=0;
		pt = con.prepareStatement("Select sum(a.amt) from acc_trans_cr a,acc_trans b, acc_trans_details c,acc_config_head d where a.tid=b.id and b.id=c.trans_id and a.headid=d.id and c.year=? and d.id=? AND b.bounced_cheque=0");
		pt.setString(1,i+"");
		pt.setInt(2,headid);
		rs=pt.executeQuery();
		if(rs.next())
			{
			total=rs.getDouble(1);
			}
		vec.addElement(total+"");
		}
	return	vec;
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
public void insertBudget(Vector vec,int year,int org_id,int uid)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	for(int i=0;i<vec.size();i++)
		{
		Vector sub=(Vector)vec.elementAt(i);
		pt = con.prepareStatement("select * from acc_budget where head_id=? and year=? and org_id=?");
		pt.setInt(1,Integer.parseInt(sub.elementAt(0).toString()));
		pt.setInt(2,year);
		pt.setInt(3,org_id);
		rs=pt.executeQuery();
		if(rs.next())
			continue;

		pt = con.prepareStatement("insert into acc_budget values(null,?,?,?,?,?,?,?)");
		pt.setInt(1,Integer.parseInt(sub.elementAt(0).toString()));
		pt.setInt(2,org_id);
		pt.setString(3,sub.elementAt(1).toString());
		pt.setInt(4,year);
		pt.setDate(5,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(6,new java.sql.Time(System.currentTimeMillis()));
		pt.setInt(7,uid);
		pt.executeUpdate();
		
		con.commit();
		}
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
public Vector budget_expense(int year,int headid,int org_id)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();
	for(int i=year-3;i<year;i++)
		{
		double total=0;
		pt = con.prepareStatement("Select sum(a.amt) from acc_trans_db a,acc_trans b, acc_trans_details c,acc_config_head d where a.tid=b.id and b.id=c.trans_id and a.headid=d.id and c.year=? and d.id=?");
		pt.setString(1,i+"");
		pt.setInt(2,headid);
		rs=pt.executeQuery();
		if(rs.next())
			{
			total=rs.getDouble(1);
			}
		vec.addElement(total+"");
		}
	return	vec;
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
public ResultSet getbudgetedAmt(int year,int org_id,String type)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	pt = con.prepareStatement("select b.name,a.budget_amt,d.name,a.date from acc_budget a,acc_config_head b,acc_config_maj_types c,admin_users d where a.head_id=b.id and b.org_id = a.org_id and b.type_id=c.id and c.class=? and a.year=? and a.uid=d.id and a.org_id=?");
	pt.setString(1,type);
	pt.setInt(2,year);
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
public Hashtable getProfitOrLoss(String type,String start_db,String end_db,boolean is_period,int period_id,int org_id) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	Hashtable hash = new Hashtable();

	if(!is_period)
		{
		pt = con.prepareStatement(" select a.id,a.name,sum(c.amt) from acc_config_head a,acc_trans b,acc_trans_db c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ? and b.user_date between ? and ? and a.org_id=?  and b.orgid=a.org_id group by a.name ");
		pt.setString(1,type);
		pt.setString(2,start_db);
		pt.setString(3,end_db);
		pt.setInt(4,org_id);
		rs = pt.executeQuery();
			while(rs.next())
				{
				Vector vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(rs.getDouble(3)));
				hash.put(rs.getString(1),vec);
				}

		}// end of if

	else
		{

	pt = con.prepareStatement("select a.id,a.name,sum(c.amt) from acc_config_head a,acc_trans b,acc_trans_db c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ?  and b.period_id <= ? and a.org_id=?  and b.orgid=a.org_id group by a.name ");
	pt.setString(1,type);
	pt.setInt(2,period_id);
	pt.setInt(3,org_id);
	rs = pt.executeQuery();
		while(rs.next())
			{
				Vector vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(rs.getDouble(3)));
				hash.put(rs.getString(1),vec);

			}


		}// end of else

	if(!is_period)
		{

	pt = con.prepareStatement("select a.id,a.name,sum(c.amt) from acc_config_head a,acc_trans b,acc_trans_cr c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ? and b.user_date between ? and ?  and a.org_id=?   and b.orgid=a.org_id group by a.name");
	pt.setString(1,type);
	pt.setString(2,start_db);
	pt.setString(3,end_db);
	pt.setInt(4,org_id);
	rs = pt.executeQuery();
		while(rs.next())
			{

				String id	= rs.getString(1);

				Vector vec = (Vector)hash.get(id);
				if(vec==null)
					{
				vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(-rs.getDouble(3)));
				hash.put(id,vec);
					}

				else
					{


				double val = ((Double)vec.elementAt(1)).doubleValue();
				vec.setElementAt(new Double(val-rs.getDouble(3)),1);
				hash.put(id,vec);
					}


			} // end of while loop

		} // end of if not period
	else
		{

	pt = con.prepareStatement("select a.id,a.name,sum(c.amt) from acc_config_head a,acc_trans b,acc_trans_cr c,acc_config_maj_types d where a.id = c.headid and b.id = c.tid and d.id = a.type_id and d.class = ?  and b.period_id <= ? and a.org_id=?   and b.orgid=a.org_id group by a.name");
	pt.setString(1,type);
	pt.setInt(2,period_id);
	pt.setInt(3,org_id);
	rs = pt.executeQuery();
		while(rs.next())
			{

				String id	= rs.getString(1);

				Vector vec = (Vector)hash.get(id);
				if(vec==null)
					{
				vec = new Vector();
				vec.addElement(rs.getString(2));
				vec.addElement(new Double(-rs.getDouble(3)));
				hash.put(id,vec);
					}

				else
					{


				double val = ((Double)vec.elementAt(1)).doubleValue();
				vec.setElementAt(new Double(val-rs.getDouble(3)),1);
				hash.put(id,vec);
					}


			} // end of while loop



		}// end of else


	if(is_period)
		{

		pt = con.prepareStatement("select a.id,opn_Dr,opn_Cr,a.name from acc_config_head a,acc_config_maj_types b where b.id = a.type_id and b.class = ? and a.period_id<=?  and a.org_id=?");
		pt.setString(1,type);
		pt.setInt(2,period_id);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		while(rs.next())
		{

				String id	= rs.getString(1);
				Vector vec 	= (Vector)hash.get(id);

				if(vec!=null)
					{
				double val 	= ((Double)vec.elementAt(1)).doubleValue()+rs.getDouble(2)-rs.getDouble(3);
				vec.setElementAt(new Double(val),1);
				hash.put(id,vec);
					}
				else
					{
				vec = new Vector();
				vec.addElement(rs.getString(4));
				vec.addElement(new Double(rs.getDouble(2)-rs.getDouble(3)));
				hash.put(id,vec);

					}


		}



		}

		return hash;
}// end of method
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
public int getstore_org(int store_id)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	int org_id=0;
	pt=con.prepareStatement("select org_id from ph_config_stores where id=?");
	pt.setInt(1,store_id);
	 rs=pt.executeQuery();
	if(rs.next())
	org_id=rs.getInt(1);

	return org_id;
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
public Vector getReceiptAndPaymentAc(int bank_group,int cash_group,int org_id,String date) throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec = new Vector();
	Vector db_vec=new Vector();
	Vector cr_vec=new Vector();

	pt = con.prepareStatement("select distinct a.id,c.amt,d.amt,e.code,a.vrno,g.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_cr c,acc_trans_db d,acc_config_vrtypes e,acc_config_maj_types f,acc_config_head g where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and g.id=c.headid   and a.user_date = ? and a.orgid=? and c.amt!=0 and d.amt!=0 and a.bounced_cheque=0");

	pt.setString(1,date);
	pt.setInt(2,org_id);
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
		db_vec.addElement(sub);
		}

	pt = con.prepareStatement("select distinct a.id,d.amt,c.amt,e.code,a.vrno,g.name,a.vpat from acc_trans a,acc_config_head b,acc_trans_db c,acc_trans_cr d,acc_config_vrtypes e,acc_config_maj_types f,acc_config_head g where a.id = c.tid and a.id = d.tid and b.id = d.headid and e.vid = a.vrtype and c.headid=g.id  and a.user_date =? and a.orgid=? and c.amt!=0 and a.bounced_cheque=0");

	pt.setString(1,date);
	pt.setInt(2,org_id);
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
		cr_vec.addElement(sub);
		}

	vec.addElement(db_vec);
	vec.addElement(cr_vec);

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
/////////////////////////////
public Vector getMedicinePatientList(String date,int disp_id,String time)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec=new Vector();
	 pt=con.prepareStatement("select a.order_id,a.bill_display,a.paid,b.display_number,b.name,c.details from ph_bills_order c,(ph_bills a left join rec_patient b on a.pat_id = b.id),admin_users d where a.order_id = c.id and a.uid=d.id and a.date=? and a.store_id=? and a.is_submitted=1 and hour(a.time)= ?");
	pt.setString(1,date);
	pt.setInt(2,disp_id);
	pt.setString(3,time);
	rs=pt.executeQuery();
	while(rs.next())
		{

		Vector vec1 = new Vector();

		int order_id = rs.getInt(1);

		vec1.addElement(order_id+"");
		vec1.addElement(rs.getString(2));
		vec1.addElement(rs.getString(3));
		vec1.addElement(rs.getString(4));
		vec1.addElement(rs.getString(5));
		vec1.addElement(rs.getString(6));
		Vector sub=new Vector();
		
		pt=con.prepareStatement("select g.name,f.batch_no,e.units from ph_bills_order c,(ph_bills a left join rec_patient b on a.pat_id = b.id),admin_users d,ph_bills_order_details e,ph_batch f,ph_prods g where a.order_id = c.id and a.uid=d.id and e.order_id=a.order_id and e.batch_id=f.id and f.prods_id=g.id and a.is_submitted=1 and a.order_id=?");
		pt.setInt(1,order_id);
		ResultSet rs1=pt.executeQuery();
		while(rs1.next())
			{
			Vector sub1=new Vector();
			sub1.addElement(rs1.getString(1));
			sub1.addElement(rs1.getString(2));
			sub1.addElement(rs1.getString(3));
			sub.addElement(sub1);
			}
		vec1.addElement(sub);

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
public Hashtable year_comparison_cr1(String year,int disp_id)throws Exception
	{
		Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	Hashtable hash = new Hashtable();
	pt = con.prepareStatement("select sum(a.paid),monthname(b.date) from ph_bills a,ph_bills_order b where a.order_id=b.id and a.store_id=? and a.year=? and a.is_submitted=1 group by month(b.date)");
	pt.setInt(1,disp_id);
	pt.setString(2,year);
	rs=pt.executeQuery();
	while(rs.next())
		{
		hash.put(rs.getString(2),rs.getString(1));
		}
	
	return	hash;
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
///////////.............
public int GetOrgPeriod(int org_id)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();	
	int period_id=0;
	pt=con.prepareStatement("select max(id) from acc_config_org_periods where orgid=? and is_period_closed=0");
	pt.setInt(1,org_id);
	 rs=pt.executeQuery();
	if(rs.next())
		{
		period_id=rs.getInt(1);
		}
	return period_id;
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
//////////////.............

public double getGroupOpeningBalance(int type_id,String date) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	try
		{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	double amt = 0;
	
	int period_id  	= -1;
	int org_id     	= 1;
	double opn_bal	= 0;

	pt = con.prepareStatement("select id from acc_config_head where type_id=? and org_id=?");
	pt.setInt(1,type_id);
	pt.setInt(2,org_id);
	rs1 = pt.executeQuery();
	while(rs1.next())
		{
		int head_id	= rs1.getInt(1);
		
		pt = con.prepareStatement("select period_id,org_id,opn_Dr from acc_config_head  where  id = ?");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
		{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
		}
	
	
		int date_period = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
		{
			date_period 	= rs.getInt(1);
	
		}
	
	
		if(date_period >= period_id)
			amt = opn_bal;
	
	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.user_date < ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
			amt += rs.getDouble(1);
	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.user_date < ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
			amt = amt- rs.getDouble(1);
		}
		
	return amt;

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
		
	if (rs1 != null)
		{
		try	 { rs1.close(); } catch (SQLException e) { ; }
		rs1 = null;
		}
		    		
	if(con!= null)			
		{
		try{con.close();}catch(Exception e){}
		con = null;	
		}
	}

}
////////////////...........

public double getGroupClosingBalance(int type_id,String date) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	double amt 		= 0;
	int period_id  	= -1;
	int org_id     	= 1;
	double opn_bal	= 0;

	pt = con.prepareStatement("select id from acc_config_head where type_id=? and org_id=?");
	pt.setInt(1,type_id);
	pt.setInt(2,org_id);
	rs1 = pt.executeQuery();
	while(rs1.next())
		{
		int head_id	= rs1.getInt(1);
		
		pt = con.prepareStatement("select period_id,org_id,opn_Dr from acc_config_head  where  id = ?");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}
	
		int date_period = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period 	= rs.getInt(1);
			}
	
		if(date_period >= period_id)
			amt = opn_bal;
	
	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.user_date <= ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
			amt += rs.getDouble(1);
	
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.user_date <= ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		rs = pt.executeQuery();
		if(rs.next())
			amt = amt- rs.getDouble(1);
		}
	
	return amt;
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
	
	if (rs1 != null)
		{
		try	 { rs1.close(); } catch (SQLException e) { ; }
		rs1 = null;
		}
		    		
	if(con!= null)			
		{
		try{con.close();}catch(Exception e){}
		con = null;	
		}
	}

}
/////////////////................

public Vector getPatientDetails(String reg_no) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec = new Vector();
		pt = con.prepareStatement("select b.name1,b.name2,b.sex,b.dob,b.gtype,b.gname1,b.gname2,b.add1,b.ref_dr,c.name,d.name,e.name,f.name,g.name,b.salary,b.phone,b.email,h.name,b.g_salary,i.name,a.id,i.color from rec_patient a,rec_patient_details b,rec_config_ad_village c,rec_config_ad_taluk d,rec_config_ad_district e,rec_config_ad_state f,rec_config_msc_occupation g,rec_config_msc_occupation h,rec_config_msc_cardtypes i where a.id = b.pat_id and b.village_id = c.id and b.taluk_id = d.id and b.district_id = e.id and b.state_id = f.id and b.occupation_id = g.id and b.g_occupation_id = h.id and b.card_type = i.id and a.display_number = ?");
		pt.setString(1,reg_no);
		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));	//Name1
			vec.addElement(rs.getString(2));	
			vec.addElement(rs.getString(3));	//Sex
			vec.addElement(getAge(rs.getDate(4)));	//Age
			vec.addElement(rs.getString(8));	//Street
			vec.addElement(rs.getString(10));	//Village
			vec.addElement(rs.getString(11));	//post
			vec.addElement(rs.getString(12));	//District
			vec.addElement(rs.getString(13));	//State
			vec.addElement(rs.getString(16));	//Phone
			vec.addElement(rs.getString(17));
			vec.addElement(rs.getString(5));	//Gtype 11
			vec.addElement(rs.getString(6));
			vec.addElement(rs.getString(7));
			vec.addElement(rs.getString(14));	//occ 14
			vec.addElement(rs.getString(15));
			vec.addElement(rs.getString(18));	//g_occ 16
			vec.addElement(rs.getString(19));
			vec.addElement(rs.getString(9));	//Ref Doc
			vec.addElement(rs.getString(21));	//Pat_id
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
//////////////////////////////////...............
public String getAge(java.sql.Date dob)throws Exception
	{
	long diff = System.currentTimeMillis()-dob.getTime();

	double days = diff/(24*3600000);

	days = Math.ceil(days);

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
			summary += remain_months +"Months ";

		return summary;
		}
	else
		{
		return new Integer((int)(days/365)).toString()+" Years";
		}
	}
//////////////..............
public HashMap BankReconcillationRegister(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;
	
		//pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? and a.col_id=0 and f.type_id = 3 and a.vrtype = 1 and a.vrtype = 4 and a.trans_cheque = 0 order by a.user_date");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id AND b.tid LEFT JOIN acc_trans_cr c ON  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND f.type_id = 3 AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 1 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,a.transfer_cheque  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 ORDER BY a.user_date,a.vrtype");
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,a.transfer_cheque,a.is_cheque,a.bounced_cheque FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 11) AND (b.headid = ? OR c.headid = ?) AND a.transfer_cheque = 1  ORDER BY a.user_date,a.vrtype");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
				trans_detail.addElement(rs.getString(13));
				trans_detail.addElement(rs.getString(14));
				trans_detail.addElement(rs.getString(15));
	
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////////..........
public Vector getDebitHeads(int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("select b.id,b.name from acc_config_debtors a,acc_config_head b where a.org_id=b.org_id and a.head_id=b.id and a.is_patient_account=0 and b.org_id=? order by name");
		pt.setInt(1,org_id);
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
////////////............
public Vector getTrailbalance(int period_id,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs2			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		int count			= 0;

		pt = con.prepareStatement("select count(*) from acc_config_head where org_id=? and is_group=0");
		pt.setInt(1,org_id);
		rs2 = pt.executeQuery();
		if(rs2.next())
			count	= rs2.getInt(1);

		for(int i=0;i<=count;i++)
			{
			Connection con1 		= null;
			PreparedStatement pt1 	= null;
			ResultSet rs			= null;
			ResultSet rs1			= null;

		try
			{
			con1				= util.DBConnectionManager.getConnectionFromPool();
			//pt1 = con1.prepareStatement("select id,name from acc_config_head where org_id=? order by name limit "+i+",200");
			pt1 = con1.prepareStatement("select a.id,a.name,b.name,c.name from acc_config_maj_types b,acc_config_head a left outer join acc_config_head c on a.grp=c.id where a.type_id=b.id and a.is_group=0 and a.org_id=? order by b.name,c.name,a.name limit "+i+",100");
			pt1.setInt(1,org_id);
			rs = pt1.executeQuery();
			while(rs.next())
				{
				int head_id		= rs.getInt(1);
				String head_name= rs.getString(2);
				String grp_name	= rs.getString(3);
				if(rs.getString(4) != null)
					grp_name	= rs.getString(4);

				double amt		= 0;

				pt1 = con1.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_db b where a.id=b.tid and a.period_id=? and a.orgid=? and b.headid=? and a.vrtype!=5 AND a.bounced_cheque=0");
				pt1.setInt(1,period_id);
				pt1.setInt(2,org_id);
				pt1.setInt(3,head_id);
				rs1 = pt1.executeQuery();
				if(rs1.next())
					amt	= rs1.getDouble(1);

				pt1 = con1.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_cr b where a.id=b.tid and a.period_id=? and a.orgid=? and b.headid=? and a.vrtype!=5 AND a.bounced_cheque=0");
				pt1.setInt(1,period_id);
				pt1.setInt(2,org_id);
				pt1.setInt(3,head_id);
				rs1 = pt1.executeQuery();
				if(rs1.next())
					amt	-= rs1.getDouble(1);

				pt1 = con1.prepareStatement("select opn_Dr,opn_Cr from acc_config_head  where period_id=? and org_id=? and id=?");
				pt1.setInt(1,period_id);
				pt1.setInt(2,org_id);
				pt1.setInt(3,head_id);
				rs1 = pt1.executeQuery();
				if(rs1.next())
					amt	+= (rs1.getDouble(1) - rs1.getDouble(2));

				/*
				pt1 = con1.prepareStatement("select open_bal from acc_trans_period_totals  where period_id=? and head_id=?");
				pt1.setInt(1,period_id);
				pt1.setInt(2,head_id);
				rs1 = pt1.executeQuery();
				if(rs1.next())
					amt	+= rs1.getDouble(1);
				*/
				if(amt != 0)
					{
					Vector vec1	= new Vector();
					vec1.addElement(head_id+"");
					vec1.addElement(head_name);
					vec1.addElement(new Double(amt));
					vec1.addElement(grp_name);
					vec.addElement(vec1);
					}
				}

			i	+= 99;
			}
		catch(Exception e)
				{
				System.out.println("Error :"+e);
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
				if (pt1 != null)
					{
		      		try	 { pt1.close(); } catch (SQLException e) { ; }
		      		pt1 = null;
					}
				if(con1!= null)
					{
					try{con1.close();}catch(Exception e){}
					con1 = null;
					}
				}
			}

		return vec;
		}
	finally
		{
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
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


public int insertCompanyPatientDetails(String desig,String staff_no,String relation,String ref_no,String station,String letter_date,String from_date,String to_date,int comp_id,int pat_id,int org_id,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		pt = con.prepareStatement("insert into acc_company_pat_details values(null,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,0,0,0,0)");
		pt.setInt(1,comp_id);
		pt.setInt(2,pat_id);
		pt.setInt(3,org_id);
		pt.setString(4,desig);
		pt.setString(5,staff_no);
		pt.setString(6,relation);
		pt.setString(7,ref_no);
		pt.setString(8,station);
		pt.setString(9,letter_date);
		pt.setString(10,from_date);
		pt.setString(11,to_date);
		pt.setDate(12,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(13,new java.sql.Time(System.currentTimeMillis()));
		pt.setInt(14,uid);
		pt.executeUpdate();
		
		con.commit();
		
		int det_id	= 0;
		pt = con.prepareStatement("select max(id) from acc_company_pat_details");
		rs = pt.executeQuery();
		if(rs.next())
			det_id	= rs.getInt(1);
			
		return det_id;
				}
	catch(Exception e)
		{
		System.out.println("Error "+e);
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
//////////................

public boolean checkCompanyDetailsAdded(int pat_id,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		boolean is_added	= false;
		
		pt = con.prepareStatement("select * from acc_company_pat_details where is_finished=0 and pat_id=? and org_id=?");
		pt.setInt(1,pat_id);
		pt.setInt(2,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			is_added	= true;
		
		return is_added;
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
//////////...........

public Vector getCompanyDetails(int det_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec	= new Vector();
		pt = con.prepareStatement("select a.desig,a.staff_no,a.relation,a.ref_no,a.station,date_format(a.letter_date,'%d/%m/%Y'),date_format(a.from_date,'%d/%m/%Y'),date_format(a.to_date,'%d/%m/%Y'),b.name,c.display_number from acc_company_pat_details a,acc_config_head b,rec_patient c where a.comp_acc_id=b.id and a.pat_id=c.id and a.id=?");
		pt.setInt(1,det_id);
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
			vec.addElement(rs.getString(9));
			vec.addElement(rs.getString(10));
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
///////////...........

public Vector getPatientCompanyDetails(int pat_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec	= new Vector();
		pt = con.prepareStatement("select a.desig,a.staff_no,a.relation,a.ref_no,a.station,date_format(a.letter_date,'%d/%m/%Y'),date_format(a.from_date,'%d/%m/%Y'),date_format(a.to_date,'%d/%m/%Y'),a.comp_acc_id,c.display_number,a.id from acc_company_pat_details a,acc_config_head b,rec_patient c where a.comp_acc_id=b.id and a.pat_id=c.id and a.is_finished=0 and c.id=?");
		pt.setInt(1,pat_id);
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
			vec.addElement(rs.getString(9));
			vec.addElement(rs.getString(10));
			vec.addElement(rs.getString(11));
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
///////////..........
/*public int getBankId(String name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		int bank_id			= 0;
		pt = con.prepareStatement("select id from acc_config_head where name like ?");
		pt.setString(1,"%"+name+"%");
		rs = pt.executeQuery();
		if(rs.next())
			bank_id	= rs.getInt(1);
		return bank_id;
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
	
	public int getBankId(String name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		int bank_id			= 0;
		pt = con.prepareStatement("select id from acc_config_head where name = ?");
		pt.setString(1,name);
		rs = pt.executeQuery();
		if(rs.next())
			bank_id	= rs.getInt(1);
		return bank_id;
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
////////////.............

public void updateCompanyPatientDetails(String desig,String staff_no,String relation,String ref_no,String station,String letter_date,String from_date,String to_date,int comp_id,int det_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		pt = con.prepareStatement("update acc_company_pat_details set desig=?,staff_no=?,relation=?,ref_no=?,station=?,letter_date=?,from_date=?,to_date=?,comp_acc_id=? where id=?");
		pt.setString(1,desig);
		pt.setString(2,staff_no);
		pt.setString(3,relation);
		pt.setString(4,ref_no);
		pt.setString(5,station);
		pt.setString(6,letter_date);
		pt.setString(7,from_date);
		pt.setString(8,to_date);
		pt.setInt(9,comp_id);
		pt.setInt(10,det_id);
		pt.executeUpdate();
		
		con.commit();
				}
	catch(Exception e)
		{
		System.out.println("Error "+e);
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
//////////////..............
public HashMap BankReconcillation(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;
	
		//pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? and a.col_id=0 and f.type_id = 3 and a.vrtype = 1 and a.vrtype = 4 and a.trans_cheque = 0 order by a.user_date");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id AND b.tid LEFT JOIN acc_trans_cr c ON  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND f.type_id = 3 AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 ORDER BY a.user_date,a.vrtype");
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 AND a.bounced_cheque = 0 AND a.vrtype!=5 ORDER BY a.user_date,a.vrtype");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
	
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////////..........
public Vector getCompanyMonthlySummary(String year,int month,int comp_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec	= new Vector();
		Vector sub	= new Vector();
		pt = con.prepareStatement("select a.pat_id,b.display_number,b.name,c.desig,c.staff_no,c.relation,c.ref_no,c.station,date_format(c.from_date,'%d/%m/%Y'),date_format(c.to_date,'%d/%m/%Y') from rec_patient b,(acc_company_account_receivables a left join acc_company_pat_details c on a.pat_id=c.pat_id and a.head_id=c.comp_acc_id and a.date between c.from_date and c.to_date) where a.pat_id=b.id and year(date)=? and month(date)=? and head_id=? group by a.pat_id order by b.name");
		pt.setString(1,year);
		pt.setInt(2,month);
		pt.setInt(3,comp_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			int pat_id	= rs.getInt(1);
			
			vec1.addElement(pat_id+"");
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
			vec1.addElement(rs.getString(5));
			vec1.addElement(rs.getString(6));
			vec1.addElement(rs.getString(7));
			vec1.addElement(rs.getString(8));
			vec1.addElement(rs.getString(9));
			vec1.addElement(rs.getString(10));
			
			
			Hashtable hash	= new Hashtable();
			///Registration Details
			pt = con.prepareStatement("select sum(total),sum(disc),sum(paid),sum(balance) from rec_bills where is_cancelled=0 and balance!=0 and year(date)=? and month(date)=? and debit_id=? and pat_id=?");
			pt.setString(1,year);
			pt.setInt(2,month);
			pt.setInt(3,comp_id);
			pt.setInt(4,pat_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				{
				if(rs1.getString(1)!= null)
					{
					Vector sub1	= new Vector();
					sub1.addElement(rs1.getString(1));
					sub1.addElement(rs1.getString(2));
					sub1.addElement(rs1.getString(3));
					sub1.addElement(rs1.getString(4));
					hash.put("CN",sub1);
					
					if(!sub.contains("CN"))
						sub.addElement("CN");
					}
				}
			
//System.out.println("AA");
			///Pharmacy Details
			pt = con.prepareStatement("select sum(total),sum(disc),sum(paid),sum(balance) from ph_bills where is_cancelled=0 and balance!=0 and year(date)=? and month(date)=? and debit_id=? and pat_id=?");
			pt.setString(1,year);
			pt.setInt(2,month);
			pt.setInt(3,comp_id);
			pt.setInt(4,pat_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				{
				if(rs1.getString(1)!= null)
					{
					Vector sub1	= new Vector();
					sub1.addElement(rs1.getString(1));
					sub1.addElement(rs1.getString(2));
					sub1.addElement(rs1.getString(3));
					sub1.addElement(rs1.getString(4));
					hash.put("DRUG",sub1);	

					if(!sub.contains("DRUG"))
						sub.addElement("DRUG");
					}
				}
				
			///Laboratory Details
			pt = con.prepareStatement("select sum(total),sum(disc),sum(paid),sum(balance) from lab_bills where is_cancelled=0 and balance!=0 and year(date)=? and month(date)=? and debit_id=? and pat_id=?");
			pt.setString(1,year);
			pt.setInt(2,month);
			pt.setInt(3,comp_id);
			pt.setInt(4,pat_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				{
				if(rs1.getString(1)!= null)
					{
					Vector sub1	= new Vector();
					sub1.addElement(rs1.getString(1));
					sub1.addElement(rs1.getString(2));
					sub1.addElement(rs1.getString(3));
					sub1.addElement(rs1.getString(4));
					hash.put("LAB",sub1);
					
					if(!sub.contains("LAB"))
						sub.addElement("LAB");
					}
				}
				
			///General OP Bill Details
			pt = con.prepareStatement("select sum(total),sum(disc),sum(paid),sum(balance) from cash_bills where is_cancelled=0 and balance!=0 and year(date)=? and month(date)=? and debit_id=? and pat_id=?");
			pt.setString(1,year);
			pt.setInt(2,month);
			pt.setInt(3,comp_id);
			pt.setInt(4,pat_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				{
				if(rs1.getString(1)!= null)
					{
					double total	= rs1.getDouble(1);
					double disc		= rs1.getDouble(2);
					double paid		= rs1.getDouble(3);
					double balance	= rs1.getDouble(4);
					
					pt = con.prepareStatement("select c.name,sum(b.rate) from cash_bills a,cash_bill_particular_details b,cash_config_head c where a.id=b.bill_id and b.group_id=c.id and a.is_cancelled=0 and a.balance!=0 and year(a.date)=? and month(a.date)=? and debit_id=? and pat_id=? group by c.id");
					pt.setString(1,year);
					pt.setInt(2,month);
					pt.setInt(3,comp_id);
					pt.setInt(4,pat_id);
					rs2 = pt.executeQuery();
					while(rs2.next())
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						
						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;
							
						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;
						
						if(paid < temp_paid)
							temp_paid	= paid;
							
						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;
						
						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);
						
						if(!sub.contains(name))
							sub.addElement(name);
						}
					}
				}
				
			///IP Bill Details
			pt = con.prepareStatement("select sum(total),sum(disc),sum(paid),sum(balance) from ip_bills where is_cancelled=0 and balance!=0 and year(date)=? and month(date)=? and debit_id=? and pat_id=?");
			pt.setString(1,year);
			pt.setInt(2,month);
			pt.setInt(3,comp_id);
			pt.setInt(4,pat_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				{
				if(rs1.getString(1)!= null)
					{
					double total	= rs1.getDouble(1);
					double disc		= rs1.getDouble(2);
					double paid		= rs1.getDouble(3);
					double balance	= rs1.getDouble(4);
					
					pt = con.prepareStatement("select c.name,sum(b.head_amt) from ip_bills a,ser_ip_pat_bill_contents b,acc_config_head c where a.bill_id=b.bill_id and b.acc_head_id=c.id and a.is_cancelled=0 and a.balance!=0 and year(a.date)=? and month(a.date)=? and debit_id=? and pat_id=? group by c.id");
					pt.setString(1,year);
					pt.setInt(2,month);
					pt.setInt(3,comp_id);
					pt.setInt(4,pat_id);
					rs2 = pt.executeQuery();
					while(rs2.next())
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						
						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;
							
						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;
						
						if(paid < temp_paid)
							temp_paid	= paid;
							
						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;
						
						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);
						
						if(!sub.contains(name))
							sub.addElement(name);
						}
					}
				}
			
			vec1.addElement(hash);
			vec.addElement(vec1);
			}
			
		vec.addElement(sub);
		return vec;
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
			
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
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
///////////..........
public boolean getCompBillStatus(int rec_det_id,String date)throws Exception
	{
	Connection con			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		boolean canContinue	= true;
		StringTokenizer stk	= new StringTokenizer(date,"-");
		String year			= stk.nextToken();
		String month		= stk.nextToken();
		String day			= stk.nextToken();

		pt = con.prepareStatement("select * from acc_comp_account_not_included where recpt_det_id=? and month(date)=? and year(date)=?");
		pt.setInt(1,rec_det_id);
		pt.setString(2,month);
		pt.setString(3,year);
		rs = pt.executeQuery();
		if(rs.next())
			canContinue	= false;

		return canContinue;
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
public double getOpeningBalance1(int head_id,String date) throws Exception
    {
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try
	   {

	   con						= util.DBConnectionManager.getConnectionFromPool();
	   double amt = 0;

	   int period_id  	= -1;
	   int org_id     	= -1;
	   double opn_bal	= 0;

	   pt = con.prepareStatement("select period_id,org_id,opn_Dr-opn_Cr from acc_config_head  where  id = ?");
	   pt.setInt(1,head_id);
	   rs = pt.executeQuery();
	   if(rs.next())
	       {
		   period_id 	= rs.getInt(1);
		   org_id 		= rs.getInt(2);
		   opn_bal		= rs.getDouble(3);
	       }

		int date_period = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
		date_period 	= rs.getInt(1);

		if(date_period >= period_id)
		amt = opn_bal;

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.period_id = ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setInt(2,date_period-1);
		rs = pt.executeQuery();
		if(rs.next())
		amt += rs.getDouble(1);

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.period_id = ? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setInt(2,date_period-1);
		rs = pt.executeQuery();
		if(rs.next())
		amt = amt- rs.getDouble(1);

		return amt;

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

///////////////////////////////////////////////

public boolean checkIPPeriod(int pat_id,String date)throws Exception
	{
	Connection con			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		boolean isIPPeriod	= false;
		pt = con.prepareStatement("select * from ip_visit a,rec_patient_opvisits b where a.opvisit_id=b.id and a.is_dis=1 and ? between a.date and a.discharged_date and b.pat_id=?");
		pt.setString(1,date);
		pt.setInt(2,pat_id);
		rs = pt.executeQuery();
		if(rs.next())
			isIPPeriod	= true;
	else
			{
			pt = con.prepareStatement("select * from ip_visit a,rec_patient_opvisits b where a.opvisit_id=b.id and a.is_dis=0 and a.date<=? and b.pat_id=?");
			pt.setString(1,date);
			pt.setInt(2,pat_id);
			rs = pt.executeQuery();
			if(rs.next())
				isIPPeriod	= true;
			}

		return isIPPeriod;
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
public Vector getPeriodBalanceSheet(int org_id,int period_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		Vector lia_vec		= new Vector();
		Vector ass_vec		= new Vector();
		
		//pt = con.prepareStatement("select a.id,a.name,b.name,c.name,b.class,d.id from acc_config_head a,acc_config_maj_types b left outer join acc_config_head c on a.grp=c.id left outer join acc_config_discounts d on a.id=d.head_id where a.type_id=b.id and a.is_group=0 and(b.class='L' or class='A') and a.org_id=? order by b.id,c.name,a.name");
		pt = con.prepareStatement("select a.id,a.name,b.name,c.name,b.class,d.id,b.id from acc_config_maj_types b,(acc_config_head a LEFT JOIN acc_config_head c ON a.grp=c.id LEFT JOIN acc_config_discounts d ON a.id=d.head_id) where a.type_id=b.id and a.is_group=0 and(b.class='L' or class='A') and a.org_id=? order by b.id,c.name,a.name");
		pt.setInt(1,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int head_id		= rs.getInt(1);
			String head_name= rs.getString(2);
			String grp_name	= rs.getString(3);
			
			if(rs.getString(4) != null)
				grp_name	= rs.getString(4);
			
			String class_name	= rs.getString(5);
			int acc_type		= rs.getInt(7);

			if(rs.getString(6) != null)
				continue;
				
			double cr_tot	= 0;
			double db_tot	= 0;
			double open_bal	= 0;
			
			Connection con1		= null;
			ResultSet rs1		= null;
			try
				{
				con1			= util.DBConnectionManager.getConnectionFromPool();
			
				pt = con1.prepareStatement("select open_bal from acc_trans_period_totals where head_id=? and period_id=?");
				pt.setInt(1,head_id);
				pt.setInt(2,period_id);
				rs1 = pt.executeQuery();
				if(rs1.next())
					open_bal	= rs1.getDouble(1);
					
				pt = con1.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_db b where a.id=b.tid and b.headid=? and a.period_id=? AND a.bounced_cheque=0");
				pt.setInt(1,head_id);
				pt.setInt(2,period_id);
				rs1 = pt.executeQuery();
				if(rs1.next())
					db_tot		= rs1.getDouble(1);
					
				pt = con1.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_cr b where a.id=b.tid and b.headid=? and a.period_id=? AND a.bounced_cheque=0");
				pt.setInt(1,head_id);
				pt.setInt(2,period_id);
				rs1 = pt.executeQuery();
				if(rs1.next())
					cr_tot		= rs1.getDouble(1);

				double fin_tot	= open_bal + db_tot - cr_tot;
				
				if(fin_tot != 0)
					{
					Vector vec1	= new Vector();
					vec1.addElement(head_id+"");
					vec1.addElement(head_name);
					vec1.addElement(fin_tot+"");
					vec1.addElement(grp_name);
					vec1.addElement(acc_type+"");
					
					if(class_name.equals("L"))
						lia_vec.addElement(vec1);
					else
						ass_vec.addElement(vec1);						
					}
				}
			finally
				{
				if (rs1 != null)
					{
		      		try	 { rs1.close(); } catch (SQLException e) { ; }
		      		rs1 = null;
					}
					
				if(con1!= null)			
					{
					try{con1.close();}catch(Exception e){}
					con1 = null;	
					}
				}
			}
			
		vec.addElement(lia_vec);
		vec.addElement(ass_vec);
		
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
//////////////...............
public HashMap BankReconcillation1(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;
	
		//pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? and a.col_id=0 and f.type_id = 3 and a.vrtype = 1 and a.vrtype = 4 and a.trans_cheque = 0 order by a.user_date");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id AND b.tid LEFT JOIN acc_trans_cr c ON  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND f.type_id = 3 AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,g.number  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f,acc_trans_bank_detail g WHERE a.id=g.trans_id AND  a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype=11) AND (b.headid = ? OR c.headid = ?) AND a.transfer_cheque = 0 AND a.bounced_cheque = 0 AND a.vrtype!=5 ORDER BY a.user_date,a.vrtype");
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(g.valid_date,'%d/%m/%Y'),a.vrtype,g.number  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f,acc_trans_bank_detail g WHERE a.id=g.trans_id AND  a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype=11) AND (b.headid = ? OR c.headid = ?) AND a.transfer_cheque = 0 AND a.bounced_cheque = 0 AND a.vrtype!=5 ORDER BY a.user_date,a.vrtype");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
				trans_detail.addElement(rs.getString(13));
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////////..........		
public Vector getAllMonths() throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt	= null;
	ResultSet rs		= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
	
		pt = con.prepareStatement("select id,name from admin_months ");
		rs = pt.executeQuery();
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
/////////////////........
public Vector getCompReceiptDetailsToday(int comp_id,boolean is_ip)throws Exception
	{
	Connection con1			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	try
		{
		con1				= util.DBConnectionManager.getConnectionFromPool();

		Vector vec	= new Vector();
		Vector sub	= new Vector();
		String date	= new SimpleDateFormat("yyyy-MM-dd").format(new java.sql.Date(System.currentTimeMillis()));

		pt = con1.prepareStatement("SELECT a.pat_id,b.display_number,b.name,c.desig,c.staff_no,c.relation,c.ref_no,c.station,DATE_FORMAT(c.from_date,'%d/%m/%Y'),DATE_FORMAT(c.to_date,'%d/%m/%Y'),d.gname1,d.gtype,d.sex FROM rec_patient b,rec_patient_details d,acc_company_account_receivables a LEFT OUTER JOIN acc_company_pat_details c ON a.pat_id=c.pat_id AND a.head_id=c.comp_acc_id AND a.date BETWEEN c.from_date AND c.to_date WHERE a.pat_id=b.id AND b.id=d.pat_id AND a.pending_amt>0 AND a.date=CURRENT_DATE AND head_id=? GROUP BY a.pat_id ORDER BY b.name");
		pt.setInt(1,comp_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int pat_id	= rs.getInt(1);

			Hashtable hash	= new Hashtable();
			String bills	= "";

			Connection con			= null;
		try
			{
			con					= util.DBConnectionManager.getConnectionFromPool();
			///Registration Details  Mod Id = 6
			if(!is_ip)
				{
				double reg_total= 0;
				double reg_disc	= 0;
				double reg_paid	= 0;
				double reg_bal	= 0;
				pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from rec_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date=current_date and b.mod_id=6 and a.debit_id=? and a.pat_id=?");
				pt.setInt(1,comp_id);
				pt.setInt(2,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(6);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					reg_total	+= rs1.getDouble(2);
					reg_disc	+= rs1.getDouble(3);
					reg_paid	+= rs1.getDouble(4);
					reg_bal		+= rs1.getDouble(5);

					bills		+= rec_det_id+":";
					}

				if(reg_total != 0)
					{
					Vector sub1	= new Vector();
					sub1.addElement(reg_total+"");
					sub1.addElement(reg_disc+"");
					sub1.addElement(reg_paid+"");
					sub1.addElement(reg_bal+"");
					hash.put("CN",sub1);

					if(!sub.contains("CN"))
						sub.addElement("CN");
					}
				}


			///Pharmacy Details  Mod Id = 4
			double pharma_total	= 0;
			double pharma_disc	= 0;
			double pharma_paid	= 0;
			double pharma_bal	= 0;
			pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from ph_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date=current_date and b.mod_id=4 and a.debit_id=? and a.pat_id=?");
			pt.setInt(1,comp_id);
			pt.setInt(2,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(6);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(1));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				pharma_total+= rs1.getDouble(2);
				pharma_disc	+= rs1.getDouble(3);
				pharma_paid	+= rs1.getDouble(4);
				pharma_bal	+= rs1.getDouble(5);

				bills		+= rec_det_id+":";
				}

			if(pharma_total != 0)
				{
				Vector sub1	= new Vector();
				sub1.addElement(pharma_total+"");
				sub1.addElement(pharma_disc+"");
				sub1.addElement(pharma_paid+"");
				sub1.addElement(pharma_bal+"");
				hash.put("DRUG",sub1);

				if(!sub.contains("DRUG"))
					sub.addElement("DRUG");
				}

			///Laboratory Details  Mod Id = 5
			double lab_total= 0;
			double lab_disc	= 0;
			double lab_paid	= 0;
			double lab_bal	= 0;
			pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from lab_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date=current_date and b.mod_id=5 and a.debit_id=? and a.pat_id=?");
			pt.setInt(1,comp_id);
			pt.setInt(2,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(6);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(1));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				lab_total	+= rs1.getDouble(2);
				lab_disc	+= rs1.getDouble(3);
				lab_paid	+= rs1.getDouble(4);
				lab_bal		+= rs1.getDouble(5);

				bills		+= rec_det_id+":";
				}

			if(lab_total != 0)
				{
				Vector sub1	= new Vector();
				sub1.addElement(lab_total+"");
				sub1.addElement(lab_disc+"");
				sub1.addElement(lab_paid+"");
				sub1.addElement(lab_bal+"");
				hash.put("LAB",sub1);

				if(!sub.contains("LAB"))
					sub.addElement("LAB");
				}

			///General OP Bill Details  Mod Id = 3
			pt = con.prepareStatement("select a.total,a.disc,a.paid,a.balance,a.id,a.date,b.id from cash_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date=current_date and b.mod_id=3 and a.debit_id=? and a.pat_id=?");
			pt.setInt(1,comp_id);
			pt.setInt(2,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(7);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(6));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				double total	= rs1.getDouble(1);
				double disc		= rs1.getDouble(2);
				double paid		= rs1.getDouble(3);
				double balance	= rs1.getDouble(4);
				int bill_id		= rs1.getInt(5);
				double org_bal	= balance;

				bills		+= rec_det_id+":";

				pt = con.prepareStatement("select e.name,sum(b.rate),e.head_desc from cash_bills a,cash_bill_particular_details b,cash_config_head c,acc_company_account_receivables d,acc_config_head e where a.id=b.bill_id and b.group_id=c.id and a.pat_id=d.pat_id and a.debit_id=d.head_id and a.id=d.bill_id and c.income_head=e.id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=3 and a.id=? group by e.id");
				pt.setInt(1,bill_id);
				rs2 = pt.executeQuery();
				while(rs2.next() && org_bal >0)
					{
					String name	= rs2.getString(1);
					double amt	= rs2.getDouble(2);
					String code	= rs2.getString(3);

					if(!code.equals(""))
						name	= code;

					if(amt > org_bal)
						amt		= org_bal;

					double temp_total	= amt;
					double temp_disc	= amt;
					double temp_paid	= 0;
					double temp_bal		= 0;
					if(disc < amt)
						temp_disc	= disc;

					disc		-= temp_disc;
					temp_paid	= temp_total - temp_disc;

					if(paid < temp_paid)
						temp_paid	= paid;

					paid		-= temp_paid;
					temp_bal	= (temp_total - temp_disc) - temp_paid;

					if(hash.get(name) != null)
						{
						Vector temp	= (Vector)hash.get(name);
						temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
						temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
						temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
						temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
						}

					Vector sub1	= new Vector();
					sub1.addElement(temp_total+"");
					sub1.addElement(temp_disc+"");
					sub1.addElement(temp_paid+"");
					sub1.addElement(temp_bal+"");
					hash.put(name,sub1);

					if(!sub.contains(name))
						sub.addElement(name);

					org_bal	-= amt;
					}
				}

			///IP Bill Details  Mod Id = 2
			if(is_ip)
				{
				///Single Debit Head Details
				pt = con.prepareStatement("select a.total,a.disc,a.paid,a.balance,a.id,b.id from ip_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date=current_date and b.mod_id=2 and a.debit_id=? and a.pat_id=?");
				pt.setInt(1,comp_id);
				pt.setInt(2,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(6);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					double total	= rs1.getDouble(1);
					double disc		= rs1.getDouble(2);
					double paid		= rs1.getDouble(3);
					double balance	= rs1.getDouble(4);
					int bill_id		= rs1.getInt(5);
					double org_bal	= balance;

					bills		+= rec_det_id+":";

					pt = con.prepareStatement("select c.name,sum(b.amt),c.head_desc from ip_bills a,ser_ip_pat_bill_contents b,acc_config_head c,acc_company_account_receivables d where a.bill_id=b.bill_id and b.acc_head_id=c.id and a.pat_id=d.pat_id and a.id=d.bill_id and a.debit_id=d.head_id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=2 and a.id=? group by c.id");
					pt.setInt(1,bill_id);
					rs2 = pt.executeQuery();
					while(rs2.next() && org_bal > 0)
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						String code	= rs2.getString(3);

						if(!code.equals(""))
							name	= code;

						if(amt > org_bal)
							amt		= org_bal;

						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;

						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;

						if(paid < temp_paid)
							temp_paid	= paid;

						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;

						if(hash.get(name) != null)
							{
							Vector temp	= (Vector)hash.get(name);
							temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
							temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
							temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
							temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
							}

						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);

						if(!sub.contains(name))
							sub.addElement(name);

						org_bal	-= amt;
						}
					}

				/// Multiple Debit Head Details
				pt = con.prepareStatement("select a.amount,a.bill_id,b.id from ip_bill_debit_details a,acc_company_account_receivables b where b.head_id=a.head_id and a.pat_id=b.pat_id and a.bill_id=b.bill_id and a.is_valid=1 and b.pending_amt>0 and b.date=current_date and b.mod_id=2 and a.head_id=? and a.pat_id=?");
				pt.setInt(1,comp_id);
				pt.setInt(2,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(3);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					double balance	= rs1.getDouble(1);
					double paid		= 0;
					double disc		= 0;
					int bill_id		= rs1.getInt(2);
					double org_bal	= balance;

					bills		+= rec_det_id+":";

					pt = con.prepareStatement("select c.name,sum(b.amt),c.head_desc from ip_bills a,ser_ip_pat_bill_contents b,acc_config_head c,acc_company_account_receivables d,ip_bill_debit_details e where a.bill_id=b.bill_id and b.acc_head_id=c.id and a.pat_id=d.pat_id and a.id=d.bill_id and e.pat_id=d.pat_id and a.id=e.bill_id and e.head_id=d.head_id and e.bill_id=d.bill_id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=2 and e.bill_id=? and e.head_id=? group by c.id");
					pt.setInt(1,bill_id);
					pt.setInt(2,comp_id);
					rs2 = pt.executeQuery();
					while(rs2.next() && org_bal > 0)
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						String code	= rs2.getString(3);

						if(!code.equals(""))
							name	= code;

						if(amt > org_bal)
							amt		= org_bal;

						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;

						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;

						if(paid < temp_paid)
							temp_paid	= paid;

						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;

						if(hash.get(name) != null)
							{
							Vector temp	= (Vector)hash.get(name);
							temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
							temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
							temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
							temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
							}

						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);

						if(!sub.contains(name))
							sub.addElement(name);

						org_bal	-= amt;
						}
					}	/// End of inner While loop
				}	/// End of If IP Breakup

			}	/// End of Inner Try
		finally
				{
				if(con!= null)
					{
					try{con.close();}catch(Exception e){}
					con = null;
					}
				}

			if(hash.isEmpty())	/// If Bills not Available
				continue;

			hash.put("BILLS",bills);
			Vector vec1	= new Vector();
			vec1.addElement(pat_id+"");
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
			vec1.addElement(hash);
//System.out.println("JJJJ");			
			vec.addElement(vec1);
			}

		vec.addElement(sub);

		return vec;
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

		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
			}

		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}

		if(con1!= null)
			{
			try{con1.close();}catch(Exception e){}
			con1 = null;
			}
		}
	}

///////////////////////////////////////////////////////END OF FUNCTION////////////////////////////////////////////////////////////////////////////
public Vector getCompReceiptDetailsOlder(int comp_id,String date,boolean is_ip)throws Exception
	{
	Connection con1			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	try
		{
		con1				= util.DBConnectionManager.getConnectionFromPool();

		Vector vec	= new Vector();
		Vector sub	= new Vector();

		pt = con1.prepareStatement("select a.pat_id,b.display_number,b.name,c.desig,c.staff_no,c.relation,c.ref_no,c.station,date_format(c.from_date,'%d/%m/%Y'),date_format(c.to_date,'%d/%m/%Y'),d.gname1,d.gtype,d.sex from rec_patient b,rec_patient_details d,acc_company_account_receivables a left outer join acc_company_pat_details c on a.pat_id=c.pat_id and a.head_id=c.comp_acc_id and a.date between c.from_date and c.to_date where a.pat_id=b.id and b.id=d.pat_id and a.pending_amt>0 and a.date<=? and head_id=? group by a.pat_id order by b.name");
		pt.setString(1,date);
		pt.setInt(2,comp_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int pat_id	= rs.getInt(1);

			Hashtable hash	= new Hashtable();
			String bills	= "";

			Connection con			= null;
		try
			{
			con					= util.DBConnectionManager.getConnectionFromPool();
			///Registration Details  Mod Id = 6
			if(!is_ip)
				{
				double reg_total= 0;
				double reg_disc	= 0;
				double reg_paid	= 0;
				double reg_bal	= 0;
				pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from rec_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date<=? and b.mod_id=6 and a.debit_id=? and a.pat_id=?");
				pt.setString(1,date);
				pt.setInt(2,comp_id);
				pt.setInt(3,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(6);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					reg_total	+= rs1.getDouble(2);
					reg_disc	+= rs1.getDouble(3);
					reg_paid	+= rs1.getDouble(4);
					reg_bal		+= rs1.getDouble(5);

					bills		+= rec_det_id+":";
					}

				if(reg_total != 0)
					{
					Vector sub1	= new Vector();
					sub1.addElement(reg_total+"");
					sub1.addElement(reg_disc+"");
					sub1.addElement(reg_paid+"");
					sub1.addElement(reg_bal+"");
					hash.put("CN",sub1);

					if(!sub.contains("CN"))
						sub.addElement("CN");
					}
				}


			///Pharmacy Details  Mod Id = 4
			double pharma_total	= 0;
			double pharma_disc	= 0;
			double pharma_paid	= 0;
			double pharma_bal	= 0;
			pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from ph_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date<=? and b.mod_id=4 and a.debit_id=? and a.pat_id=?");
			pt.setString(1,date);
			pt.setInt(2,comp_id);
			pt.setInt(3,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(6);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(1));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				pharma_total+= rs1.getDouble(2);
				pharma_disc	+= rs1.getDouble(3);
				pharma_paid	+= rs1.getDouble(4);
				pharma_bal	+= rs1.getDouble(5);

				bills		+= rec_det_id+":";
				}

			if(pharma_total != 0)
				{
				Vector sub1	= new Vector();
				sub1.addElement(pharma_total+"");
				sub1.addElement(pharma_disc+"");
				sub1.addElement(pharma_paid+"");
				sub1.addElement(pharma_bal+"");
				hash.put("DRUG",sub1);

				if(!sub.contains("DRUG"))
					sub.addElement("DRUG");
				}

			///Laboratory Details  Mod Id = 5
			double lab_total= 0;
			double lab_disc	= 0;
			double lab_paid	= 0;
			double lab_bal	= 0;
			pt = con.prepareStatement("select a.date,a.total,a.disc,a.paid,a.balance,b.id from lab_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date<=? and b.mod_id=5 and a.debit_id=? and a.pat_id=?");
			pt.setString(1,date);
			pt.setInt(2,comp_id);
			pt.setInt(3,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(6);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(1));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				lab_total	+= rs1.getDouble(2);
				lab_disc	+= rs1.getDouble(3);
				lab_paid	+= rs1.getDouble(4);
				lab_bal		+= rs1.getDouble(5);

				bills		+= rec_det_id+":";
				}

			if(lab_total != 0)
				{
				Vector sub1	= new Vector();
				sub1.addElement(lab_total+"");
				sub1.addElement(lab_disc+"");
				sub1.addElement(lab_paid+"");
				sub1.addElement(lab_bal+"");
				hash.put("LAB",sub1);

				if(!sub.contains("LAB"))
					sub.addElement("LAB");
				}

			///General OP Bill Details  Mod Id = 3
			pt = con.prepareStatement("select a.total,a.disc,a.paid,a.balance,a.id,a.date,b.id from cash_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date<=? and b.mod_id=3 and a.debit_id=? and a.pat_id=?");
			pt.setString(1,date);
			pt.setInt(2,comp_id);
			pt.setInt(3,pat_id);
			rs1 = pt.executeQuery();
			while(rs1.next())
				{
				int rec_det_id	= rs1.getInt(7);

				boolean canContinue	= getCompBillStatus(rec_det_id,date);
				if(!canContinue)
					continue;

				boolean isIPPeriod	= checkIPPeriod(pat_id,rs1.getString(6));
				if((!isIPPeriod && is_ip) || (isIPPeriod && !is_ip))
					continue;

				double total	= rs1.getDouble(1);
				double disc		= rs1.getDouble(2);
				double paid		= rs1.getDouble(3);
				double balance	= rs1.getDouble(4);
				int bill_id		= rs1.getInt(5);
				double org_bal	= balance;

				bills		+= rec_det_id+":";

				pt = con.prepareStatement("select e.name,sum(b.rate),e.head_desc from cash_bills a,cash_bill_particular_details b,cash_config_head c,acc_company_account_receivables d,acc_config_head e where a.id=b.bill_id and b.group_id=c.id and a.pat_id=d.pat_id and a.debit_id=d.head_id and a.id=d.bill_id and c.income_head=e.id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=3 and a.id=? group by e.id");
				pt.setInt(1,bill_id);
				rs2 = pt.executeQuery();
				while(rs2.next() && org_bal >0)
					{
					String name	= rs2.getString(1);
					double amt	= rs2.getDouble(2);
					String code	= rs2.getString(3);

					if(!code.equals(""))
						name	= code;

					if(amt > org_bal)
						amt		= org_bal;

					double temp_total	= amt;
					double temp_disc	= amt;
					double temp_paid	= 0;
					double temp_bal		= 0;
					if(disc < amt)
						temp_disc	= disc;

					disc		-= temp_disc;
					temp_paid	= temp_total - temp_disc;

					if(paid < temp_paid)
						temp_paid	= paid;

					paid		-= temp_paid;
					temp_bal	= (temp_total - temp_disc) - temp_paid;

					if(hash.get(name) != null)
						{
						Vector temp	= (Vector)hash.get(name);
						temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
						temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
						temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
						temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
						}

					Vector sub1	= new Vector();
					sub1.addElement(temp_total+"");
					sub1.addElement(temp_disc+"");
					sub1.addElement(temp_paid+"");
					sub1.addElement(temp_bal+"");
					hash.put(name,sub1);

					if(!sub.contains(name))
						sub.addElement(name);

					org_bal	-= amt;
					}
				}

			///IP Bill Details  Mod Id = 2
			if(is_ip)
				{
				///Single Debit Head Details
				pt = con.prepareStatement("select a.total,a.disc,a.paid,a.balance,a.id,b.id from ip_bills a,acc_company_account_receivables b where b.head_id=a.debit_id and a.pat_id=b.pat_id and a.id=b.bill_id and a.is_cancelled=0 and a.balance!=0 and b.pending_amt>0 and b.date<=? and b.mod_id=2 and a.debit_id=? and a.pat_id=?");
				pt.setString(1,date);
				pt.setInt(2,comp_id);
				pt.setInt(3,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(6);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					double total	= rs1.getDouble(1);
					double disc		= rs1.getDouble(2);
					double paid		= rs1.getDouble(3);
					double balance	= rs1.getDouble(4);
					int bill_id		= rs1.getInt(5);
					double org_bal	= balance;

					bills		+= rec_det_id+":";

					pt = con.prepareStatement("select c.name,sum(b.amt),c.head_desc from ip_bills a,ser_ip_pat_bill_contents b,acc_config_head c,acc_company_account_receivables d where a.bill_id=b.bill_id and b.acc_head_id=c.id and a.pat_id=d.pat_id and a.id=d.bill_id and a.debit_id=d.head_id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=2 and a.id=? group by c.id");
					pt.setInt(1,bill_id);
					rs2 = pt.executeQuery();
					while(rs2.next() && org_bal > 0)
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						String code	= rs2.getString(3);

						if(!code.equals(""))
							name	= code;

						if(amt > org_bal)
							amt		= org_bal;

						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;

						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;

						if(paid < temp_paid)
							temp_paid	= paid;

						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;

						if(hash.get(name) != null)
							{
							Vector temp	= (Vector)hash.get(name);
							temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
							temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
							temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
							temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
							}

						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);

						if(!sub.contains(name))
							sub.addElement(name);

						org_bal	-= amt;
						}
					}

				/// Multiple Debit Head Details
				pt = con.prepareStatement("select a.amount,a.bill_id,b.id from ip_bill_debit_details a,acc_company_account_receivables b where b.head_id=a.head_id and a.pat_id=b.pat_id and a.bill_id=b.bill_id and a.is_valid=1 and b.pending_amt>0 and b.date<=? and b.mod_id=2 and a.head_id=? and a.pat_id=?");
				pt.setString(1,date);
				pt.setInt(2,comp_id);
				pt.setInt(3,pat_id);
				rs1 = pt.executeQuery();
				while(rs1.next())
					{
					int rec_det_id	= rs1.getInt(3);

					boolean canContinue	= getCompBillStatus(rec_det_id,date);
					if(!canContinue)
						continue;

					double balance	= rs1.getDouble(1);
					double paid		= 0;
					double disc		= 0;
					int bill_id		= rs1.getInt(2);
					double org_bal	= balance;

					bills		+= rec_det_id+":";

					pt = con.prepareStatement("select c.name,sum(b.amt),c.head_desc from ip_bills a,ser_ip_pat_bill_contents b,acc_config_head c,acc_company_account_receivables d,ip_bill_debit_details e where a.bill_id=b.bill_id and b.acc_head_id=c.id and a.pat_id=d.pat_id and a.id=d.bill_id and e.pat_id=d.pat_id and a.id=e.bill_id and e.head_id=d.head_id and e.bill_id=d.bill_id and d.pending_amt>0 and a.is_cancelled=0 and a.balance!=0 and d.mod_id=2 and e.bill_id=? and e.head_id=? group by c.id");
					pt.setInt(1,bill_id);
					pt.setInt(2,comp_id);
					rs2 = pt.executeQuery();
					while(rs2.next() && org_bal > 0)
						{
						String name	= rs2.getString(1);
						double amt	= rs2.getDouble(2);
						String code	= rs2.getString(3);

						if(!code.equals(""))
							name	= code;

						if(amt > org_bal)
							amt		= org_bal;

						double temp_total	= amt;
						double temp_disc	= amt;
						double temp_paid	= 0;
						double temp_bal		= 0;
						if(disc < amt)
							temp_disc	= disc;

						disc		-= temp_disc;
						temp_paid	= temp_total - temp_disc;

						if(paid < temp_paid)
							temp_paid	= paid;

						paid		-= temp_paid;
						temp_bal	= (temp_total - temp_disc) - temp_paid;

						if(hash.get(name) != null)
							{
							Vector temp	= (Vector)hash.get(name);
							temp_total	+= Double.parseDouble(temp.elementAt(0).toString());
							temp_disc	+= Double.parseDouble(temp.elementAt(1).toString());
							temp_paid	+= Double.parseDouble(temp.elementAt(2).toString());
							temp_bal	+= Double.parseDouble(temp.elementAt(3).toString());
							}

						Vector sub1	= new Vector();
						sub1.addElement(temp_total+"");
						sub1.addElement(temp_disc+"");
						sub1.addElement(temp_paid+"");
						sub1.addElement(temp_bal+"");
						hash.put(name,sub1);

						if(!sub.contains(name))
							sub.addElement(name);

						org_bal	-= amt;
						}
					}	/// End of inner While loop
				}	/// End of If IP Breakup

			}	/// End of Inner Try
		finally
			{
			if(con!= null)
				{
				try{con.close();}catch(Exception e){}
				con = null;
				}
			}

		if(hash.isEmpty())	/// If Bills not Available
			continue;

		hash.put("BILLS",bills);
		Vector vec1	= new Vector();
		vec1.addElement(pat_id+"");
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
		vec1.addElement(hash);
		vec.addElement(vec1);
		}

	vec.addElement(sub);

	return vec;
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

		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
			}

		if (pt != null)
			{
      		try	 { pt.close(); } catch (SQLException e) { ; }
      		pt = null;
			}

		if(con1!= null)
			{
			try{con1.close();}catch(Exception e){}
			con1 = null;
			}
		}
	}

///////////////////////////////////////////////////////END OF FUNCTION////////////////////////////////////////////////////////////////////////////
public Vector getDayBookBetweenDate_new1(int org_id,int period_id,String date1,String date2)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	ResultSet rs3			= null;
	ResultSet rs4			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec		= new Vector();
		Vector db_vec 	= new Vector();
		Vector cr_vec 	= new Vector();
		Vector heads	= new Vector();

		String user_date	= "";
		
		pt = con.prepareStatement("SELECT id,type_id FROM acc_config_head WHERE (type_id = 2  OR grp = 2) ");
		rs4 = pt.executeQuery();
		while(rs4.next())
			{
			Vector heads1	= new Vector();
			heads1.addElement(rs4.getString(1));	
			heads1.addElement(rs4.getString(2));
			heads.addElement(heads1);				
			}
		
		int db_trans_id	= 0;
		int cr_trans_id	= 0;
		double db_tot	= 0;
		double cr_tot	= 0;
		int db_ent_id	= 0;
		int cr_ent_id	= 0;
		double dbled_tot= 0;
		double crled_tot= 0;
		
		pt = con.prepareStatement("SELECT user_date,DATE_FORMAT(user_date,'%d-%m-%Y') FROM acc_trans WHERE user_date BETWEEN ? AND ? GROUP BY user_date");
		pt.setString(1,date1);
		pt.setString(2,date2);
		rs3 = pt.executeQuery();
		while(rs3.next())
			{
			Vector sub		= new Vector();				
			user_date		= rs3.getString(1);
			
			double open_bal_bank	= getOpeningBalance_new(3,user_date);
			double open_bal_cash	= getOpeningBalance_new(2,user_date);
			double close_bal_bank	= getClosingBalance_new(3,user_date);
			double close_bal_cash	= getClosingBalance_new(2,user_date);
			
			for(int i=0;i<heads.size();i++)
				{
				Vector head		= (Vector)heads.elementAt(i);
				
				int grp			= Integer.parseInt(head.elementAt(1).toString());
				
				pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,b.amt,c.amt,a.id,c.id,c.headid,d.code,a.vrno,a.vpat,a.Voucher_NO,a.ph_bill_id,a.gn_bill_id,a.lab_bill_id,a.voucher_id,a.vrtype,a.col_id,a.is_prg FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND b.headid = e.id AND a.orgid = ? AND a.period_id = ? AND c.headid = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6 OR a.vrtype=7 OR  a.vrtype=11) AND a.bounced_cheque=0");
				pt.setInt(1,org_id);
				pt.setInt(2,period_id);
				pt.setInt(3,Integer.parseInt(head.elementAt(0).toString()));
				pt.setString(4,user_date);				
				rs = pt.executeQuery();
				while(rs.next())
					{
					boolean is_add	= false;
					int trans_id	= rs.getInt(7);
					int entry_id	= rs.getInt(8);
					double head_tot	= rs.getDouble(6);
					double led_tot	= rs.getDouble(5);
					double led_amt	= 0;
		
					if(trans_id != db_trans_id)
						{
						db_trans_id	= trans_id;
						db_ent_id	= entry_id;
						db_tot		= head_tot;
						dbled_tot	= 0;
						is_add		= true;
						
						if(head_tot > led_tot)
							led_amt	= led_tot; 
						else
							led_amt	= head_tot;
						}
					else if(db_ent_id != entry_id)
						{
						db_ent_id	= entry_id;
						is_add		= true;
						db_tot		+= head_tot;
						}
					if(db_tot > dbled_tot)
						{
						is_add		= true;
						if((db_tot-dbled_tot) < led_tot)
							led_amt	= (db_tot - dbled_tot);
						else
							led_amt	= led_tot;
						}
						
					if(is_add)
						{
						dbled_tot	+= led_amt;
						Vector vec1	= new Vector();
						vec1.addElement(rs.getString(1));
						vec1.addElement(rs.getString(2));
						vec1.addElement(rs.getString(3));
						vec1.addElement(rs.getString(4));
						vec1.addElement(led_amt+"");
						vec1.addElement(rs.getString(9));
						vec1.addElement(rs.getString(10));
						vec1.addElement(rs.getString(11));
						vec1.addElement(rs.getString(12));
						vec1.addElement((grp)+"");
						vec1.addElement(rs.getString(7));
						vec1.addElement(rs.getString(13));
						vec1.addElement(rs.getString(14));
						vec1.addElement(rs.getString(15));
						vec1.addElement(rs.getString(16));
						vec1.addElement(rs.getString(17));
						vec1.addElement(rs.getString(18));
						vec1.addElement(rs.getString(19));
						vec1.addElement(rs.getString(20));
						db_vec.addElement(vec1);
						}
					}
		
				pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,c.amt,b.amt,a.id,b.id,b.headid,d.code,a.vrno,a.vpat,a.Voucher_NO,a.ph_bill_id,a.gn_bill_id,a.lab_bill_id,a.voucher_id,a.vrtype,a.col_id,a.is_prg FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND c.headid = e.id AND a.orgid = ? AND a.period_id = ? AND b.headid = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6 OR a.vrtype=7 OR  a.vrtype=11) AND a.bounced_cheque=0");
				pt.setInt(1,org_id);
				pt.setInt(2,period_id);
				pt.setInt(3,Integer.parseInt(head.elementAt(0).toString()));
				pt.setString(4,user_date);		
				rs = pt.executeQuery();
				while(rs.next())
					{
					boolean is_add	= false;
					int trans_id	= rs.getInt(7);
					int entry_id	= rs.getInt(8);
					double head_tot	= rs.getDouble(6);
					double led_tot	= rs.getDouble(5);
					double led_amt	= 0;
			
					if(trans_id		!= cr_trans_id)
						{
						cr_trans_id	= trans_id;
						cr_ent_id	= entry_id;
						cr_tot		= head_tot;
						crled_tot	= 0;
						is_add		= true;
						
						if(head_tot > led_tot)
							led_amt	= led_tot;
						else
							led_amt	= head_tot;
						}
					else if(cr_ent_id != entry_id)
						{
						cr_ent_id	= entry_id;
						is_add		= true;
						cr_tot		+= head_tot;
						}
					if(cr_tot > crled_tot)
						{
						is_add		= true;
						if((cr_tot-crled_tot) < led_tot)
							led_amt	= (cr_tot-crled_tot);
						else
							led_amt	= led_tot;
						}
					
					if(is_add)
						{
						crled_tot	+= led_amt;
						Vector vec1	= new Vector();
						vec1.addElement(rs.getString(1));
						vec1.addElement(rs.getString(2));
						vec1.addElement(rs.getString(3));
						vec1.addElement(rs.getString(4));
						vec1.addElement(led_amt+"");
						vec1.addElement(rs.getString(9));
						vec1.addElement(rs.getString(10));
						vec1.addElement(rs.getString(11));
						vec1.addElement(rs.getString(12));
						vec1.addElement((grp)+"");
						vec1.addElement(rs.getString(7));
						vec1.addElement(rs.getString(13));
						vec1.addElement(rs.getString(14));
						vec1.addElement(rs.getString(15));
						vec1.addElement(rs.getString(16));
						vec1.addElement(rs.getString(17));
						vec1.addElement(rs.getString(18));
						vec1.addElement(rs.getString(19));
						vec1.addElement(rs.getString(20));
						cr_vec.addElement(vec1);
						}
					}
				}
			
			if(!db_vec.isEmpty() || !cr_vec.isEmpty())	
				{
				sub.addElement(user_date);
			  	sub.addElement(rs3.getString(2));	
				
				if(!db_vec.isEmpty())
					sub.addElement(db_vec);	
				else
					sub.addElement(new Vector());
					
				if(!cr_vec.isEmpty())
					sub.addElement(cr_vec);	
				else
					sub.addElement(new Vector());
	
				sub.addElement(open_bal_bank+"");	
				sub.addElement(open_bal_cash+"");
				sub.addElement(close_bal_bank+"");
				sub.addElement(close_bal_cash+"");
				vec.addElement(sub);
				}
				
			db_vec		= new Vector();	
			cr_vec		= new Vector();
						
			open_bal_bank	= 0;
			open_bal_cash	= 0;
			close_bal_bank	= 0;
			close_bal_bank	= 0;
			}	
			
		return vec;
		}
	catch(Exception e)
		{
		System.out.println("Error in GetDayBook : "+e);
		return new Vector();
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
	
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
			}
			
		if (rs3 != null)
			{
      		try	 { rs3.close(); } catch (SQLException e) { ; }
      		rs3 = null;
			}
			
		if (rs4 != null)
			{
      		try	 { rs4.close(); } catch (SQLException e) { ; }
      		rs4 = null;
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
//////////////.....................
public int postBilltoAccounts_Others(int head_id,int org_id,double net,String bill_details,int uid,String inv_no,String inv_date) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		boolean is_debiting = false;
		if(net > 0 )
			is_debiting = true;

		boolean is_inv_gr_same = true;

		pt = con.prepareStatement("INSERT INTO acc_other_supplier_bills VALUES(?,NULL,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0)");
		pt.setBoolean(1,is_inv_gr_same);
		pt.setInt(2,head_id);
		pt.setString(3,inv_no);
		pt.setString(4,inv_date);
		pt.setDouble(5,net);
		pt.setDouble(6,0);
		pt.setDouble(7,0);
		pt.setDouble(8,net);
		pt.setBoolean(9,is_debiting);
		pt.setDate(10,new java.sql.Date(System.currentTimeMillis()) );
		pt.setTime(11,new java.sql.Time(System.currentTimeMillis()) );
		pt.setInt(12,uid);
		pt.setBoolean(13,false);
		pt.setDouble(14,0);
		pt.setBoolean(15,true);
		pt.setDouble(16,net);
		pt.setBoolean(17,false);
		pt.setInt(18,org_id);
		pt.setDouble(19,net);
		pt.execute();
		con.commit();
		
		int vr_id=0;
		pt=con.prepareStatement("SELECT MAX(id) FROM acc_other_supplier_bills");
		rs=pt.executeQuery();
		if(rs.next())
			vr_id=rs.getInt(1);
			
		return vr_id;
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
///////////////////////////////////////////////////////END OF FUNCTION////////////////////////////////////////////////////////////////////////////
public double getOpeningBalance_new(int head_id,String date) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();	
		
		double amt = 0;
		
		int period_id  	= -1;
		int org_id     	= -1;
		double opn_bal	= 0;
		
		pt = con.prepareStatement("select period_id,org_id,sum(opn_Dr) from acc_config_head  where  type_id = ? group by type_id");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}

		int date_period = -1;
		
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period 	= rs.getInt(1);
			}
		
		if(date_period >= period_id)
		amt = opn_bal;
		
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b,acc_config_head c where a.id = b.tid and b.headid=c.id and c.type_id = ? and a.user_date < ? and a.orgid=? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
		amt += rs.getDouble(1);
		
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b,acc_config_head c where a.id = b.tid and b.headid=c.id and c.type_id = ? and a.user_date < ? and a.orgid=? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
		amt = amt- rs.getDouble(1);
		
		return amt;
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
////////////////////////............................	
public double getClosingBalance_new(int head_id,String date) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();	
		
		double amt = 0;
		
		int period_id  	= -1;
		int org_id     	= -1;
		double opn_bal	= 0;
		pt = con.prepareStatement("select period_id,org_id,sum(opn_Dr) from acc_config_head  where  type_id = ? group by type_id");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}
		
		int date_period = -1;
		
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period 	= rs.getInt(1);
			}
		
		if(date_period >= period_id)
			amt = opn_bal;
		
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b,acc_config_head c where a.id = b.tid and b.headid = c.id and c.type_id=? and a.user_date <= ? and a.orgid=? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			amt += rs.getDouble(1);
		
		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b,acc_config_head c where a.id = b.tid and b.headid = c.id and c.type_id=? and a.user_date <= ? and a.orgid=? AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			amt = amt- rs.getDouble(1);
		
		return amt;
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
/////////////...........	

public Vector getHeadMonthlySummary(int org_id,int head_id,String date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		Hashtable cr_hash	= new Hashtable();
		Hashtable db_hash	= new Hashtable();
		
		int period_id = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date);
		pt.setString(2,date);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			period_id 	= rs.getInt(1);
			
		
		pt = con.prepareStatement("select month(a.user_date),sum(b.amt) from acc_trans a,acc_trans_db b where a.id=b.tid and b.headid=? and a.vrtype!=5 and a.period_id=? AND a.bounced_cheque=0 group by month(a.user_date)");
		pt.setInt(1,head_id);
		pt.setInt(2,period_id);
		rs = pt.executeQuery();
		while(rs.next())
			db_hash.put(rs.getString(1),rs.getString(2));
		
		
		pt = con.prepareStatement("select month(a.user_date),sum(b.amt) from acc_trans a,acc_trans_cr b where a.id=b.tid and b.headid=? and a.vrtype!=5 and a.period_id=? AND a.bounced_cheque=0 group by month(a.user_date)");
		pt.setInt(1,head_id);
		pt.setInt(2,period_id);
		rs = pt.executeQuery();
		while(rs.next())
			cr_hash.put(rs.getString(1),rs.getString(2));
		
		vec.addElement(db_hash);
		vec.addElement(cr_hash);
		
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
public Vector GetTrialBalance(int period_id,int org_id,String from_date)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		double open_bal	 = 0;
		double close_bal = 0;
		
		//pt = con.prepareStatement("SELECT id,name,opn_Dr - opn_Cr,ldgr_total FROM acc_config_head WHERE org_id = ?");
		pt = con.prepareStatement("SELECT a.id,a.name,a.type_id,b.name FROM acc_config_head a,acc_config_maj_types b WHERE a.type_id=b.id AND a.org_id=? ORDER BY b.name");
		pt.setInt(1,org_id);	
		rs = pt.executeQuery();
		while(rs.next())
			{			
			Vector vec1 = new Vector();	
			String type_name = rs.getString(4);
			int head_id 	 = rs.getInt(1);	
			String head_name = rs.getString(2);
			int type_id		 = rs.getInt(3);
			
			double db_amt = 0;	
			pt = con.prepareStatement("SELECT IFNULL(SUM(b.amt),0) FROM acc_trans a,acc_trans_db b WHERE a.id = b.tid AND b.amt > 0 AND b.headid = ? AND a.period_id = ? and a.vrtype!=5 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				db_amt = rs1.getDouble(1);
			
			double cr_amt = 0;	
			pt = con.prepareStatement("SELECT IFNULL(SUM(b.amt),0) FROM acc_trans a,acc_trans_cr b WHERE a.id = b.tid AND b.amt > 0 AND b.headid = ? AND a.period_id = ? and a.vrtype!=5 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs2 = pt.executeQuery();
			if(rs2.next())
				cr_amt = rs2.getDouble(1);	
				
				
			pt = con.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_db b where a.id=b.tid and b.headid=? and a.period_id=? and a.user_date<? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			pt.setString(3,from_date);
			rs2 = pt.executeQuery();
			if(rs2.next())
				open_bal	+= rs2.getDouble(1);
				
			pt = con.prepareStatement("select sum(b.amt) from acc_trans a,acc_trans_cr b where a.id=b.tid and b.headid=? and a.period_id=? and a.user_date<? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			pt.setString(3,from_date);
			rs2 = pt.executeQuery();
			if(rs2.next())
				open_bal	-= rs2.getDouble(1);
			
			close_bal = db_amt-cr_amt+open_bal;
							
			
				vec1.addElement(head_name);
				vec1.addElement((open_bal)+"");
				vec1.addElement((db_amt)+"");
				vec1.addElement((cr_amt)+"");	
				vec1.addElement((close_bal)+"");
				vec1.addElement(type_name);
				vec1.addElement((type_id)+"");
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
			
		if (rs1 != null)
			{
      		try	 { rs1.close(); } catch (SQLException e) { ; }
      		rs1 = null;
			}
			
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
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
/////////////////////////////////////////////////////................................
public Vector GetTrialBalanceBetweenDates(int org_id,String start,String end)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	ResultSet rs3			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		//pt = con.prepareStatement("SELECT id,name,opn_Dr - opn_Cr,ldgr_total FROM acc_config_head WHERE org_id = ?");
		pt = con.prepareStatement("SELECT c.name,a.name,IFNULL(b.id,a.id),IFNULL(b.name,a.name),IFNULL(b.opn_Dr - b.opn_Cr,a.opn_Dr - a.opn_Cr),IFNULL(b.ldgr_total,a.ldgr_total),c.id FROM acc_config_head a LEFT OUTER JOIN acc_config_head b ON a.id = b.grp,acc_config_maj_types c WHERE a.type_id = c.id AND a.org_id = ? GROUP BY a.id ORDER BY c.order_id,c.name,a.name");
		pt.setInt(1,org_id);	
		rs = pt.executeQuery();
		while(rs.next())
			{			
			Vector vec1 = new Vector();	
			String type_name = rs.getString(1);
			String grp_name	 = rs.getString(2);
			int head_id 	 = rs.getInt(3);	
			String head_name = rs.getString(4);
			int type_id		 = rs.getInt(7);								
			
			double db_amt = 0;	
			pt = con.prepareStatement("SELECT IFNULL(SUM(b.amt),0) FROM acc_trans a,acc_trans_db b WHERE a.id = b.tid AND b.amt > 0 AND b.headid = ? AND a.user_date BETWEEN ? AND ?");
			pt.setInt(1,head_id);
			pt.setString(2,start);
			pt.setString(3,end);
			rs1 = pt.executeQuery();
			if(rs1.next())
				db_amt = rs1.getDouble(1);
			
			double cr_amt = 0;	
			pt = con.prepareStatement("SELECT IFNULL(SUM(b.amt),0) FROM acc_trans a,acc_trans_cr b WHERE a.id = b.tid AND b.amt > 0 AND b.headid = ? AND a.user_date BETWEEN ? AND ?");
			pt.setInt(1,head_id);
			pt.setString(2,start);
			pt.setString(3,end);
			rs2 = pt.executeQuery();
			if(rs2.next())
				cr_amt = rs2.getDouble(1);	
			
			double open_bal		= 0;
			double close_bal	= 0;	
			pt = con.prepareStatement("SELECT Dr_Amt - Cr_Amt FROM (SELECT IFNULL(SUM(b.amt),0) AS 'Dr_Amt' FROM acc_trans a,acc_trans_db b WHERE a.id = b.tid AND a.user_date < ? AND b.headid = ?) p,(SELECT IFNULL(SUM(b.amt),0) AS 'Cr_Amt' FROM acc_trans a,acc_trans_cr b WHERE a.id = b.tid AND a.user_date < ? AND b.headid = ?) q");
			pt.setString(1,start);
			pt.setInt(2,head_id);
			pt.setString(3,start);
			pt.setInt(4,head_id);
			rs3 = pt.executeQuery();
			if(rs3.next())				
				open_bal 	= rs3.getDouble(1);
					
					
			if(db_amt != 0 || cr_amt != 0)
				{
				vec1.addElement(head_name);
				vec1.addElement((open_bal)+"");
				vec1.addElement((db_amt)+"");
				vec1.addElement((cr_amt)+"");	
				vec1.addElement((close_bal)+"");
				vec1.addElement(type_name);
				vec1.addElement(grp_name);
				vec1.addElement((type_id)+"");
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
			
		if (rs1 != null)
			{
      		try	 { rs1.close(); } catch (SQLException e) { ; }
      		rs1 = null;
			}
			
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
			}
			
		if (rs3 != null)
			{
      		try	 { rs3.close(); } catch (SQLException e) { ; }
      		rs3 = null;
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
////////////////////////////////////...................................
public Vector GetVoucherDetails(int tr_id,String date)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT c.name,b.amt AS 'Dr amt',0 AS 'Cr Amt',c.id FROM acc_trans a,acc_trans_db b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id AND a.bounced_cheque=0 AND a.id = ? UNION ALL SELECT c.name,0,b.amt AS 'Cr Amt',c.id FROM acc_trans a,acc_trans_cr b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id AND a.id = ? AND a.bounced_cheque=0");
		pt.setInt(1,tr_id);
		pt.setInt(2,tr_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1	= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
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
///////////////////////////////////.............................................
public Vector GetVoucherBillDetails(int headid,int trans_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		/*
		pt = con.prepareStatement("SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,cash_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND b.headid = ? AND c.id = ? GROUP BY d.id UNION ALL "
								 +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,ph_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND b.headid = ? AND c.id = ? GROUP BY d.id UNION ALL " 
								 +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,lab_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND b.headid = ? AND c.id = ? GROUP BY d.id UNION ALL "
								 +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,ip_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND b.headid = ? AND c.id = ? GROUP BY d.id UNION ALL "
								 +"SELECT e.name,e.display_number,d.total FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,acc_pat_pay_receipts d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND b.headid = ? AND c.id = ? GROUP BY d.id");
		pt.setInt(1,headid);
		pt.setInt(2,trans_id);
		pt.setInt(3,headid);
		pt.setInt(4,trans_id);
		pt.setInt(5,headid);
		pt.setInt(6,trans_id);
		pt.setInt(7,headid);
		pt.setInt(8,trans_id);
		pt.setInt(9,headid);
		pt.setInt(10,trans_id);
		rs = pt.executeQuery();
		*/
		pt =con.prepareStatement("SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,cash_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND a.id = ? AND a.bounced_cheque=0 GROUP BY d.id UNION ALL "
							    +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,ph_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND a.id = ? AND a.bounced_cheque=0 GROUP BY d.id UNION ALL  "
							    +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,lab_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND a.id = ? AND a.bounced_cheque=0 GROUP BY d.id UNION ALL "
							    +"SELECT e.name,e.display_number,d.paid FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,ip_bills d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND a.id = ? AND a.bounced_cheque=0 GROUP BY d.id UNION ALL "
							    +"SELECT e.name,e.display_number,d.total FROM acc_trans a,acc_trans_cr b,acc_cash_collected c,acc_pat_pay_receipts d,rec_patient e WHERE a.id = b.tid AND a.col_id = c.id AND d.pat_id = e.id AND d.collection_id = c.id AND a.id = ? AND a.bounced_cheque=0 GROUP BY d.id");
		pt.setInt(1,trans_id);
		pt.setInt(2,trans_id);
		pt.setInt(3,trans_id);
		pt.setInt(4,trans_id);
		pt.setInt(5,trans_id);	
		rs = pt.executeQuery();					    
		while(rs.next())
			{
			Vector vec1		= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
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
///////////////////////////////////.............................................
public Vector get_ph_bill_details(int ph_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from ph_goods_receipt_details a,ph_batch b,ph_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		pt.setInt(1,ph_bill_id);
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
///////////////////////////////////.............................................
public Vector get_ph_goods(int ph_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM ph_goods_receipt a WHERE id=?");
		pt.setInt(1,ph_bill_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			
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
///////////////////////////////////.............................................

public Vector get_gn_bill_details(int gn_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from gn_goods_receipt_details a,gn_batch b,gn_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		pt.setInt(1,gn_bill_id);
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
///////////////////////////////////.............................................
public Vector get_gn_goods(int gn_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM gn_goods_receipt a WHERE id=?");
		pt.setInt(1,gn_bill_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			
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
///////////////////////////////////.............................................

public Vector get_lab_bill_details(int lab_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from lab_goods_receipt_details a,lab_med_batch b,lab_med_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		pt.setInt(1,lab_bill_id);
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
///////////////////////////////////.............................................
public Vector get_lab_goods(int lab_bill_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM lab_goods_receipt a WHERE id=?");
		pt.setInt(1,lab_bill_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			vec.addElement(rs.getString(1));
			vec.addElement(rs.getString(2));
			vec.addElement(rs.getString(3));
			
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
///////////////////////////////////.............................................
public Vector get_pay_bill_details(int vr_id)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT grn_bill_id,bill_type FROM cash_voucher_details WHERE vr_id=?");
		pt.setInt(1,vr_id);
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
///////////////////////////////////.............................................
public Vector GetpayBills(int type,int bill_id)throws Exception
	{		
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec1			= new Vector();
		if(type == 1)
		{
			pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM ph_goods_receipt a WHERE id=?");
			pt.setInt(1,bill_id);
			rs = pt.executeQuery();
		if(rs.next())
			{			
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));			
			}
		
		}
		else if(type == 2)
		{		
		pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM gn_goods_receipt a WHERE id=?");
		pt.setInt(1,bill_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			
			}
		}
		else if(type == 3)
		{
		
		pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM lab_goods_receipt a WHERE id=?");
		pt.setInt(1,bill_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			
			}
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
///////////////////////////////////.............................................
	
public Vector get_pay_all_details(int bill_id,int type)throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		Vector vec			= new Vector();
		if(type==1)		
			pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from ph_goods_receipt_details a,ph_batch b,ph_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		else if(type == 2)
			pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from gn_goods_receipt_details a,gn_batch b,gn_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		else if(type == 3)
			pt = con.prepareStatement("select c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id from lab_goods_receipt_details a,lab_med_batch b,lab_med_prods c where a.batch_id = b.id and b.prods_id = c.id and a.mr_id =?");
		pt.setInt(1,bill_id);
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
/////////////////..................
public Vector Get_Bill_Details(int Voucher_ID)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		int Bill_ID			= 0;
		int Type_ID			= 0;
		
		pt = con.prepareStatement("SELECT grn_bill_id,bill_type FROM cash_voucher_details WHERE vr_id = "+Voucher_ID);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Bill_ID			= rs.getInt(1);
			Type_ID			= rs.getInt(2);
			
			Vector vec1		= new Vector();
			
			if(Type_ID == 1)
				pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM ph_goods_receipt a WHERE id = "+Bill_ID);
			if(Type_ID == 2)
				pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM gn_goods_receipt a WHERE id = "+Bill_ID);
			if(Type_ID == 3)
				pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM lab_goods_receipt a WHERE id = "+Bill_ID);
				
			/*if(Type_ID == 1)
				pt = con.prepareStatement("SELECT b.invno,DATE_FORMAT(b.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_ph_supplier_bills b WHERE a.bill_id = b.id AND a.vr_id = "+Bill_ID);
			if(Type_ID == 2)
				pt = con.prepareStatement("SELECT b.invno,DATE_FORMAT(b.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_gn_supplier_bills b WHERE a.bill_id = b.id AND a.vr_id = "+Bill_ID);
			if(Type_ID == 3)
				pt = con.prepareStatement("SELECT b.invno,DATE_FORMAT(b.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_lab_supplier_bills b WHERE a.bill_id = b.id AND a.vr_id = "+Bill_ID);
				
			if(Type_ID == 1)
				pt = con.prepareStatement("SELECT c.gr_no,c.invno,DATE_FORMAT(c.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_ph_supplier_bills b,ph_goods_receipt c WHERE a.bill_id = b.id AND c.id = b.grn_bill_id AND b.grn_bill_id = "+Bill_ID);
			if(Type_ID == 2)
				pt = con.prepareStatement("SELECT c.gr_no,c.invno,DATE_FORMAT(c.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_gn_supplier_bills b,gn_goods_receipt c WHERE a.bill_id = b.id AND c.id = b.grn_bill_id AND b.grn_bill_id = "+Bill_ID);
			if(Type_ID == 3)
				pt = con.prepareStatement("SELECT c.gr_no,c.invno,DATE_FORMAT(c.invdate,'%d-%m-%Y'),b.net,a.paid_amt,b.pending_amt FROM cash_voucher_details a,acc_lab_supplier_bills b,lab_goods_receipt c WHERE a.bill_id = b.id AND c.id = b.grn_bill_id AND b.grn_bill_id = "+Bill_ID);*/	
					
			rs1 = pt.executeQuery();
			if(rs1.next())		
				{
				vec1.addElement(rs1.getString(1));	
				vec1.addElement(rs1.getString(2));
				vec1.addElement(rs1.getString(3));
				/*vec1.addElement(rs1.getString(4));
				vec1.addElement(rs1.getString(5));
				vec1.addElement(rs1.getString(6));*/
				}
			
				Vector sub			= new Vector();	
				if(Type_ID == 1)
					pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM ph_goods_receipt_details a,ph_batch b,ph_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID);
				if(Type_ID == 2)
					pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM gn_goods_receipt_details a,gn_batch b,gn_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID);
				if(Type_ID == 3)
					pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM lab_goods_receipt_details a,lab_med_batch b,lab_med_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID); 
				
				rs2 = pt.executeQuery();
				while(rs2.next())
					{
					Vector sub1		= new Vector();
					sub1.addElement(rs2.getString(1));
					sub1.addElement(rs2.getString(2));
					sub1.addElement(rs2.getString(3));
					sub1.addElement(rs2.getString(4));
					sub1.addElement(rs2.getString(5));
					sub1.addElement(rs2.getString(6));
					sub1.addElement(rs2.getString(7));
					sub1.addElement(rs2.getString(8));
					sub1.addElement(rs2.getString(9));
					sub1.addElement(rs2.getString(10));
					sub.addElement(sub1);	
					}
				vec1.addElement(sub);
				vec.addElement(vec1);
				//}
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
		if (rs1 != null)
			{
      		try	 { rs1.close(); } catch (SQLException e) { ; }
      		rs1 = null;
			}
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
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
/////////////////..................		
public Vector Get_Credit_Bill_Details(int Type_ID,int Bill_ID)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs1			= null;
	ResultSet rs2			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();

		if(Type_ID == 1)
			pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM ph_goods_receipt a WHERE id = "+Bill_ID);
		if(Type_ID == 2)
			pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM gn_goods_receipt a WHERE id = "+Bill_ID);
		if(Type_ID == 3)
			pt = con.prepareStatement("SELECT a.gr_no,a.invno,DATE_FORMAT(a.enterdate,'%d-%m-%Y') FROM lab_goods_receipt a WHERE id = "+Bill_ID);				
				
		rs1 = pt.executeQuery();
		if(rs1.next())		
			{
			Vector vec1			= new Vector();
							
			vec1.addElement(rs1.getString(1));	
			vec1.addElement(rs1.getString(2));
			vec1.addElement(rs1.getString(3));
				
			Vector sub			= new Vector();	
			if(Type_ID == 1)
				pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM ph_goods_receipt_details a,ph_batch b,ph_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID);
			if(Type_ID == 2)
				pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM gn_goods_receipt_details a,gn_batch b,gn_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID);
			if(Type_ID == 3)
				pt = con.prepareStatement("SELECT c.name,a.quantity,a.free,a.unitprice,a.totalamt,a.tax,a.disc,a.netamt,a.id,a.batch_id FROM lab_goods_receipt_details a,lab_med_batch b,lab_med_prods c WHERE a.batch_id = b.id AND b.prods_id = c.id AND a.mr_id = "+Bill_ID); 
			
			rs2 = pt.executeQuery();
			while(rs2.next())
				{
				Vector sub1		= new Vector();
				sub1.addElement(rs2.getString(1));
				sub1.addElement(rs2.getString(2));
				sub1.addElement(rs2.getString(3));
				sub1.addElement(rs2.getString(4));
				sub1.addElement(rs2.getString(5));
				sub1.addElement(rs2.getString(6));
				sub1.addElement(rs2.getString(7));
				sub1.addElement(rs2.getString(8));
				sub1.addElement(rs2.getString(9));
				sub1.addElement(rs2.getString(10));
				sub.addElement(sub1);	
				}
			vec1.addElement(sub);
			vec.addElement(vec1);
			}
		
		return vec;	
		}
	finally
		{
		if (rs1 != null)
			{
      		try	 { rs1.close(); } catch (SQLException e) { ; }
      		rs1 = null;
			}
		if (rs2 != null)
			{
      		try	 { rs2.close(); } catch (SQLException e) { ; }
      		rs2 = null;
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
/////////////////..................
public Vector getBankName(String Query_String)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();

		pt = con.prepareStatement("SELECT NAME FROM acc_config_head WHERE type_id = 3 AND NAME LIKE '%"+Query_String+"%'");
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
////////////////...........
public Vector Get_Cash_Book(int org_id,int period_id,int head_id,String date1,String date2) throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs		= null;
	try
		{
		con				= util.DBConnectionManager.getConnectionFromPool();

		Vector vec		= new Vector();
		Vector db_vec 	= new Vector();
		Vector cr_vec 	= new Vector();
		
		int db_trans_id	= 0;
		int cr_trans_id	= 0;
		double db_tot	= 0;
		double cr_tot	= 0;
		int db_ent_id	= 0;
		int cr_ent_id	= 0;
		double dbled_tot= 0;
		double crled_tot= 0;
		//int head_id		= 0;
		
		pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,b.amt,c.amt,a.id,c.id,c.headid,a.vpat FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND b.headid = e.id AND a.orgid = ? AND a.period_id = ? AND c.headid = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date BETWEEN ? AND ? /*AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6)*/ AND a.bounced_cheque=0 ORDER BY a.user_date");
		//pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,b.amt,c.amt,a.id,c.id,c.headid FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND b.headid = e.id AND a.orgid = ? AND a.period_id = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date BETWEEN ? AND ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) ORDER BY a.user_date");
		//pt = con.prepareStatement("select date_format(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,b.amt,c.amt,a.id,c.id,c.headid from acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e where a.vrtype=d.vid and c.tid=a.id and b.tid=a.id and b.headid=e.id and a.orgid=? and a.period_id=? and b.amt!=0 and c.amt!=0 and a.user_date between ? and ? and a.is_approved=1 order by a.user_date");
		pt.setInt(1,org_id);
		pt.setInt(2,period_id);
		pt.setInt(3,head_id);
		pt.setString(4,date1);
		pt.setString(5,date2);
		rs = pt.executeQuery();
		while(rs.next())
			{
			boolean is_add	= false;
			int trans_id	= rs.getInt(7);
			int entry_id	= rs.getInt(8);
			double head_tot	= rs.getDouble(6);
			double led_tot	= rs.getDouble(5);
			double led_amt	= 0;

			if(trans_id != db_trans_id)
				{
				db_trans_id	= trans_id;
				db_ent_id	= entry_id;
				db_tot		= head_tot;
				dbled_tot	= 0;
				is_add		= true;
				
				if(head_tot > led_tot)
					led_amt	= led_tot; 
				else
					led_amt	= head_tot;
				}
			else if(db_ent_id != entry_id)
				{
				db_ent_id	= entry_id;
				is_add		= true;
				db_tot		+= head_tot;
				}
			if(db_tot > dbled_tot)
				{
				is_add		= true;
				if((db_tot-dbled_tot) < led_tot)
					led_amt	= (db_tot - dbled_tot);
				else
					led_amt	= led_tot;
				}
				
			if(is_add)
				{
				dbled_tot	+= led_amt;
				Vector vec1	= new Vector();
				vec1.addElement(rs.getString(1));
				vec1.addElement(rs.getString(2));
				vec1.addElement(rs.getString(3));
				vec1.addElement(rs.getString(4));
				vec1.addElement(led_amt+"");
				vec1.addElement(rs.getString(9));
				vec1.addElement(rs.getString(10));
				db_vec.addElement(vec1);
				}
			}

		pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,c.amt,b.amt,a.id,b.id,b.headid,a.vpat FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND c.headid = e.id AND a.orgid = ? AND a.period_id = ? AND b.headid = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date BETWEEN ? AND ? /*AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6)*/ AND a.bounced_cheque=0 ORDER BY a.user_date");
		//pt = con.prepareStatement("SELECT DATE_FORMAT(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,c.amt,b.amt,a.id,b.id,b.headid FROM acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e WHERE a.vrtype = d.vid AND c.tid = a.id AND b.tid = a.id AND c.headid = e.id AND a.orgid = ? AND a.period_id = ? AND b.amt != 0 AND c.amt != 0 AND a.user_date BETWEEN ? AND ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) ORDER BY a.user_date");
		//pt = con.prepareStatement("select date_format(a.user_date,'%d/%m/%Y'),d.vrtype,a.vamt,e.name,c.amt,b.amt,a.id,b.id,b.headid from acc_trans a,acc_trans_cr b,acc_trans_db c,acc_config_vrtypes d,acc_config_head e where a.vrtype=d.vid and c.tid=a.id and b.tid=a.id and c.headid=e.id and a.orgid=? and a.period_id=? and b.amt!=0 and c.amt!=0 and a.user_date between ? and ? and a.is_approved=1 order by a.user_date");
		pt.setInt(1,org_id);
		pt.setInt(2,period_id);
		pt.setInt(3,head_id);
		pt.setString(4,date1);
		pt.setString(5,date2);
		rs = pt.executeQuery();
		while(rs.next())
			{
			boolean is_add	= false;
			int trans_id	= rs.getInt(7);
			int entry_id	= rs.getInt(8);
			double head_tot	= rs.getDouble(6);
			double led_tot	= rs.getDouble(5);
			double led_amt	= 0;
	
			if(trans_id		!= cr_trans_id)
				{
				cr_trans_id	= trans_id;
				cr_ent_id	= entry_id;
				cr_tot		= head_tot;
				crled_tot	= 0;
				is_add		= true;
				
				if(head_tot > led_tot)
					led_amt	= led_tot;
				else
					led_amt	= head_tot;
				}
			else if(cr_ent_id != entry_id)
				{
				cr_ent_id	= entry_id;
				is_add		= true;
				cr_tot		+= head_tot;
				}
			if(cr_tot > crled_tot)
				{
				is_add		= true;
				if((cr_tot-crled_tot) < led_tot)
					led_amt	= (cr_tot-crled_tot);
				else
					led_amt	= led_tot;
				}
			
			if(is_add)
				{
				crled_tot	+= led_amt;
				Vector vec1	= new Vector();
				vec1.addElement(rs.getString(1));
				vec1.addElement(rs.getString(2));
				vec1.addElement(rs.getString(3));
				vec1.addElement(rs.getString(4));
				vec1.addElement(led_amt+"");
				vec1.addElement(rs.getString(9));
				vec1.addElement(rs.getString(10));
				cr_vec.addElement(vec1);
				}
			}
	
		vec.addElement(db_vec);
		vec.addElement(cr_vec);
		
		//System.out.println("VECTOR : "+vec);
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
///////////////...................
public double getOpeningBalance(int head_id,String date1,String date2) throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs	    = null;
	try
		{
		con				= util.DBConnectionManager.getConnectionFromPool();

		double amt 		= 0;
	
		int period_id  	= -1;
		int org_id     	= -1;
		double opn_bal	= 0;
	
		pt = con.prepareStatement("select period_id,org_id,opn_Dr from acc_config_head where id = ?");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}
	
		int date_period = -1;
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date1);
		pt.setString(2,date1);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period 	= rs.getInt(1);
			}

		if(date_period >= period_id)
			amt = opn_bal;

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.user_date < ? and a.orgid = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date1);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			if(rs.getString(1) != null)
				amt += rs.getDouble(1);
			}

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.user_date < ? and a.orgid = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date1);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			if(rs.getString(1) != null)
				amt = amt- rs.getDouble(1);
			}

		return amt;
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
/////////////////..................
public double getClosingBalance(int head_id,String date1,String date2) throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs	    = null;
	try
		{
		con				= util.DBConnectionManager.getConnectionFromPool();

		double amt 		= 0;
		int period_id  	= -1;
		int org_id     	= -1;
		double opn_bal	= 0;

		pt = con.prepareStatement("select period_id,org_id,opn_Dr from acc_config_head where id = ?");
		pt.setInt(1,head_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			period_id 	= rs.getInt(1);
			org_id 		= rs.getInt(2);
			opn_bal		= rs.getDouble(3);
			}

		int	date_period = -1;
	
		pt = con.prepareStatement("select id from acc_config_org_periods where period_start <= ? and period_end >= ? and orgid = ?");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			{
			date_period = rs.getInt(1);
			}
	
		if(date_period >= period_id)
			amt = opn_bal;

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_db b where a.id = b.tid and b.headid = ? and a.user_date <= ? and a.orgid = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			amt += rs.getDouble(1);

		pt = con.prepareStatement("select sum(amt) from acc_trans a,acc_trans_cr b where a.id = b.tid and b.headid = ? and a.user_date <= ? and a.orgid = ? AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 6) AND a.bounced_cheque=0");
		pt.setInt(1,head_id);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		rs = pt.executeQuery();
		if(rs.next())
			amt = amt- rs.getDouble(1);

		return amt;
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
///////////////...................	
public Vector GetHeadName(String start,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT NAME FROM acc_config_head WHERE org_id = ? AND is_group = 0 AND NAME LIKE ? ");
		pt.setInt(1,org_id);
		pt.setString(2,start+"%");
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
///////////////...............
public int GetOrgPeriod(int org_id,String date1,String date2)throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs		= null;
	try
		{
		con				= util.DBConnectionManager.getConnectionFromPool();	
		int period_id	= 0;
		pt = con.prepareStatement("select id from acc_config_org_periods where orgid = ? and period_start <= ? and period_end  >= ?");
		pt.setInt(1,org_id);
		pt.setString(2,date1);
		pt.setString(3,date2);
		rs=pt.executeQuery();
		if(rs.next())
			{
			period_id=rs.getInt(1);
			}
		return period_id;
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
///////////////...................
public HashMap Reconcillation(String date1,String date2,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();	
			
		int trans_id	= 0;
		HashMap major	= new HashMap();

		int count = 0;
		pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? AND a.is_prg=0  AND a.bounced_cheque=0  AND a.is_request_cancel = 0 AND a.is_request_confirm = 1 order by a.user_date");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans =rs.getInt(1);
			if(trans_id != temp_trans)
				{
				trans_id = temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
		
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
				major.put(""+trans_id,maj_vec);
		
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
			}// end of while loop
		
		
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
///////////////...................
public void update_reconcillation(int trans_id,Vector debit,Vector credit,String date_db,boolean check,String nar,int no,double amount)throws Exception
	{
			Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();	


	if(debit.size()!=0)
		{
//System.out.println("Check by arasu");
		for(int i=0;i<debit.size();i++)
			{
//System.out.println("Inside Debit");
			Vector temp = (Vector)debit.elementAt(i);
			int id		= Integer.parseInt(temp.elementAt(0).toString());
			int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
			int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
			double amt	= Double.parseDouble(temp.elementAt(3).toString());

			pt = con.prepareStatement("update acc_trans_db set headid=?,amt=? where id=? and tid=? and headid=? ");
			pt.setInt(1,new_headid);
			pt.setDouble(2,amt);
			pt.setInt(3,id);
			pt.setInt(4,trans_id);
			pt.setInt(5,old_headid);
			
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,new_headid);
			pt.executeUpdate();
			

			}///End of For Loop for Debit

		}///End of If Loop for Debit

	if(credit.size()!=0)
		{
		for(int i=0;i<credit.size();i++)
			{
//System.out.println("Inside Credit");
			Vector temp = (Vector)credit.elementAt(i);
			int id		= Integer.parseInt(temp.elementAt(0).toString());
			int old_headid	= Integer.parseInt(temp.elementAt(1).toString());
			int new_headid	= Integer.parseInt(temp.elementAt(2).toString());
			double amt	= Double.parseDouble(temp.elementAt(3).toString());

			pt = con.prepareStatement("update acc_trans_cr set headid=?,amt=? where id=? and tid=? and headid=?");
			pt.setInt(1,new_headid);
			pt.setDouble(2,amt);
			pt.setInt(3,id);
			pt.setInt(4,trans_id);
			pt.setInt(5,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,old_headid);
			pt.executeUpdate();
			

			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
			pt.setDouble(1,amt);
			pt.setInt(2,new_headid);
			pt.executeUpdate();
			

			}///End of For Loop for Credit

		}///End of If Loop for Credit

	if(check)
		{
//System.out.println("Inside Date Change");
		pt = con.prepareStatement("update acc_trans set user_date=? where id=?");
		pt.setString(1,date_db);
		//pt.setString(2,vpat);
		pt.setInt(2,trans_id);
		pt.executeUpdate();
		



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



		pt = con.prepareStatement("update acc_trans_details set year=?,month=?,day=?,day_week =?,day_month = ?,day_year = ?,week_year = ?,week_month = ?  where trans_id = ?");
        		pt.setString(1,year);
        		pt.setString(2,month);
        		pt.setString(3,day);
       		pt.setString(4,day_week);
        		pt.setString(5,day_month);
        		pt.setString(6,day_year);
        		pt.setString(7,week_year);
        		pt.setString(8,week_month);
		pt.setInt(9,trans_id);
		pt.executeUpdate();
		
		}

		pt = con.prepareStatement("update acc_trans set vrno=?,vpat=?,vamt=? where id = ?");
        pt.setInt(1,no);
        pt.setString(2,nar);
        pt.setDouble(3,amount);
        //pt.setInt(4,vr_no);
		pt.setInt(4,trans_id);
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
///////////////...................
public String GetReceiptPostingDetails(int Org_ID,String Receipt_Date,int UID,int PeriodID)throws Exception
	{
	Connection con 		= null;
	PreparedStatement pt= null;
	ResultSet rs		= null;
	CallableStatement cs= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		String Status		= "";

		cs = con.prepareCall("{CALL Get_Accounts_Receipt_details(?,?,?,?,?)}");
		cs.setInt(1,Org_ID);
    	cs.setString(2,Receipt_Date);
    	cs.setInt(3,UID);
    	cs.setInt(4,PeriodID);
    	cs.registerOutParameter(5,java.sql.Types.VARCHAR);
    	cs.execute();

    	Status				= cs.getString(5);	

		con.commit();
							
		return Status;
		}
	catch(Exception e)
		{
		System.out.println("Error While GetReceiptPostingDetails : "+e);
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
			
		if (cs != null)
			{
	  		try	 { cs.close(); } catch (SQLException e) { ; }
	  		cs = null;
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
///////////////...................

public Vector getPeriodWiseIncomeExpenseStatement(String type,int period_id,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec1			= new Vector();

		/*if(type.equals("I"))
			pt = con.prepareStatement("SELECT id,NAME FROM acc_config_head WHERE grp = 0 AND org_id = ? AND type_id = 8 ORDER BY NAME");
		else
			pt = con.prepareStatement("SELECT id,NAME FROM acc_config_head WHERE grp = 0 AND org_id = ? AND type_id = 10 ORDER BY NAME");*/
			
		if(type.equals("I"))
			pt = con.prepareStatement("SELECT a.id,a.NAME,b.name FROM acc_config_head a,acc_config_maj_types b WHERE a.type_id = b.id AND a.grp = 0 AND a.org_id = ? AND a.type_id = 8 ORDER BY b.name,a.name");			
		else
			pt = con.prepareStatement("SELECT a.id,a.NAME,b.name FROM acc_config_head a,acc_config_maj_types b WHERE a.type_id = b.id AND a.grp = 0 AND a.org_id = ? AND a.type_id = 10 ORDER BY b.name,a.name");
		
		pt.setInt(1,org_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub		= new Vector();	
			
			double head_db	= 0;
			double head_cr	= 0;
			double head_fin	= 0;
							
			int head_id		= rs.getInt(1);
			
			sub.addElement(head_id+"");
			sub.addElement(rs.getString(2));

			//pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_db b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id AND a.is_request_cancel = 0 AND a.is_request_confirm = 1 AND c.id = ? AND a.period_id = ?");
			pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_db b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id  AND c.id = ? AND a.period_id = ? AND a.vrtype != 6 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				head_db		= rs1.getDouble(1);
				
			//pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_cr b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id AND a.is_request_cancel = 0 AND a.is_request_confirm = 1 AND c.id = ? AND a.period_id = ?");
			pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_cr b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id  AND c.id = ? AND a.period_id = ? AND a.vrtype != 6 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				head_cr		= rs1.getDouble(1);
			
			if(type.equals("E"))
				head_fin	= head_db - head_cr;
			else
				head_fin	= head_cr - head_db;
				
			sub.addElement(Math.abs(head_fin)+"");
			sub.addElement(rs.getString(3));

			vec1.addElement(sub);
			}
//System.out.println("period" + vec1);		
		
		return vec1;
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
//////////////////
public Vector getGroupDetails(String type,int period_id,int org_id,int group_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	ResultSet rs1			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec1			= new Vector();
		
		pt = con.prepareStatement("SELECT id,NAME FROM acc_config_head WHERE org_id = ? AND grp = ? ORDER BY NAME");
		pt.setInt(1,org_id);
		pt.setInt(2,group_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub		= new Vector();	
			
			double head_db	= 0;
			double head_cr	= 0;
			double head_fin	= 0;
							
			int head_id		= rs.getInt(1);
			
			sub.addElement(head_id+"");
			sub.addElement(rs.getString(2));

			pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_db b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id  AND c.id = ? AND a.period_id = ? AND a.vrtype != 6 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				head_db		= rs1.getDouble(1);
				
			pt = con.prepareStatement("SELECT SUM(b.amt) FROM acc_trans a,acc_trans_cr b,acc_config_head c WHERE a.id = b.tid AND b.headid = c.id   AND c.id = ? AND a.period_id = ? AND a.vrtype != 6 AND a.bounced_cheque=0");
			pt.setInt(1,head_id);
			pt.setInt(2,period_id);
			rs1 = pt.executeQuery();
			if(rs1.next())
				head_cr		= rs1.getDouble(1);
			
			if(type.equals("E"))
				head_fin	= head_db - head_cr;
			else
				head_fin	= head_cr - head_db;
				
			sub.addElement(Math.abs(head_fin)+"");
			
			vec1.addElement(sub);
			}
//System.out.println("group" + vec1);		
		return vec1;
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
///////////////////.............
public Vector Get_Receipt_Payment_Bill_Details(int Col_ID,int type_id,int debit_id,int acc_head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();	
		int Is_Receipts		= 0;
		int Acc_Mod_ID		= 0;
			
		pt = con.prepareStatement("SELECT acc_mod_id,is_receipts FROM `acc_cash_collected` WHERE id = "+Col_ID);
		rs = pt.executeQuery();
		if(rs.next())
			{
			Acc_Mod_ID		= rs.getInt(1);
			Is_Receipts		= rs.getInt(2);
			}
	
		if(Acc_Mod_ID == 1 && Is_Receipts == 1)		// Advance Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,0,b.total,b.total,0,b.bill_display,a.id,b.id,1,1 FROM rec_patient a,acc_pat_pay_receipts b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 2 && Is_Receipts == 1)		// IP Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,2,1 FROM rec_patient a,ip_bills b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 3 && Is_Receipts == 1 && type_id==11)		// Genrel Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,3,1 FROM rec_patient a,cash_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 3 && Is_Receipts == 1 && type_id==6)		// Genrel Bills Due And Company Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,3,1 FROM rec_patient a,cash_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND b.collection_id="+Col_ID+" AND b.debit_id="+debit_id);
			
		if(Acc_Mod_ID == 3 && Is_Receipts == 1 && type_id==11)		// Genrel Bills Paid
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,3,1 FROM rec_patient a,cash_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND b.collection_id="+Col_ID);		
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==11)		// Pharmacy Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
		
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==8 && acc_head_id==2)		// Pharmacy Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
						
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==6)		// Pharmacy Bills Due And Company Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND b.collection_id="+Col_ID+" AND b.debit_id="+debit_id );
		
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==2)		// Pharmacy Bills Paid
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==8 && acc_head_id !=157 && acc_head_id!=2)		// Pharmacy Income
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND  b.collection_id="+Col_ID+" AND b.debit_id="+acc_head_id);
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==8 && acc_head_id ==157)		// Pharmacy Income cash
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND  b.collection_id="+Col_ID);	
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 1 && type_id==8 && acc_head_id ==0)		// Pharmacy Income cash
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,1 FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id  AND  b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==11)		// Laboratory Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
		
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==8 && acc_head_id==2)		// Laboratory Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==6)		// Laboratory Bills Due And Company Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND b.collection_id="+Col_ID+" AND b.debit_id="+debit_id);
			
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==2)		// Laboratory Bills Paid
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==8 && acc_head_id !=157 && acc_head_id!=2)		// Laboratory Income
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND  b.collection_id="+Col_ID+" AND b.debit_id="+acc_head_id);
		
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==8 && acc_head_id ==157)		// Laboratory Income Cash
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND  b.collection_id="+Col_ID);
		
		if(Acc_Mod_ID == 5 && Is_Receipts == 1 && type_id==8 && acc_head_id ==0)		// Laboratory Income Cash
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,5,1 FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id  AND  b.collection_id="+Col_ID);
							
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==11)		// Registration Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
		
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==8 && acc_head_id==2 )		// Registration Bills Discount
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.disc!=0 AND b.collection_id="+Col_ID);
		
		
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==6)		// Registration Bills Due And Company Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND b.collection_id="+Col_ID+" AND b.debit_id="+debit_id);
			
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==2)		// Registration Bills Paid
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==8 && acc_head_id !=157 && acc_head_id!=2)		// Registration Income
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.balance!=0 AND  b.collection_id="+Col_ID+" AND b.debit_id="+acc_head_id);	
				
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==8 && acc_head_id ==157)		// Registration Income
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.paid!=0 AND  b.collection_id="+Col_ID);		
		
		if(Acc_Mod_ID == 6 && Is_Receipts == 1 && type_id==8 && acc_head_id ==0)		// Registration Income
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,6,1 FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id  AND  b.collection_id="+Col_ID);	
			
		if(Acc_Mod_ID == 2 && Is_Receipts == 0)		// IP Return Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.repaid,b.balance,b.bill_display,a.id,b.id,2,0 FROM rec_patient a,ip_bills b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
				
		if(Acc_Mod_ID == 3 && Is_Receipts == 0)		// Genrel Return Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,3,0 FROM rec_patient a,cash_bills_returns b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 0)		// Pharmacy Return Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,4,0 FROM rec_patient a,ph_bills_returns b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
			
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
			vec1.addElement(rs.getString(12));
			vec1.addElement(rs.getString(13));
			vec.addElement(vec1);
			}	
		return vec;
		}
	catch(Exception e)	
		{
		System.out.println("Error While Get_Receipt_Payment_Bill_Details : "+e);	
		return new Vector();			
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
/////////////...............
public Vector Get_Bill_Pat_Details(int Col_ID,int Is_Receipts,int Acc_Mod_ID,int bill_id )throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();	
		
	
			
		if(Acc_Mod_ID == 2 && Is_Receipts == 1)		// IP Bills
			pt = con.prepareStatement("SELECT c.particulars,c.amt,0,0,0 FROM ip_bills a,ser_ip_pat_bill b,ser_ip_pat_bill_contents c WHERE a.bill_id=b.bill_id AND b.bill_id=c.bill_id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 3 && Is_Receipts == 1)		// Genrel Bills
			pt = con.prepareStatement("SELECT c.name,b.rate,0,0,0 FROM cash_bills a,cash_bill_particular_details b,cash_config_head c WHERE a.id=b.bill_id AND c.id=b.particular_id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 1)		// Pharmacy Bills
			pt = con.prepareStatement("SELECT c.name,d.batch_no,b.units,b.mrp,b.total FROM ph_bills a,ph_bills_order_details b,ph_prods c,ph_batch d WHERE a.order_id=b.order_id AND b.batch_id=d.id AND d.prods_id=c.id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 5 && Is_Receipts == 1)		// Laboratory Bills
			pt = con.prepareStatement("SELECT e.test_name,f.spec_name,g.dept_name,e.rate,0 FROM lab_bills a,lab_bills_order b,lab_reg_maj_regno c,lab_reg_dept_regno d,lab_test_reg e,lab_config_master_specimen f,lab_config_master_dept g WHERE a.order_id=b.id AND b.maj_id=c.maj_id AND c.maj_id=d.maj_id AND d.dept_autoid=e.dept_autoid AND e.spec_id=f.spec_code AND d.dept_id=g.dept_code AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 6 && Is_Receipts == 1)		// Registration Bills
			pt = con.prepareStatement("SELECT c.name,a.total,d.name,0,0 FROM rec_bills a,rec_patient_opvisits b,rec_config_msc_consultants c,rec_config_msc_departments d WHERE a.visit_id=b.id AND b.doctor_id=c.id AND c.dept_id=d.id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);				
			
		if(Acc_Mod_ID == 2 && Is_Receipts == 0)		// IP Return Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc FROM rec_patient a,ip_bills b WHERE a.id=b.pat_id AND b.collection_id="+Col_ID);
				
		if(Acc_Mod_ID == 3 && Is_Receipts == 0)		// Genrel Return Bills
			pt = con.prepareStatement("SELECT c.name,b.rate,0,0,0 FROM cash_bills_returns a,cash_bill_particular_details_returns b,cash_config_head c WHERE a.id=b.bill_id AND c.id=b.particular_id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		if(Acc_Mod_ID == 4 && Is_Receipts == 0)		// Pharmacy Return Bills
			pt = con.prepareStatement("SELECT c.name,d.batch_no,b.units,b.mrp,b.total FROM ph_bills_returns a,ph_bills_order_details_returns b,ph_prods c,ph_batch d WHERE a.order_id=b.order_id AND b.batch_id=d.id AND d.prods_id=c.id AND a.id="+bill_id+" AND a.collection_id="+Col_ID);
			
		rs = pt.executeQuery();
		while(rs.next())	
			{
			Vector vec1		= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
			vec1.addElement(rs.getString(5));
			vec.addElement(vec1);
			}	
		return vec;
		}
	catch(Exception e)	
		{
		System.out.println("Error While Get_Receipt_Payment_Bill_Details : "+e);	
		return new Vector();			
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
public double get_head_closing_balance(int head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		
	int period_id		=	0;
	double open_bal		=	0;
	String period_date	=	"";
	double head_total	=	0;
	double close_bal	=	0;
	

	pt=con.prepareStatement("SELECT id,period_start FROM acc_config_org_periods WHERE is_period_closed=0");
	rs=pt.executeQuery();
	if(rs.next())
		{
		period_id	=rs.getInt(1);
		period_date	=rs.getString(2);		
		}
		
	pt=con.prepareStatement("SELECT Dr_Amt - Cr_Amt FROM (SELECT IFNULL(SUM(b.amt),0) AS 'Dr_Amt' FROM acc_trans a,acc_trans_db b WHERE a.id = b.tid  AND a.period_id=? AND b.headid = ? AND a.bounced_cheque=0) p,(SELECT IFNULL(SUM(b.amt),0) AS 'Cr_Amt' FROM acc_trans a,acc_trans_cr b WHERE a.id = b.tid AND a.period_id=?  AND b.headid = ? AND a.bounced_cheque=0) q");
	pt.setInt(1,period_id);
	pt.setInt(2,head_id);
	pt.setInt(3,period_id);
	pt.setInt(4,head_id);
	rs=pt.executeQuery();
	if(rs.next())
		head_total=rs.getDouble(1);


	pt=con.prepareStatement("SELECT Dr_Amt - Cr_Amt FROM (SELECT IFNULL(SUM(b.amt),0) AS 'Dr_Amt' FROM acc_trans a,acc_trans_db b WHERE a.id = b.tid AND a.user_date < ? AND b.headid = ? AND a.bounced_cheque=0) p,(SELECT IFNULL(SUM(b.amt),0) AS 'Cr_Amt' FROM acc_trans a,acc_trans_cr b WHERE a.id = b.tid AND a.user_date < ? AND b.headid = ? AND a.bounced_cheque=0) q");
	pt.setString(1,period_date);
	pt.setInt(2,head_id);
	pt.setString(3,period_date);
	pt.setInt(4,head_id);
	rs=pt.executeQuery();
	if(rs.next())
		open_bal=rs.getDouble(1);

	 close_bal	=head_total+open_bal;

	return close_bal;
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
public Vector Get_sub_ledger_Bill_Details(int Acc_Mod_ID,String date1,String date2)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();	
		
	
		if(Acc_Mod_ID == 1)		// Advance Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,0,b.total,b.total,0,b.bill_display,a.id,b.id FROM rec_patient a,acc_pat_pay_receipts b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
			
		if(Acc_Mod_ID == 2)		// IP Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id FROM rec_patient a,ip_bills b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
			
		if(Acc_Mod_ID == 3)		// Genrel Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id FROM rec_patient a,cash_bills b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
			
		if(Acc_Mod_ID == 4)		// Pharmacy Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id FROM rec_patient a,ph_bills b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
			
		if(Acc_Mod_ID == 5)		// Laboratory Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id FROM rec_patient a,lab_bills b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
						
		if(Acc_Mod_ID == 6)		// Registration Bills
			pt = con.prepareStatement("SELECT a.name,a.display_number,DATE_FORMAT( b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id FROM rec_patient a,rec_bills b WHERE a.id=b.pat_id AND b.is_submitted=0 AND b.date between '"+date1+"' and '"+date2+"'");
			
		
			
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
	catch(Exception e)	
		{
		System.out.println("Error While Get_sub_ledger_Bill_Details : "+e);	
		return new Vector();			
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
public Vector Get_sub_Bill_Pat_Details(int Acc_Mod_ID,int bill_id )throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();	
		
	
			
		if(Acc_Mod_ID == 2)		// IP Bills
			pt = con.prepareStatement("SELECT c.particulars,c.amt,0,0,0 FROM ip_bills a,ser_ip_pat_bill b,ser_ip_pat_bill_contents c WHERE a.bill_id=b.bill_id AND b.bill_id=c.bill_id AND a.id="+bill_id);
			
		if(Acc_Mod_ID == 3)		// Genrel Bills
			pt = con.prepareStatement("SELECT c.name,b.rate,0,0,0 FROM cash_bills a,cash_bill_particular_details b,cash_config_head c WHERE a.id=b.bill_id AND c.id=b.particular_id AND a.id="+bill_id);
			
		if(Acc_Mod_ID == 4)		// Pharmacy Bills
			pt = con.prepareStatement("SELECT c.name,d.batch_no,b.units,b.mrp,b.total FROM ph_bills a,ph_bills_order_details b,ph_prods c,ph_batch d WHERE a.order_id=b.order_id AND b.batch_id=d.id AND d.prods_id=c.id AND a.id="+bill_id);
			
		if(Acc_Mod_ID == 5)		// Laboratory Bills
			pt = con.prepareStatement("SELECT e.test_name,f.spec_name,g.dept_name,e.rate,0 FROM lab_bills a,lab_bills_order b,lab_reg_maj_regno c,lab_reg_dept_regno d,lab_test_reg e,lab_config_master_specimen f,lab_config_master_dept g WHERE a.order_id=b.id AND b.maj_id=c.maj_id AND c.maj_id=d.maj_id AND d.dept_autoid=e.dept_autoid AND e.spec_id=f.spec_code AND d.dept_id=g.dept_code AND a.id="+bill_id);
			
		if(Acc_Mod_ID == 6)		// Registration Bills
			pt = con.prepareStatement("SELECT c.name,a.paid,d.name,0,0 FROM rec_bills a,rec_patient_opvisits b,rec_config_msc_consultants c,rec_config_msc_departments d WHERE a.visit_id=b.id AND b.doctor_id=c.id AND c.dept_id=d.id AND a.id="+bill_id);				
						
		rs = pt.executeQuery();
		while(rs.next())	
			{
			Vector vec1		= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
			vec1.addElement(rs.getString(5));
			vec.addElement(vec1);
			}	
		return vec;
		}
	catch(Exception e)	
		{
		System.out.println("Error While Get_sub_Bill_Pat_Details : "+e);	
		return new Vector();			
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
public Vector get_head_open(int org_id,int type_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();
		
		pt = con.prepareStatement("SELECT id,NAME,opn_Dr,opn_Cr FROM acc_config_head WHERE org_id=? and type_id=? ");
		pt.setInt(1,org_id);
		pt.setInt(2,type_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1		= new Vector();
			vec1.addElement(rs.getString(1));
			vec1.addElement(rs.getString(2));
			vec1.addElement(rs.getString(3));
			vec1.addElement(rs.getString(4));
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
///////////////...............
/*
public ResultSet getAccountingPeriods(int org_id) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();	
		
		pt = con.prepareStatement("select date_format(period_start,'%d/%m/%Y'),date_format(period_end,'%d/%m/%Y'),date_format(period_start,'%Y/%m/%d'),date_format(period_end,'%Y/%m/%d'),id from acc_config_org_periods where orgid = ?");
		pt.setInt(1,org_id);
		CachedRowSet crs = new CachedRowSetImpl();
		crs.populate(pt.executeQuery());	
		return crs;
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
/////////////..............	
///////////////..............
public void add_opening_balance(Vector vec,int uid)throws Exception
	{
 	Connection con 			= null;
	PreparedStatement pt    = null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		for(int i=0;i<vec.size();i++)           
			{
			Vector vec1     = (Vector)vec.elementAt(i); 				
			int head_id		=	Integer.parseInt(vec1.elementAt(0).toString());
			
			pt=con.prepareStatement("update acc_config_head set opn_Dr=?,opn_Cr=? where id=?");
			pt.setDouble(1,Double.parseDouble(vec1.elementAt(1).toString()));
			pt.setDouble(2,Double.parseDouble(vec1.elementAt(2).toString()));
			pt.setInt(3,head_id);
			pt.executeUpdate();	
			
			pt = con.prepareStatement("insert into acc_open_bal values(null,?,?,?,?,?,?)");   
			pt.setInt(1,head_id);
			pt.setDouble(2,Double.parseDouble(vec1.elementAt(1).toString()));
			pt.setDouble(3,Double.parseDouble(vec1.elementAt(2).toString()));
			pt.setInt(4,uid);
			pt.setDate(5,new java.sql.Date(System.currentTimeMillis()));
			pt.setTime(6,new java.sql.Time(System.currentTimeMillis()));			
			pt.execute();			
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
			try  { pt.close(); } catch (SQLException e) { ; }
			pt = null;
			}
		 if(con!= null)          
            {
            try{con.close();}catch(Exception e){}
            con = null; 
            }
		}
	}
/////////////...............	
	
public Vector Get_Receipt_Payment_Bill_Details_caship(int Col_ID,int type_id,int debit_id,int acc_head_id,int acc_mod_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();	
		int Is_Receipts		= 0;		
			
		if(acc_mod_id == 3  && type_id==2)		// Genrel Bills paid
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.paid!=0 AND b.collection_id ="+Col_ID+" AND a.id="+acc_head_id);
		
		if(acc_mod_id == 3  && type_id==2 && acc_head_id==0)		// Genrel Bills paid
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.paid!=0 AND b.collection_id ="+Col_ID);
								
		if(acc_mod_id == 3  && type_id==11)		// Genrel Bills Discount
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.disc!=0 AND b.collection_id ="+Col_ID+" AND a.id="+acc_head_id);
		
		if(acc_mod_id == 3  && acc_head_id==2)		// Genrel Bills Discount
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.disc!=0 AND b.collection_id ="+Col_ID+" AND a.id="+debit_id);
		
		if(acc_mod_id == 3  && type_id==6 && debit_id==1)		// Genrel Bills due and Company bills
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f,acc_config_head g WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.debit_id=g.id AND   b.balance!=0 AND  b.collection_id ="+Col_ID+"    AND b.debit_id="+debit_id);
		
		if(acc_mod_id == 3  && type_id==6 && debit_id!=1)		// Genrel Bills due and Company bills
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f,acc_config_head g WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.debit_id=g.id AND   b.balance!=0 AND  b.collection_id ="+Col_ID+" AND a.id="+acc_head_id+"  AND b.debit_id="+debit_id);
		
		if(acc_mod_id == 3  && type_id==6 && acc_head_id==0)		// Genrel Bills due and Company bills
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f,acc_config_head g WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.debit_id=g.id AND   b.balance!=0 AND  b.collection_id ="+Col_ID+"   AND b.debit_id="+debit_id);
			
		if(acc_mod_id == 3  && type_id==8 && acc_head_id ==157)		// Genrel Bills Income
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.paid!=0 AND b.collection_id ="+Col_ID+" AND a.id="+debit_id);
		
		if(acc_mod_id == 3  && type_id==8 && acc_head_id !=157)		// Genrel Bills Income
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.balance!=0 AND b.collection_id ="+Col_ID+"  AND a.id="+debit_id+"  AND b.debit_id="+acc_head_id);
		
		if(acc_mod_id == 3  && type_id==8 && acc_head_id ==0)		// Genrel Bills Income
			pt = con.prepareStatement("SELECT  f.name,f.display_number,DATE_FORMAT(b.date,'%d-%m-%Y'),b.total,b.disc,b.pay,b.paid,b.balance,b.bill_display,a.id,b.id,d.rate,3,1 FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id  AND b.collection_id ="+Col_ID+" AND a.id="+debit_id);
		
		if(acc_mod_id == 2  && type_id==2)		// IP Bills paid
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d WHERE a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+" AND b.acc_head_id="+acc_head_id+" AND  c.paid !=0   GROUP BY c.id");
		
		if(acc_mod_id == 2  && acc_head_id==2)		// IP Bills paid
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d WHERE a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+" AND b.acc_head_id="+debit_id+" AND  c.disc !=0   GROUP BY c.id");
			
		if(acc_mod_id == 2  && type_id==2 && acc_head_id==0)		// IP Bills paid
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d WHERE a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.paid !=0   GROUP BY c.id");
						
		if(acc_mod_id == 2  && type_id==11 && acc_head_id !=2)		// IP Bills paid
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d WHERE a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.disc !=0 AND b.acc_head_id="+acc_head_id+"  GROUP BY c.id");
				
		if(acc_mod_id == 2  && type_id==6 && debit_id==1)		// IP Bills paid
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.balance !=0 AND c.debit_id="+debit_id);	

		if(acc_mod_id == 2  && type_id==6 && debit_id!=1)
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  b.acc_head_id="+acc_head_id+" AND c.balance !=0 AND c.debit_id="+debit_id);			
		
		if(acc_mod_id == 2  && type_id==6 && acc_head_id==0)
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.balance !=0 AND c.debit_id="+debit_id);
		
		if(acc_mod_id == 2  && type_id==8 && acc_head_id ==157)
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.paid !=0 AND a.id="+debit_id);
			
		if(acc_mod_id == 2  && type_id==8 && acc_head_id !=157 && acc_head_id !=2)
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"  AND  c.balance !=0 AND a.id="+debit_id+"  AND c.debit_id="+acc_head_id);	
	
		if(acc_mod_id == 2  && type_id==8 && acc_head_id ==0)
			pt = con.prepareStatement("SELECT d.name,d.display_number,DATE_FORMAT(c.date,'%d-%m-%Y'),c.total,c.disc,c.pay,c.paid,c.balance,c.bill_display,a.id,c.id,SUM(b.head_amt),3,1 FROM acc_config_head a,ser_ip_pat_bill_contents b,ip_bills c,rec_patient d,acc_config_head e WHERE c.debit_id=e.id and  a.id = b.acc_head_id AND d.id=c.pat_id AND c.bill_id = b.bill_id AND c.is_receipt = 1  AND b.amt != 0 AND c.collection_id = "+Col_ID+"   AND a.id="+debit_id);
			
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
			vec1.addElement(rs.getString(12));
			vec1.addElement(rs.getString(13));
			vec1.addElement(rs.getString(14));
			vec.addElement(vec1);
			}	
		return vec;
		}
	catch(Exception e)	
		{
		System.out.println("Error While Get_Receipt_Payment_Bill_Details : "+e);	
		return new Vector();			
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
/////////////...............
public void UpdateReconcillationEntry(Vector vec,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;	
	ResultSet rs            = null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
	
			int trans_id		=	Integer.parseInt(vec.elementAt(0).toString());
			String date_db  	=   vec.elementAt(1).toString(); 
				
			StringTokenizer stk = new StringTokenizer(date_db,"-");
            String d1  			= stk.nextToken();
            String m1  			= stk.nextToken();
            String y1  			= stk.nextToken();
            date_db    			= y1+"-"+m1+"-"+d1;
				
			pt = con.prepareStatement("update acc_trans set transfer_cheque=1 where id=?");
			pt.setInt(1,trans_id);
			pt.executeUpdate();
						              									                         
                
			pt = con.prepareStatement("insert into acc_trans_reconcile values(null,?,?,?,?,?)");
			pt.setInt(1,trans_id);
			pt.setString(2,date_db);
			pt.setDate(3,new java.sql.Date(System.currentTimeMillis()));
			pt.setTime(4,new java.sql.Time(System.currentTimeMillis()));
			pt.setInt(5,uid);		
			pt.execute();			
			con.commit();
		}
	catch(Exception e)
		{
		System.out.println("Error While Update Reconcillation Entry :"+e);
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
		
/////////////...............
		
public void BounceReconcillationEntry(int trans_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;	
	ResultSet rs            = null;
	ResultSet rs1            = null;
	ResultSet rs2            = null;
	ResultSet rs3            = null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		int voucher_type	= 0;

		pt = con.prepareStatement("update acc_trans set bounced_cheque=1 where id=?");
		pt.setInt(1,trans_id);
		pt.executeUpdate();
		
		pt = con.prepareStatement("SELECT b.headid,b.amt FROM acc_trans a,acc_trans_cr b  WHERE a.id=b.tid AND a.id=?");
		pt.setInt(1,trans_id);
		rs = pt.executeQuery();
        while(rs.next())
					{
				int cr_head_id 		= rs.getInt(1);
				double cr_amt		= rs.getDouble(2);	
								
				pt = con.prepareStatement("update acc_config_head set ldgr_total=ldgr_total+? where id=?");
				pt.setDouble(1,cr_amt);			
				pt.setInt(2,cr_head_id);			
				pt.executeUpdate();
					}
					
				pt = con.prepareStatement("SELECT b.headid,b.amt FROM acc_trans a,acc_trans_db b  WHERE a.id=b.tid AND a.id=?");
				pt.setInt(1,trans_id);
				rs1 = pt.executeQuery();
		  while(rs1.next())
					{
				int dr_head_id 		= rs1.getInt(1);
				double dr_amt		= rs1.getDouble(2);	
								
				pt = con.prepareStatement("update acc_config_head set ldgr_total=ldgr_total-? where id=?");
				pt.setDouble(1,dr_amt);			
				pt.setInt(2,dr_head_id);			
				pt.executeUpdate();
					}
					
			pt = con.prepareStatement("SELECT vrtype FROM acc_trans WHERE id=?");
			pt.setInt(1,trans_id);		
			rs2 = pt.executeQuery();
       		while(rs2.next())
					{
			voucher_type 		= rs2.getInt(1);
								
			if(voucher_type==11)
					{
					pt = con.prepareStatement("SELECT c.bill_id,c.bill_type,c.paid_amt,b.id FROM acc_trans a,cash_vouchers b,cash_voucher_details c WHERE a.voucher_id=b.id AND b.id=c.vr_id AND a.id=?");
					pt.setInt(1,trans_id);		
					rs3 = pt.executeQuery();
       		while(rs3.next())
					{
					int bill_id 		= rs3.getInt(1);
					int bill_type 		= rs3.getInt(2);
					double vchr_amt		= rs3.getDouble(3);
					int vr_id 			= rs3.getInt(4);	
						
			if(bill_type == 1)
				{
				pt=con.prepareStatement("Update acc_ph_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,vchr_amt);
				pt.setDouble(2,vchr_amt);
				pt.setInt(3,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 2)
				{
				pt=con.prepareStatement("Update acc_gn_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,vchr_amt);
				pt.setDouble(2,vchr_amt);
				pt.setInt(3,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 3)
				{
				pt=con.prepareStatement("Update acc_lab_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,vchr_amt);
				pt.setDouble(2,vchr_amt);
				pt.setInt(3,bill_id);
				pt.executeUpdate();
				}
			if(bill_type == 4)
				{
				pt=con.prepareStatement("Update acc_other_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ?,voucher_ID = ? where id=?");
				pt.setDouble(1,vchr_amt);
				pt.setDouble(2,vchr_amt);
				pt.setInt(3,vr_id);
				pt.setInt(4,bill_id);
				pt.executeUpdate();
				}	
			if(bill_type == 5)
				{
				pt=con.prepareStatement("Update acc_ass_supplier_bills set pending_amt = pending_amt +?,temp_amt = temp_amt - ? where id=?");
				pt.setDouble(1,vchr_amt);
				pt.setDouble(2,vchr_amt);
				pt.setInt(3,bill_id);
				pt.executeUpdate();
				}			
					}		
					}
						
					}
			con.commit();
			}
	catch(Exception e)
		{
		System.out.println("Error While Bounce Cheque Entry :"+e);
		con.rollback();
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
        if (rs2 != null)
            {
            try	 { rs2.close(); } catch (SQLException e) { ; }
            rs2 = null;
            }
            
           if (rs3 != null)
            {
            try	 { rs3.close(); } catch (SQLException e) { ; }
            rs3 = null;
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
/////////////...............
public HashMap BankCancelRegister(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;
	
		
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,a.transfer_cheque,a.is_cheque,a.bounced_cheque FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4 OR a.vrtype = 11) AND (b.headid = ? OR c.headid = ?) AND a.bounced_cheque = 1  ORDER BY a.user_date,a.vrtype");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
				trans_detail.addElement(rs.getString(13));
				trans_detail.addElement(rs.getString(14));
				trans_detail.addElement(rs.getString(15));
	
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
		
/////////////...............
	
public Vector get_patient_details_op(int head_id,String date1,String date2)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("SELECT a.name,a.display_number,b.gtype,b.gname1,b.gname2,Date_format(c.date,'%d/%m/%Y'),a.id FROM rec_patient a,rec_patient_details b,rec_bills c WHERE a.id=b.pat_id AND a.id=c.pat_id AND c.debit_id=? AND c.date BETWEEN ? AND ? group by a.id order by a.name");
		pt.setInt(1,head_id);
		pt.setString(2,date1);
		pt.setString(3,date2);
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
/////////////...............

public double get_con_tot(int pat_id,String date1,String date2,int debit_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT  SUM(total) FROM rec_bills WHERE debit_id=? AND pat_id=? AND DATE BETWEEN ? AND ?");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public double get_ph_tot(int pat_id,String date1,String date2,int debit_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT  SUM(total) FROM ph_bills WHERE debit_id=? AND pat_id=? AND DATE BETWEEN ? AND ?");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public double get_lab_tot(int pat_id,String date1,String date2,int debit_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT  SUM(total) FROM lab_bills WHERE debit_id=? AND pat_id=? AND DATE BETWEEN ? AND ?");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
public int get_new(int pat_id,String date1,String date2) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();
	int is_new = 0;

	pt = con.prepareStatement("SELECT isnew FROM rec_patient_opvisits WHERE pat_id=? AND DATE BETWEEN ? AND ? GROUP BY pat_id");
	pt.setInt(1,pat_id);
	pt.setString(2,date1);
	pt.setString(3,date2);
	rs = pt.executeQuery();
	if(rs.next())
	{
		is_new = rs.getInt(1);

	}

	rs.close();


	return is_new;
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
/////////////...............
public double get_pro_tot(int pat_id,String date1,String date2,int debit_id,int head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(d.rate) FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE b.pat_id=f.id and a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id AND b.debit_id=? AND f.id=? AND a.id=? AND b.date BETWEEN ? AND ? GROUP BY a.id");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setInt(3,head_id);
		pt.setString(4,date1);
		pt.setString(5,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public double get_oth_tot(int pat_id,String date1,String date2,int debit_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(d.rate) FROM acc_config_head a,cash_bills b,cash_bill_particular_details d,cash_config_head e,rec_patient f WHERE f.id=b.pat_id AND a.id = e.income_head AND b.id = d.bill_id AND d.group_id = e.id  AND b.debit_id=? AND f.id=? AND b.date BETWEEN ? AND ? AND a.id IN(75,80,89,77)");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public Vector get_patient_details_ip(int head_id,String date1,String date2)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec = new Vector();
		
		pt = con.prepareStatement("SELECT d.name,e.gname1,e.gname2,b.display,d.display_number,b.id,d.id,a.bill_id FROM ip_bills a,ip_visit b,rec_patient_opvisits c,rec_patient d,rec_patient_details e WHERE a.ip_id=b.id AND b.opvisit_id=c.id AND c.pat_id=d.id AND d.id=e.pat_id  AND a.date BETWEEN ? AND ? AND a.debit_id=?");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,head_id);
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
/////////////...............
public double get_pro_tot_ip(int bill_id,int ip_id,int head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(a.amt) FROM ser_ip_pat_bill_contents a,ip_bills b WHERE a.bill_id=b.bill_id AND b.ip_id=? AND a.bill_id=? AND acc_head_id=?");
		pt.setInt(1,ip_id);
		pt.setInt(2,bill_id);
		pt.setInt(3,head_id);

	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public double get_pro_name_tot_ip(int bill_id,int ip_id,String proc_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(a.amt) FROM ser_ip_pat_bill_contents a,ip_bills b WHERE a.bill_id=b.bill_id AND b.ip_id=? AND a.bill_id=? AND particulars=?");
		pt.setInt(1,ip_id);
		pt.setInt(2,bill_id);
		pt.setString(3,proc_name);	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
/////////////...............
public double get_proc_tot(int pat_id,String date1,String date2,int debit_id,int head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(b.rate) FROM cash_bills a,cash_bill_particular_details b WHERE a.id=b.bill_id AND a.debit_id=? AND a.pat_id=? AND a.date BETWEEN ? AND ? AND b.particular_id=?");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
		pt.setInt(5,head_id);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
public double get_cert_tot(int pat_id,String date1,String date2,int debit_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(b.rate) FROM cash_bills a,cash_bill_particular_details b WHERE a.id=b.bill_id AND a.debit_id=? AND a.pat_id=? AND a.date BETWEEN ? AND ? AND b.particular_id IN(533,548,555,560)");
		pt.setInt(1,debit_id);
		pt.setInt(2,pat_id);
		pt.setString(3,date1);
		pt.setString(4,date2);
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
	public double get_ip_bed_tot(int ip_id,int group_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(d.rate) FROM ip_bills a,ser_procedure_group b,ser_procedures c,ser_pat_stan_proc d WHERE b.group_id=c.group_id AND c.proc_id=d.proc_id AND a.ip_id=d.ipkey AND a.ip_id=? AND b.group_id=?");
		pt.setInt(1,ip_id);
		pt.setInt(2,group_id);
	
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
public double get_ip_proc_tot(int ip_id,int head_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(d.rate) FROM ip_bills a,ser_procedure_group b,ser_procedures c,ser_pat_stan_proc d,acc_config_head e WHERE b.group_id=c.group_id AND c.proc_id=d.proc_id AND a.ip_id=d.ipkey AND b.income_head=a.id AND a.ip_id=? AND e.id=?");
		pt.setInt(1,ip_id);
		pt.setInt(2,head_id);
	
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
public double get_ip_proc(int ip_id,int proc_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		double total	= 0;
		pt = con.prepareStatement("SELECT SUM(c.rate) FROM ip_bills a,ser_procedures b,ser_pat_stan_proc c WHERE  b.proc_id=c.proc_id AND a.ip_id=c.ipkey AND a.ip_id=? AND c.proc_id=?");
		pt.setInt(1,ip_id);
		pt.setInt(2,proc_id);
	
	
		rs = pt.executeQuery();
		if(rs.next())
			total	= rs.getDouble(1);

      	return total;
    	}
    catch (Exception e)
    	{
		System.out.println("getAccountTotal"+e);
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
//////////////////......................
public String get_month_name(int id) throws Exception
		{
	Connection con 			= null;
	PreparedStatement pt	= null;
	ResultSet rs			= null;
	try{
	
	con						= util.DBConnectionManager.getConnectionFromPool();

	 pt = con.prepareStatement("select name from admin_months where id = ?");
	pt.setInt(1,id);
	 rs = pt.executeQuery();
	if(rs.next())

		return 	rs.getString(1);

	else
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
///////////////...................
public void update_acc_tables()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();


				pt = con.prepareStatement("SELECT id FROM acc_trans WHERE vrtype !=7");
				rs = pt.executeQuery();
				while(rs.next())
					{
					int trans_id	= rs.getInt(1);
					

					pt=con.prepareStatement("delete  from acc_trans where id=?");
					pt.setInt(1,trans_id);
					pt.executeUpdate();
					
					pt=con.prepareStatement("delete  from acc_trans_details where trans_id=?");
					pt.setInt(1,trans_id);
					pt.executeUpdate();
					
					pt=con.prepareStatement("delete  from acc_trans_cr where tid=?");
					pt.setInt(1,trans_id);
					pt.executeUpdate();
					
					pt=con.prepareStatement("delete  from acc_trans_db where tid=?");
					pt.setInt(1,trans_id);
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
////////////.................
public Vector get_bank_head()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("select id,name from acc_config_head where type_id=3 ");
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
////////////.................	
public HashMap get_journal_new(String date1,String date2,int org_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		
		int trans_id	= 0;
		int count 		= 0;
	
		
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE  a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.is_request_cancel=0 AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ?  AND a.bounced_cheque = 0 AND a.vrtype=5 ORDER BY a.user_date");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				//trans_detail.addElement(rs.getString(12));
				
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////NEW Transaction Screen Entry ////////////
public String get_head_name()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		String head_name="";
 		pt=con.prepareStatement("SELECT NAME FROM acc_config_head WHERE is_group=0 AND is_active=1");		
		rs=pt.executeQuery();
		while(rs.next())
		
			head_name	+= rs.getString(1)+",";
		
			
		return head_name;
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
//////////////////////////////////////////////////////////////////
public Vector get_payment_type()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT id,NAME FROM acc_config_payment_type WHERE is_active=1");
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
/////////////////////////////////////////////////////////////////			
///////////////////////////////////////////////////////END OF FUNCTION////////////////////////////////////////////////////////////////////////////
public void insert_reference_temp_details(String Temp_Arr)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	CallableStatement cs	= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		cs = con.prepareCall("{CALL Temp_Ref_Details(?)}");
		cs.setString(1,Temp_Arr);
    	cs.execute();
		
		con.commit();
		}
	catch(Exception e)
		{
		System.out.println("Error While Ref Entry : "+e);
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
			
		if (cs != null)
			{
	  		try	 { cs.close(); } catch (SQLException e) { ; }
	  		cs = null;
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
/////////////..............
public synchronized String InsertVoucherEntry(String Vr_Array)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	CallableStatement cs	= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		String Vr_No		= "";
		
		cs = con.prepareCall("{CALL Make_Voucher_Entry(?,?,?)}");
		cs.setString(1,Vr_Array);
		cs.registerOutParameter(2,java.sql.Types.VARCHAR);
		cs.registerOutParameter(3,java.sql.Types.INTEGER);
    	cs.execute();

		Vr_No				= cs.getString(2)+"<$>"+cs.getInt(3);

		con.commit();
		
		return Vr_No;
		}
	catch(Exception e)
		{
		System.out.println("Error While Voucher Entry : "+e);
		con.rollback();
		return "0";
		}
	finally
		{
		if (rs != null)
			{
	  		try	 { rs.close(); } catch (SQLException e) { ; }
	  		rs = null;
			}
			
		if (cs != null)
			{
	  		try	 { cs.close(); } catch (SQLException e) { ; }
	  		cs = null;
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
/////////////..............//////////////////////////////////////////
public synchronized String InsertRequestEntry(String Req_Array)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	CallableStatement cs	= null;

	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		String Vr_No		= "0";
		
		cs = con.prepareCall("{CALL Make_Request_Entry(?,?)}");
		cs.setString(1,Req_Array);
		cs.registerOutParameter(2,java.sql.Types.VARCHAR);
    	cs.execute();

		Vr_No				= cs.getString(2);

		con.commit();
		
		return Vr_No;
		}
	catch(Exception e)
		{
		System.out.println("Error While Request Entry : "+e);
		con.rollback();
		return "0";
		}
	finally
		{
		if (rs != null)
			{
	  		try	 { rs.close(); } catch (SQLException e) { ; }
	  		rs = null;
			}
			
		if (cs != null)
			{
	  		try	 { cs.close(); } catch (SQLException e) { ; }
	  		cs = null;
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
///////////////////////////// ////////////////////////////////////////////////////
public Vector get_maj_types()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT id,NAME FROM acc_config_maj_types ORDER BY order_id");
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

//////////////////////////////////////////////////////////////////////////////////
public Vector getval(int type_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT id,NAME,opn_dr,opn_cr FROM acc_config_head WHERE type_id=?");
		pt.setInt(1,type_id);
	
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
			sub.addElement(rs.getString(2));
			sub.addElement(rs.getString(3));
			sub.addElement(rs.getString(4));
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


//////////////////////////////////////////////////////////////////////////////////
public Vector getvalues()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT id,NAME FROM acc_config_maj_types ORDER BY order_id");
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

////////////////////////////////////////////////////////////////////////////////////

/////////////////..................
public Vector getcashBankName(String Query_String)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		Vector vec			= new Vector();

		pt = con.prepareStatement("SELECT NAME FROM acc_config_head WHERE type_id in(2,3) AND NAME LIKE '%"+Query_String+"%'");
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
////////////////...........
//////////////..........
public HashMap BankRequestSanction(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;	
		//pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? and a.col_id=0 and f.type_id = 3 and a.vrtype = 1 and a.vrtype = 4 and a.trans_cheque = 0 order by a.user_date");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id AND b.tid LEFT JOIN acc_trans_cr c ON  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND f.type_id = 3 AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,b.headid,c.headid  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (f.type_id = 3 OR f.type_id = 2) AND (a.vrtype = 1 OR a.vrtype = 4) AND (c.headid = ? OR c.headid = ?) AND a.is_request = 1 and a.sanction_request = 0 and a.is_request_cancel = 0 ORDER BY a.user_date,a.vrtype");
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,b.headid,c.headid  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (f.type_id = 3 OR f.type_id = 2) AND (a.vrtype = 1 OR a.vrtype = 4) AND (c.headid = ? OR c.headid = ?) AND a.is_request = 1 and a.sanction_request = 0 and a.is_request_cancel = 0 ORDER BY a.vrno DESC");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);
	

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
						
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
				trans_detail.addElement(rs.getString(1));
				trans_detail.addElement(rs.getString(13));
				trans_detail.addElement(rs.getString(14));
				
	
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
			db_details.addElement(rs.getString(5));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////////..........
/////////////////////......................
public int IsSanctionEntry(String trans_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		int is_enterd		= 0;
		pt = con.prepareStatement("select id from acc_trans_sanction where trans_id = ?");
		pt.setInt(1,Integer.parseInt(trans_id));
		rs = pt.executeQuery();
		if(rs.next())
			is_enterd		= rs.getInt(1);
			
		return is_enterd;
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
////////......
////////......
public int IsRequestConfirm(String trans_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		int is_confirm		= 0;
		pt = con.prepareStatement("select is_request_confirm from acc_trans where id = ?");
		pt.setInt(1,Integer.parseInt(trans_id));
		rs = pt.executeQuery();
		if(rs.next())
			is_confirm		= rs.getInt(1);
			
		return is_confirm;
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
/////////////////////......................
///////////////////////...................	
public String CheckHeadName(String head)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
	    String headname		= "";
	    
	    pt = con.prepareStatement("select name from acc_config_head where name=?");
		pt.setString(1,head);
		rs = pt.executeQuery();
		if(rs.next())
			headname		= rs.getString(1);
  
	    return headname;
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
//////////////////////.....................
public String UpdateRequestEntry(String creditamt,Vector sub,String credit,String narration,int trans_id,int old_db_id,int old_cr_id,String old_dep_amt,String old_cre_amt,String date)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
	    
	    int new_cr_id		= getBankId(credit.trim());
//System.out.println("subjectsan"+sub);
	    for(int i=0;i<sub.size();i++)
	    {
		    Vector sub1 		=(Vector)sub.elementAt(i);
		    String debit	 	=sub1.elementAt(0).toString();
		    int new_db_id		=getBankId(debit.trim());
		    String debit_amt	=sub1.elementAt(1).toString();
		    String db_id		=sub1.elementAt(2).toString();
		    
			pt = con.prepareStatement("update acc_trans_db set headid = ?,part = ?,amt = ? where tid = ? and id=?");
			pt.setInt(1,new_db_id);
			pt.setString(2,debit.trim());
			pt.setDouble(3,Double.parseDouble(debit_amt));
			pt.setInt(4,trans_id);
			pt.setInt(5,Integer.parseInt(db_id));
			pt.executeUpdate();
	    }
	    
		double tds_amt=0;
	    
	    pt=con.prepareStatement("select amt from acc_trans_cr where tid=? and headid=475");
		pt.setInt(1,trans_id);
		rs = pt.executeQuery();
		if(rs.next())
			tds_amt=rs.getDouble(1);
	    
		pt = con.prepareStatement("update acc_trans_cr set headid = ?,part = ?,amt = ? where tid = ? and headid!=475");
		pt.setInt(1,new_cr_id);
		pt.setString(2,credit.trim());
		pt.setDouble(3,Double.parseDouble(creditamt)-(tds_amt));
		pt.setInt(4,trans_id);
		pt.executeUpdate();
		
		pt = con.prepareStatement("update acc_trans set vpat = ?,vamt = ?,enter_date = ?,user_date = ? where id = ?");
		pt.setString(1,narration);
		pt.setDouble(2,Double.parseDouble(creditamt));
		pt.setString(3,date);
		pt.setString(4,date);
		pt.setInt(5,trans_id);
		pt.executeUpdate();

	    con.commit();
	    return "Updation Successful";
    	}
    catch(Exception e)
    	{
		con.rollback();
		System.out.println("ERROR WHILE UPDATE REQUEST SANCTION : "+e);
		return "Updation Not Successful";    		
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
/////////////////////.....................
public String ConfirmPayment(Vector sub,String credit,int trans_id,String creditamt,String uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

	    
	    int new_cr_id		= getBankId(credit.trim());

		pt= con.prepareStatement("Update acc_trans set is_request_confirm=1,confirm_uid=? where id=?");
		pt.setInt(1,Integer.parseInt(uid));
		pt.setInt(2,trans_id);
		pt.executeUpdate();
		
		for(int i=0;i<sub.size();i++)
			{
			Vector sub1 =(Vector)sub.elementAt(i);
			String debit 	= sub1.elementAt(0).toString();
			String debit_amt= sub1.elementAt(1).toString();
			String db_id	= sub1.elementAt(2).toString();
			int new_db_id	= getBankId(debit.trim());
			pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total +  ? where id = ? ");
			pt.setDouble(1,Double.parseDouble(debit_amt));
			pt.setInt(2,new_db_id);
			pt.executeUpdate();
			}
					
		pt = con.prepareStatement("update acc_config_head set ldgr_total = ldgr_total -  ? where id = ? ");
		pt.setDouble(1,Double.parseDouble(creditamt));
		pt.setInt(2,new_cr_id);
		pt.executeUpdate();
		
	    con.commit();

	    return "Confirm Successful";
    	}
    catch(Exception e)
    	{
		con.rollback();
		System.out.println("ERROR WHILE CONFIRM REQUEST SANCTION : "+e);
		return "Confirm Not Successful";    		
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
/////.................
public String InsertSanctionEntry(int trans_id,String debit_amt,String date_req,String narration,int uid,Vector sub,String memoNo)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		StringTokenizer stk = new StringTokenizer(date_req,"/");
		String date			= stk.nextToken();
		String month		= stk.nextToken();
		String year			= stk.nextToken();
		String req_date		= year+"/"+month+"/"+date;

		pt = con.prepareStatement("insert into acc_trans_sanction values(null,?,?,?,?,?,?,?,?,0,0,0,0)");
		pt.setInt(1,trans_id);
		pt.setString(2,req_date);
		pt.setDouble(3,Double.parseDouble(debit_amt));
		pt.setString(4,narration);
		pt.setInt(5,uid);
		pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
		pt.setString(8,memoNo);
		pt.execute();

		int sanction_id		= 0;
		pt = con.prepareStatement("select max(id) from acc_trans_sanction");
		rs = pt.executeQuery();
		if(rs.next())
			sanction_id		= rs.getInt(1);
		
		if(!sub.isEmpty())
			{
			for(int i=0;i<sub.size();i++)
				{
				Vector sub1		= (Vector)sub.elementAt(i);
			
				String billno	= sub1.elementAt(0).toString();	
				String billdate	= sub1.elementAt(1).toString();
				
				StringTokenizer stk1= new StringTokenizer(billdate,"/");
				String date1		= stk1.nextToken();
				String month1		= stk1.nextToken();
				String year1		= stk1.nextToken();
				String bill_date	= year1+"/"+month1+"/"+date1;
				
				String head		= sub1.elementAt(2).toString();
				double amount	= Double.parseDouble(sub1.elementAt(3).toString());
			
				pt = con.prepareStatement("insert into acc_trans_sanction_details values(null,?,?,?,?,?)");
				pt.setInt(1,sanction_id);
				pt.setString(2,billno);
				pt.setString(3,bill_date);
				pt.setString(4,head);
				pt.setDouble(5,amount);
				pt.execute();
				}
			}
		con.commit();

		return "Sanction Entry Successful";
		}
	catch(Exception e)
    	{
		con.rollback();
		System.out.println("ERROR WHILE INSERT SANCTION DETAILS : "+e);
		return "Sanction Entry Not Successful";    		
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
//////............
public String InsertSanctionEntryForPriview(int trans_id,String debit_amt,String date_req,String narration,int uid,Vector sub,String memoNo)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		StringTokenizer stk = new StringTokenizer(date_req,"/");
		String date			= stk.nextToken();
		String month		= stk.nextToken();
		String year			= stk.nextToken();
		String req_date		= year+"/"+month+"/"+date;

		pt = con.prepareStatement("insert into acc_trans_sanction_preview values(null,?,?,?,?,?,?,?,?,0,0,0,0)");
		pt.setInt(1,trans_id);
		pt.setString(2,req_date);
		pt.setDouble(3,Double.parseDouble(debit_amt));
		pt.setString(4,narration);
		pt.setInt(5,uid);
		pt.setDate(6,new java.sql.Date(System.currentTimeMillis()));
		pt.setTime(7,new java.sql.Time(System.currentTimeMillis()));
		pt.setString(8,memoNo);
		pt.execute();

		int sanction_id		= 0;
		pt = con.prepareStatement("select max(id) from acc_trans_sanction_preview");
		rs = pt.executeQuery();
		if(rs.next())
			sanction_id		= rs.getInt(1);
		
		if(!sub.isEmpty())
			{
			for(int i=0;i<sub.size();i++)
				{
				Vector sub1		= (Vector)sub.elementAt(i);
			
				String billno	= sub1.elementAt(0).toString();	
				String billdate	= sub1.elementAt(1).toString();
				
				StringTokenizer stk1= new StringTokenizer(billdate,"/");
				String date1		= stk1.nextToken();
				String month1		= stk1.nextToken();
				String year1		= stk1.nextToken();
				String bill_date	= year1+"/"+month1+"/"+date1;
				
				String head		= sub1.elementAt(2).toString();
				double amount	= Double.parseDouble(sub1.elementAt(3).toString());
			
				pt = con.prepareStatement("insert into acc_trans_sanction_details_preview values(null,?,?,?,?,?)");
				pt.setInt(1,sanction_id);
				pt.setString(2,billno);
				pt.setString(3,bill_date);
				pt.setString(4,head);
				pt.setDouble(5,amount);
				pt.execute();
				}
			}
		con.commit();

		return "Sanction Entry Successful";
		}
	catch(Exception e)
    	{
		con.rollback();
		System.out.println("ERROR WHILE INSERT SANCTION DETAILS : "+e);
		return "Sanction Entry Not Successful";    		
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
/////////////////////......................
public String insBankDetails(int trans_id,String chequeno,String chequedate,String bankname,int PayType)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
	{
	con						= util.DBConnectionManager.getConnectionFromPool();
	
		double amt=0;
	int trans_type=0;
	int vrtype=0;

	
	pt=con.prepareStatement("select vrtype,vamt from acc_trans where id=?");
		pt.setInt(1,trans_id);
	rs = pt.executeQuery();
	if(rs.next())
		{
			vrtype=rs.getInt(1);
			amt		=rs.getDouble(2);
		}
		
		if(vrtype==1)
			trans_type=1;
			
	pt = con.prepareStatement("Select * from acc_trans_bank_detail where trans_id=?");
	pt.setInt(1,trans_id);
	rs = pt.executeQuery();
	if(!rs.next())
		{
		pt=con.prepareStatement("insert into acc_trans_bank_detail values(null,?,?,?,?,?,0,?,?,0)");
		pt.setInt(1,trans_id);
		pt.setInt(2,PayType);
		pt.setInt(3,getBankId(bankname.trim()));
		pt.setString(4,chequeno);
		pt.setString(5,chequedate);
		pt.setInt(6,trans_type);
		pt.setDouble(7,amt);
		pt.execute();
		}		
	else
		{
		pt=con.prepareStatement("Update acc_trans_bank_detail set number=?,valid_date=?,bank_id=?,payment_type=? where trans_id=?");
		pt.setString(1,chequeno);
		pt.setString(2,chequedate);
		pt.setInt(1,getBankId(bankname.trim()));
		pt.setInt(4,PayType);
		pt.setInt(5,trans_id);
		pt.executeUpdate();
		}
		
	pt=con.prepareStatement("Update acc_trans_cr set headid = ?,part = ? where tid=?");
	pt.setInt(1,getBankId(bankname.trim()));
	pt.setString(2,bankname);
	pt.setInt(3,trans_id);
	pt.executeUpdate();
	con.commit();
	
	return "Bank Entry Successful";
	}
	catch(Exception e)
		{
		con.rollback();
		System.out.println("ERROR WHILE INSERT BANK DETAILS : "+e);
		return "Bank Entry Not Successful";    		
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
////////////////..................
public void UpdateRequestSanctionEntry(Vector vec,int uid)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;	
	ResultSet rs            = null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		for(int i=0;i<vec.size();i++)
			{
			pt = con.prepareStatement("update acc_trans set sanction_request = 1 where id = ?");
			pt.setInt(1,Integer.parseInt(vec.elementAt(i).toString()));
			pt.executeUpdate();
			}
		con.commit();
		}
	catch(Exception e)
		{
		System.out.println("Error While Update Request Sanction Entry :"+e);
		con.rollback();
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
////////////////..................		
public void CancelRequestEntry(int trans_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt	= null;	
	ResultSet rs            = null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		pt = con.prepareStatement("update acc_trans set is_request_cancel=1 where id=?");
		pt.setInt(1,trans_id);
		pt.executeUpdate();
		con.commit();
		}
	catch(Exception e)
		{
		System.out.println("Error While Cancel Request Entry :"+e);
		con.rollback();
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
//////////////.............
public int GetPayTypeID(String PayType)throws Exception
    {
    Connection con 	    = null;
    PreparedStatement pt    = null;
    ResultSet rs	    = null;
    try
        {
        con	            = util.DBConnectionManager.getConnectionFromPool();
        int PayID           = 0;
        
        pt=con.prepareStatement("SELECT IFNULL(id,0) FROM acc_trans_pay_type WHERE NAME = '"+PayType.trim()+"'");
        rs = pt.executeQuery();
        if(rs.next())
            PayID           =rs.getInt(1);
        
        return PayID;
        }
    catch(Exception e)
        {
        System.out.println("GetPayTypeID : "+e);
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
////////////////................
public Vector getBankDetails(int trans_id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
	{
	con						= util.DBConnectionManager.getConnectionFromPool();
	Vector vec = new Vector();
	pt = con.prepareStatement("SELECT a.number,a.valid_date,b.name,a.payment_type FROM acc_trans_bank_detail a,acc_config_head b  WHERE a.bank_id=b.id AND a.trans_id=?;");
	pt.setInt(1,trans_id);
	rs=pt.executeQuery();
	if(rs.next())
		{
		vec.addElement(rs.getString(1));	
		vec.addElement(rs.getString(2));
		vec.addElement(rs.getString(3));
		vec.addElement(rs.getString(4));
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
//////////////.............
public Vector GetPaymentType()throws Exception
{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
	{
		con						= util.DBConnectionManager.getConnectionFromPool();
	
		Vector vec = new Vector();
		pt = con.prepareStatement("SELECT id,name FROM acc_config_payment_type  WHERE is_active=1 and type=2");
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
////////////.............
public Vector GetRequestDetailsForPreview(int trans_id)throws Exception
    {
    Connection con 			= null;
    PreparedStatement pt 	= null;
    ResultSet rs			= null;
    ResultSet rs1			= null;
    try
        {
        con						= util.DBConnectionManager.getConnectionFromPool();
        Vector vec				= new Vector();
        int sanction_id         = 0;
        pt = con.prepareStatement("SELECT a.id,c.code,b.vrno,DATE_FORMAT(a.request_date,'%d-%m-%Y'),a.narration,DATE_FORMAT(a.`request_date`,'%M/%Y') FROM acc_trans_sanction_preview a,acc_trans b,acc_config_vrtypes c WHERE a.trans_id = b.id AND b.vrtype = c.vid AND a.trans_id = ?");
        pt.setInt(1,trans_id);
        rs1 = pt.executeQuery();
        if(rs1.next())
            {
            sanction_id         = rs1.getInt(1);
            vec.addElement(rs1.getString(2)+" "+rs1.getString(3));
            vec.addElement(rs1.getString(4));
            vec.addElement(rs1.getString(5));
            
            Vector sub          = new Vector();
            pt = con.prepareStatement("SELECT billno,DATE_FORMAT(billdate,'%d-%m-%Y'),head,amount FROM acc_trans_sanction_details_preview WHERE sanction_id = ?");
            pt.setInt(1,sanction_id);
            rs = pt.executeQuery();
            while(rs.next())
                {
                Vector sub1     = new Vector();
                sub1.addElement(rs.getString(1));
                sub1.addElement(rs.getString(2));
                sub1.addElement(rs.getString(3));
                sub1.addElement(rs.getString(4));
                sub.addElement(sub1);
                }
            vec.addElement(sub);
            vec.addElement(rs1.getString(6)); ///....4
            
            String payee_name ="";
            pt = con.prepareStatement("SELECT payee_name FROM acc_payee_details WHERE trans_id = ?");
            pt.setInt(1,trans_id);
            rs = pt.executeQuery(); 
            if(rs.next())
                payee_name = rs.getString(1);
            
            vec.addElement(payee_name); ///....5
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
///...........
public String print(double amt)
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
       
        s   += "Only";

        return s;
        }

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
                s   = "Eleven ";
                else if(balc == 12)
                    s   = "Twelve ";
                else if(balc == 13)
                    s   = "Thirteen ";
                else if(balc == 14)
                    s   = "Fourteen ";
                else if(balc == 15)
                    s   = "Fifteen ";
                else if(balc == 16)
                    s   = "Sixteen ";
                else if(balc == 17)
                    s   = "Seventeen ";
                else if(balc == 18)
                    s   = "Eighteen ";
                else if(balc == 19)
                    s   = "Nineteen ";
                balc    = 0;
                }
            else if(balc >= 10)
                {
                int balc_temp   = balc/10;
                balc            = balc%10;

                if(balc_temp == 1)
                    s   = "Ten";
                else if(balc_temp == 2)
                    s   = "Twenty";
                else if(balc_temp == 3)
                    s   = "Thirty";
                else if(balc_temp == 4)
                    s   = "Fourty";
                else if(balc_temp == 5)
                    s   = "Fifty";
                else if(balc_temp == 6)
                    s   = "Sixty";
                else if(balc_temp == 7)
                    s   = "Seventy";
                else if(balc_temp == 8)
                    s   = "Eighty";
                else if(balc_temp == 9)
                    s   = "Ninety";

                if(balc == 0)
                    s   += " ";
                }
            else
                {
                if(balc == 1)
                    s   += "One ";
                else if(balc == 2)
                    s   += "Two ";
                else if(balc == 3)
                    s   += "Three ";
                else if(balc == 4)
                    s   += "Four ";
                else if(balc == 5)
                    s   += "Five ";
                else if(balc == 6)
                    s   += "Six ";
                else if(balc == 7)
                    s   += "Seven ";
                else if(balc == 8)
                    s   += "Eight ";
                else if(balc == 9)
                    s   += "Nine ";
                balc    = 0;
                }
            }
        return s;
        }
////...............
////////////............
public Vector getAccountHeads(String start)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT a.name FROM acc_config_head a,acc_config_maj_types b WHERE  a.is_group = 0  AND a.org_id = 1 AND a.type_id=b.id AND a.type_id != 12 AND a.name LIKE ? ORDER BY a.name");
		pt.setString(1,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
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
////////////...........
public Vector getBankNameAndCash(String start)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT NAME FROM acc_config_head WHERE ( type_id = 3 OR type_id = 2 )AND NAME LIKE ?");
		pt.setString(1,start+"%");
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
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
////////////............
public HashMap RequestRegister(String date1,String date2,int org_id,String bank_name)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();
		
		HashMap major 	= new HashMap();
		int bank_id		= getBankId(bank_name.trim());		
		int trans_id	= 0;
		int count 		= 0;
	
		//pt = con.prepareStatement("select a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,date_format(a.user_date,'%d/%m/%Y') from acc_trans a left outer join acc_trans_db b on a.id and b.tid left outer join acc_trans_cr c on  b.tid = c.tid, acc_config_vrtypes d,acc_config_head e,acc_config_head f where a.id = b.tid and a.vrtype=d.vid and b.headid=e.id and c.headid=f.id and a.user_date between ? and ? and f.org_id = ? and e.org_id = ? and a.col_id=0 and f.type_id = 3 and a.vrtype = 1 and a.vrtype = 4 and a.trans_cheque = 0 order by a.user_date");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id AND b.tid LEFT JOIN acc_trans_cr c ON  b.tid = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND f.type_id = 3 AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 0 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 AND a.transfer_cheque = 1 ORDER BY a.user_date,a.vrtype");
		//pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,a.transfer_cheque  FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 3) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_cheque = 1 ORDER BY a.user_date,a.vrtype");
		pt = con.prepareStatement("SELECT a.id,d.code,a.vrno,a.vpat,b.id,e.name,b.amt,c.id,f.name,c.amt,DATE_FORMAT(a.user_date,'%d/%m/%Y'),a.vrtype,a.sanction_request,a.is_request_cancel FROM (acc_trans a LEFT JOIN acc_trans_db b ON a.id = b.tid LEFT JOIN acc_trans_cr c ON  a.id = c.tid),acc_config_vrtypes d,acc_config_head e,acc_config_head f WHERE a.id = b.tid AND a.vrtype=d.vid AND b.headid=e.id AND c.headid=f.id AND a.user_date BETWEEN ? AND ? AND f.org_id = ? AND e.org_id = ? AND a.col_id=0 AND (e.type_id = 3 OR f.type_id = 2) AND (a.vrtype = 1 OR a.vrtype = 4) AND (b.headid = ? OR c.headid = ?) AND a.is_request = 1 ORDER BY a.user_date,a.vrtype");
		pt.setString(1,date1);
		pt.setString(2,date2);
		pt.setInt(3,org_id);
		pt.setInt(4,org_id);
		pt.setInt(5,bank_id);
		pt.setInt(6,bank_id);
		rs = pt.executeQuery();
		while(rs.next())
			{
			int temp_trans 	= rs.getInt(1);

			if(trans_id != temp_trans)
				{
				trans_id 	= temp_trans;
		
				Vector maj_vec = new Vector();
				Vector trans_detail = new Vector();
				trans_detail.addElement(rs.getString(11));
				trans_detail.addElement(rs.getString(2)+" "+rs.getString(3));
				trans_detail.addElement(rs.getString(4));
				trans_detail.addElement(rs.getString(12));
				trans_detail.addElement(rs.getString(13));
				trans_detail.addElement(rs.getString(14));
	
				Hashtable db_hash = new Hashtable();
				Hashtable cr_hash = new Hashtable();
		
				maj_vec.addElement(trans_detail);
				maj_vec.addElement(db_hash);
				maj_vec.addElement(cr_hash);
				maj_vec.addElement(count+"");
	
				major.put(""+trans_id,maj_vec);
				count++;
				}

			Vector maj_vec 		=  (Vector)major.get(""+trans_id);
	
			Hashtable db_hash	= (Hashtable)maj_vec.elementAt(1);
			Hashtable cr_hash	= (Hashtable)maj_vec.elementAt(2);
	
			Vector db_details 	= new Vector();
			db_details.addElement(rs.getString(6));
			db_details.addElement(rs.getString(7));
	
			Vector cr_details 	= new Vector();
			cr_details.addElement(rs.getString(9));
			cr_details.addElement(rs.getString(10));
	
			db_hash.put(rs.getString(5),db_details);
			cr_hash.put(rs.getString(8),cr_details);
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
//////////////.............
public double get_diff_amount()throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con						= util.DBConnectionManager.getConnectionFromPool();
		double amount=0;
		pt=con.prepareStatement("SELECT SUM(opn_dr-opn_cr) FROM acc_config_head WHERE is_active=1");
		rs=pt.executeQuery();
		if(rs.next())
		amount=rs.getDouble(1);
		
		return amount;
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
///////////////////////////////////////

public Vector sanctionHead(int tid) throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs			= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		
		Vector vec	= new Vector();
		pt = con.prepareStatement("SELECT c.name,b.amt FROM `acc_trans` a,`acc_trans_db` b,acc_config_head c WHERE a.id=b.tid AND b.headid=c.id AND a.id=?");
		pt.setInt(1,tid);
		rs = pt.executeQuery();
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
//////////////////
//////////////////
/////////////////////////

public Vector getreceiptdetails(String date1,String date2)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT a.dname,a.amount,a.ddate,b.name,a.aadhar,a.id FROM `acc_donation` a ,`acc_config_payment_type` b WHERE a.pay_type=b.id AND DATE BETWEEN ? AND ? ");
		pt.setString(1,date1);
		pt.setString(2,date2);
		rs = pt.executeQuery();
		while(rs.next())
			{
			Vector vec1=new Vector();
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
////////////////////////////////	
public Vector getpayment(int id)throws Exception
	{
	Connection con 			= null;
	PreparedStatement pt 	= null;
	ResultSet rs	    	= null;
	try
		{
		con					= util.DBConnectionManager.getConnectionFromPool();

		Vector vec 			= new Vector();
		pt = con.prepareStatement("SELECT a.name FROM `acc_config_payment_type` a, `acc_donation` b WHERE a.id=b.`pay_type` and b.id=? GROUP BY a.name");
		pt.setInt(1,id);
		rs = pt.executeQuery();

		while(rs.next())
			{
			Vector sub = new Vector();
			sub.addElement(rs.getString(1));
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
///////////////////////////////////////////////////////END OF FUNCTION///////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
}/// End of Class