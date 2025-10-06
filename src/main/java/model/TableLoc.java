package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class TableLoc {

	private int tableId;
	private String tableName;
	private int maxCapacity;

	public int getTableId() { return tableId; }
	public void setTableId(int tableId) { this.tableId = tableId; }
	public String getTableName() { return tableName; }
	public void setTableName(String tableName) { this.tableName = tableName; }
	public int getMaxCapacity() { return maxCapacity; }
	public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

	private static DataSource ds;
	static {
		try {
			Context init = new InitialContext();
			Context env  = (Context) init.lookup("java:/comp/env");
			ds = (DataSource) env.lookup("mariadb");
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final int RESERVE_MIN_HOUR = 17;
	private static final int RESERVE_MAX_HOUR = 24;
	private static final int DURATION_MINUTES = (2 * 60) + 59;

	public static TableLoc findAvailable(String dateStr, int personNum) throws IdealException {
		LocalDateTime start = LocalDateTime.parse(dateStr, FMT);
		return findAvailable(start, personNum);
	}

	public static TableLoc findAvailable(LocalDateTime start, int personNum) throws IdealException {
		if (personNum <= 0 || personNum > 6) return null;
		LocalDateTime end = start.plusMinutes(DURATION_MINUTES);

		// --- 営業時間チェック ---
		if (start.getHour() < RESERVE_MIN_HOUR) return null;
		if (end.getHour() > RESERVE_MAX_HOUR || (end.getHour() == RESERVE_MAX_HOUR && end.getMinute() > 0)) {
			return null;
		}

		// --- 予約期間チェック（当日～1年以内） ---
		LocalDateTime now = LocalDateTime.now();
		if (start.isBefore(now.toLocalDate().atStartOfDay())) return null;
		if (start.isAfter(now.plusYears(1))) return null;

		int[] tryCap = (personNum <= 4) ? new int[]{4, 6} : new int[]{6};
		final String sql = "SELECT table_id, table_name, max_capacity FROM table_loc WHERE max_capacity = ? ORDER BY table_id ASC";

		try (Connection con = ds.getConnection()) {
			for (int cap : tryCap) {
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setInt(1, cap);
					try (ResultSet rs = ps.executeQuery()) {
						while (rs.next()) {
							int tid = rs.getInt("table_id");
							if (!hasConflict(con, tid, start, end)) {
								TableLoc t = new TableLoc();
								t.setTableId(tid);
								t.setTableName(rs.getString("table_name"));
								t.setMaxCapacity(rs.getInt("max_capacity"));
								return t;
							}
						}
					}
				}
			}
			return null;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
		}
	}

	private static boolean hasConflict(Connection con, int tableId, LocalDateTime newStart, LocalDateTime newEnd)
			throws SQLException {
		final String sql = "SELECT rsv_date FROM reserve WHERE table_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, tableId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					LocalDateTime existStart = rs.getTimestamp("rsv_date").toLocalDateTime();
					LocalDateTime existEnd   = existStart.plusMinutes(DURATION_MINUTES);
					if (!(existEnd.isBefore(newStart) || existStart.isAfter(newEnd))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public static boolean isOccupied(int tableId, String dateStr) throws IdealException {
		LocalDateTime start = LocalDateTime.parse(dateStr, FMT);
		LocalDateTime end   = start.plusMinutes(DURATION_MINUTES);
		try (Connection con = ds.getConnection()) {
			return hasConflict(con, tableId, start, end);
		} catch (SQLException e) {
			e.printStackTrace();
			throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
		}
	}
}