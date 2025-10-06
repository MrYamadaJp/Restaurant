package model;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.naming.InitialContext;
import javax.sql.DataSource;



public class Menu implements Serializable {
	
	private int menuId;
	private String menuName;
	private String detail;
	private int orderFlg;
	private int price;
	private int typeId;
	private String typeName;
	
	public Menu() {
		super();
	}
	
	//セッター
	public int getMenuId() {return menuId;}
	
	public String getMenuName() {return menuName;}
	
	public String getDetail() {return detail;}
	
	public int getOrderFlg() {return orderFlg;}
	
	public int getPrice() {return price;}
	
	public int getTypeId() {return typeId;}
	
	public String getTypeName() {return typeName;}
	
	//セッター
	public void setMenuId(int menuId) {this.menuId = menuId;}
	
	public void setMenuName(String menuName) {this.menuName = menuName;}
	
	public void setDetail(String detail) {this.detail = detail;}
	
	public void setOrderFlg(int orderFlg) {this.orderFlg = orderFlg;}
	
	public void setPrice(int price) {this.price = price;}
	
	public void setTypeId(int typeId) {this.typeId = typeId;}
	
	public void setTypeName(String typeName) {this.typeName = typeName;}
	
	//変更、削除に使用
	public static Menu getOneMenu(int menuID,int typeID) throws IdealException {
		InitialContext ic=null;
		DataSource ds=null;
		Connection con=null;
		PreparedStatement pst=null;
		ResultSet rs=null;
		
		Menu m=null;
		String sql="";
		
		try {
			ic=new InitialContext();
			ds=(DataSource)ic.lookup("java:comp/env/mariadb");
			con=ds.getConnection();
			if(typeID==100) {
				sql="SELECT c_id,c_name,detail,orderFlg,price,menutype.t_id,menutype.t_name "
						+ "FROM course JOIN menutype USING(t_id) WHERE c_id = ? ORDER BY c_id";
			}else {
				sql="SELECT m_id,m_name,detail,orderFlg,price,menutype.t_id,menutype.t_name"
						+ " FROM menu JOIN menutype USING(t_id) WHERE m_id = ? ORDER BY m_id";
			}
			pst=con.prepareStatement(sql);
			pst.setInt(1, menuID);
			rs=pst.executeQuery();
			if(rs.next()) {
				m=new Menu();
				m.setMenuId(rs.getInt(1));
				m.setMenuName(rs.getString(2));
				m.setDetail(rs.getString(3));
				m.setOrderFlg(rs.getInt(4));
				m.setPrice(rs.getInt(5));
				m.setTypeId(rs.getInt(6));
				m.setTypeName(rs.getString(7));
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
		return m;//Menu mをリターン
	}
	
	//メニュー紹介に使用
	public static ArrayList<Menu> getMenuList() throws IdealException{				
		try {
			//「接続設定」
			InitialContext ic = new InitialContext();
			DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
			
			//「接続」
			try(Connection con = ds.getConnection();){
				String sql = "SELECT * FROM menu JOIN menutype USING(t_id) WHERE orderFlg=1 ORDER BY t_id;";
				
				//「実行、送信」
				try(PreparedStatement pst = con.prepareStatement(sql);){

					try(ResultSet rs = pst.executeQuery();){
						ArrayList<Menu> menuList = new ArrayList<>();
						
						boolean find=false;
						while (rs.next()) {
							Menu m = new Menu();							
							m.setTypeId(rs.getInt("t_id"));
							m.setTypeName(rs.getString("t_name"));
							m.setMenuId(rs.getInt("m_id"));
							m.setMenuName(rs.getString("m_name"));
							m.setPrice(rs.getInt("price"));
							m.setDetail(rs.getString("detail"));
							m.setOrderFlg(rs.getInt("orderFlg"));
							menuList.add(m);
							find=true;
						}
						if(find) return menuList;
						else return new ArrayList<Menu>();
					}					
				}
			}						
		}catch(Exception e) {
			throw new IdealException(1);			
		}
	}
	
	public static ArrayList<ArrayList<Menu>> getTypeMenuList() throws IdealException{
		//前菜からデザートまでの分類ID
		int types[]= {200,210,220,300,310,400};
		
		//全てのメニューを格納
		ArrayList<ArrayList<Menu>> typeMenuList=new ArrayList<>();
		for(int i:types) {
			ArrayList<Menu> menuList=new ArrayList<>();
			try {
				menuList = getMenu(i);
			} catch (IdealException e) {
				throw new IdealException(1);
			}
			typeMenuList.add(menuList);			
		}
		return typeMenuList;
	}
	
	public static ArrayList<Menu> getMenu(int typeId)throws IdealException{
	ArrayList<Menu> menu=new ArrayList<Menu>();
		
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
			
			if(typeId==100) {
				sql="SELECT c_id,c_name,detail,orderFlg,price,menutype.t_name,menutype.t_id "
						+ "FROM course JOIN menutype USING(t_id) WHERE course.t_id = ? ORDER BY c_id";
			}else {
				sql="SELECT m_id,m_name,detail,orderFlg,price,menutype.t_name,menutype.t_id"
						+ " FROM menu JOIN menutype USING(t_id) WHERE menu.t_id = ? ORDER BY m_id";
			}
			pst=con.prepareStatement(sql);
			pst.setInt(1, typeId);
			rs=pst.executeQuery();
			
			while(rs.next()) {
				Menu m=new Menu();
				m.setMenuId(rs.getInt(1));
				m.setMenuName(rs.getString(2));
				m.setDetail(rs.getString(3));
				m.setOrderFlg(rs.getInt(4));
				m.setPrice(rs.getInt(5));
				m.setTypeName(rs.getString(6));
				m.setTypeId(rs.getInt(7));
				menu.add(m);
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
		return menu;
	}
	
	//新規、変更、削除を実行
	public static int UpdateMenu(Menu m,int mode) throws IdealException{
		int cnt=0;
		try {
			//「接続設定」
			InitialContext ic = new InitialContext();
			DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
			
			//「接続」
			try(Connection con = ds.getConnection();){
				switch(mode) {
				case 11:
					String sql = "INSERT INTO menu(m_Name,detail,orderFlg,price,t_id) VALUES(?,?,?,?,?);";
					try(PreparedStatement pst = con.prepareStatement(sql);){
						pst.setString(1, m.getMenuName());
						pst.setString(2, m.getDetail());
						pst.setInt(3, m.getOrderFlg());
						pst.setInt(4, m.getPrice());
						pst.setInt(5, m.getTypeId());
						
						cnt=pst.executeUpdate();
						if(cnt!=0) {
							System.out.println("変更できました");
						}else {
							System.out.println("メニュー登録の際にエラーが発生しました");
						}
					}
					return cnt;
				case 12:
					sql = "UPDATE menu SET m_Name=?,detail=?,orderFlg=?,price=?,t_id=? WHERE m_id=?;";
					try(PreparedStatement pst = con.prepareStatement(sql);){
						pst.setString(1, m.getMenuName());
						pst.setString(2, m.getDetail());
						pst.setInt(3, m.getOrderFlg());
						pst.setInt(4, m.getPrice());
						pst.setInt(5, m.getTypeId());
					    pst.setInt(6, m.getMenuId());
						
						cnt=pst.executeUpdate();
						if(cnt!=0) {
							System.out.println("変更できました");
						}else {
							System.out.println("メニュー情報の変更の際にエラーが発生しました");
						}						
					}
					return cnt;					
				case 13:
					boolean find=true;
					try {
						find=Menu.MenuUsedCourseCheck(m.getMenuId());
					} catch (IdealException e) {
						// TODO 自動生成された catch ブロック
						e.printStackTrace();
					}
					if(!find) {
						sql = "DELETE FROM menu WHERE m_id=?;";
						try(PreparedStatement pst = con.prepareStatement(sql);){					
							pst.setInt(1, m.getMenuId());
							
							cnt=pst.executeUpdate();
							if(cnt!=0) {
								System.out.println("変更できました");
							}else {
								System.out.println("メニュー削除の際にエラーが発生しました");
							}
						}
						return cnt;	
					}
					else {
						throw new IdealException(7);
					}
				}			
			}						
		}catch(Exception e) {
			throw new IdealException(1);			
		}
		return cnt;		
	}
	
	 public static boolean MenuUsedCourseCheck(int menuId) throws IdealException {
		 try {
				//「接続設定」
				InitialContext ic = new InitialContext();
				DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
				String sql = "SELECT COUNT(*) FROM course join coursectl USING(c_id) join menu USING(m_id) WHERE m_id = ?";
		        try (Connection con = ds.getConnection();
		             PreparedStatement ps = con.prepareStatement(sql)) {
		            ps.setInt(1, menuId);
		            try (ResultSet rs = ps.executeQuery()) {
		            	boolean find=rs.next() && rs.getInt(1) > 0;
		                return find;
		            }
		        }
		 }catch(Exception e) {
				throw new IdealException(1);			
		}
	 }
}
