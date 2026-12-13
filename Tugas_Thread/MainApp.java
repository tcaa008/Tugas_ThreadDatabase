import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainApp extends JFrame {

    private final MahasiswaCRUD dao = new MahasiswaCRUD();
    private final JTextField txtNim = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblStatus = new JLabel("Siap", SwingConstants.CENTER);

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"NIM", "Nama", "Prodi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    // Tugas database yang boleh melempar error
    interface DbTask {
        void run() throws Exception;
    }

    public MainApp() {
        super("CRUD Data Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("NIM"));
        form.add(txtNim);
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Program Studi"));
        form.add(txtProdi);

        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnRefresh);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> {
            if (!inputLengkap()) return;
            String nim = nim(), nama = nama(), prodi = prodi();
            jalankan("Saving...", "Data tersimpan", () -> dao.insert(nim, nama, prodi));
        });

        btnUbah.addActionListener(e -> {
            if (!inputLengkap()) return;
            String nim = nim(), nama = nama(), prodi = prodi();
            jalankan("Updating...", "Data diubah", () -> dao.update(nim, nama, prodi));
        });

        btnHapus.addActionListener(e -> {
            String nim = nim();
            if (nim.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data yang mau dihapus.");
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this, "Hapus NIM " + nim + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                jalankan("Deleting...", "Data dihapus", () -> dao.delete(nim));
            }
        });

        btnRefresh.addActionListener(e -> jalankan("Loading...", "Data dimuat", () -> {}));

        // isi form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtNim.setText((String) model.getValueAt(row, 0));
                txtNama.setText((String) model.getValueAt(row, 1));
                txtProdi.setText((String) model.getValueAt(row, 2));
            }
        });

        setSize(500, 420);
        setLocationRelativeTo(null);
        jalankan("Loading...", "Data dimuat", () -> {});
    }

    // Polanya: DB di thread lain -> invokeLater -> update GUI
    private void jalankan(String proses, String sukses, DbTask task) {
        setTombol(false);
        lblStatus.setText(proses);

        new Thread(() -> {
            try {
                Thread.sleep(700); // jeda supaya status proses terlihat
                task.run();
                List<String[]> data = dao.findAll();

                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (String[] baris : data) {
                        model.addRow(baris);
                    }
                    lblStatus.setText(sukses);
                    setTombol(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal");
                    setTombol(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void setTombol(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
    }

    private boolean inputLengkap() {
        if (nim().isEmpty() || nama().isEmpty() || prodi().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!");
            return false;
        }
        return true;
    }

    private String nim() { return txtNim.getText().trim(); }
    private String nama() { return txtNama.getText().trim(); }
    private String prodi() { return txtProdi.getText().trim(); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
