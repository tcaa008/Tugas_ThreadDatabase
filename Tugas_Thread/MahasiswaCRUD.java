import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaCRUD {

    // CREATE
    public void insert(String nim, String nama, String prodi) throws SQLException {
        execute("INSERT INTO mahasiswa (nim, nama, prodi) VALUES (?, ?, ?)", nim, nama, prodi);
    }

    // READ
    public List<String[]> findAll() throws SQLException {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT nim, nama, prodi FROM mahasiswa ORDER BY nim";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new String[]{rs.getString("nim"), rs.getString("nama"), rs.getString("prodi")});
            }
        }
        return data;
    }

    // UPDATE
    public void update(String nim, String nama, String prodi) throws SQLException {
        execute("UPDATE mahasiswa SET nama = ?, prodi = ? WHERE nim = ?", nama, prodi, nim);
    }

    // DELETE
    public void delete(String nim) throws SQLException {
        execute("DELETE FROM mahasiswa WHERE nim = ?", nim);
    }

    // Transaction: commit kalau berhasil, rollback kalau gagal
    private void execute(String sql, String... params) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) {
                    ps.setString(i + 1, params[i]);
                }
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Data dengan NIM tersebut tidak ditemukan.");
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
