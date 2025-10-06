package model;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.naming.InitialContext;
import javax.sql.DataSource;
public class Admin implements Serializable {
	private String admName;
	private String password;
	private String exp;

	public Admin() {
		super();
	}

	public String getAdmName() {
		return admName;
	}

	public void setAdmName(String admName) {
		this.admName = admName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getExp() {
		return exp;
	}

	public void setExp(String exp) {
		this.exp = exp;
	}

	public static Admin login(String admName,String password)throws IdealException {
		InitialContext ic=null;
		DataSource ds=null;
		Connection con=null;
		PreparedStatement pst=null;
		ResultSet rs=null;

		Admin ad=null;
		String sql="";

		try {
			ic=new InitialContext();
			ds=(DataSource)ic.lookup("java:comp/env/mariadb");
			con=ds.getConnection();
			sql="SELECT adm_name,password,exp FROM admin WHERE adm_name = ?";
			pst=con.prepareStatement(sql);
			pst.setString(1, admName);
			rs=pst.executeQuery();

			if(rs.next()) {
				String dbPassword = rs.getString("password");

				if (dbPassword.equals(password)) {
					ad=new Admin();
					ad.setAdmName(rs.getString(1));
					ad.setPassword(rs.getString(2));
					ad.setExp(rs.getString(3));
				}
			}
		}catch(Exception e) {
			throw new IdealException(1);

		}finally {
			try {
				if(rs!=null)
					rs.close();
				if(pst!=null)
					pst.close();
				if(con!=null)
					con.close();
			}catch(Exception e) {
				e.printStackTrace();
			}
		}
		return ad;
	}
}
