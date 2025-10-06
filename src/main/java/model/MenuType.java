package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.naming.InitialContext;
import javax.sql.DataSource;

public class MenuType {
	private int typeId;
	private String typeName;

	public MenuType() {
		super();
	}

	public int getTypeId() {
		return typeId;
	}
	public String getTypeName() {
		return typeName;
	}
	public void setTypeId(int typeId) {
		this.typeId = typeId;
	}
	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}
	public static ArrayList<MenuType> getAllType()throws IdealException{
		ArrayList<MenuType>al=new ArrayList<MenuType>();
		InitialContext ic=null;
		DataSource ds=null;
		Connection con=null;
		PreparedStatement pst=null;
		ResultSet rs=null;
		String sql="";
		
		try {
			ic=new InitialContext();
			ds=(DataSource)ic.lookup("java:comp/env/mariadb");
			con=ds.getConnection();
			sql="SELECT * FROM menutype ORDER BY t_id";
			pst=con.prepareStatement(sql);
			rs=pst.executeQuery();
			while(rs.next()) {
				MenuType mt=new MenuType();
				mt.setTypeId(rs.getInt("t_id"));
				mt.setTypeName(rs.getString("t_name"));
				al.add(mt);
			}
		}catch(Exception e) {
			throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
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
		return al;
	}
}
