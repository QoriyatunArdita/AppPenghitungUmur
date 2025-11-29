import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.Period;
import java.util.function.Supplier;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.json.JSONArray;
import org.json.JSONObject;

public class PenghitungUmurHelper {

    // Menghitung umur
    public String hitungUmurDetail(LocalDate lahir, LocalDate sekarang) {
        Period p = Period.between(lahir, sekarang);
        return p.getYears() + " tahun, " + p.getMonths() + " bulan, " + p.getDays() + " hari";
    }

    public LocalDate hariUlangTahunBerikutnya(LocalDate lahir, LocalDate sekarang) {
        LocalDate ulang = lahir.withYear(sekarang.getYear());
        if (!ulang.isAfter(sekarang)) ulang = ulang.plusYears(1);
        return ulang;
    }

    public String getDayOfWeekInIndonesian(LocalDate d) {
        return switch (d.getDayOfWeek()) {
            case MONDAY -> "Senin";
            case TUESDAY -> "Selasa";
            case WEDNESDAY -> "Rabu";
            case THURSDAY -> "Kamis";
            case FRIDAY -> "Jumat";
            case SATURDAY -> "Sabtu";
            case SUNDAY -> "Minggu";
        };
    }

    // ===============================
    // PERBAIKAN METHOD PERISTIWA
    // ===============================
    public void getPeristiwaBarisPerBaris(LocalDate tanggal, JTextArea txtAreaPeristiwa,
                                          Supplier<Boolean> shouldStop) {

        new Thread(() -> {
            try {
                if (shouldStop.get()) return;

                String urlString = "https://byabbe.se/on-this-day/" +
                        tanggal.getMonthValue() + "/" + tanggal.getDayOfMonth() + "/events.json";

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");

                if (conn.getResponseCode() != 200) {
                    throw new Exception("HTTP error " + conn.getResponseCode());
                }

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null) {
                    if (shouldStop.get()) return;
                    sb.append(line);
                }
                br.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONArray events = json.getJSONArray("events");

                SwingUtilities.invokeLater(() -> txtAreaPeristiwa.setText(""));

                for (int i = 0; i < events.length(); i++) {

                    if (shouldStop.get()) return;

                    JSONObject event = events.getJSONObject(i);
                    String year = event.getString("year");
                    String description = event.getString("description");

                    String peristiwa = year + " - " + description;

                    SwingUtilities.invokeLater(() ->
                            txtAreaPeristiwa.append(peristiwa + "\n"));
                }

                if (events.length() == 0) {
                    SwingUtilities.invokeLater(() ->
                            txtAreaPeristiwa.setText("Tidak ada peristiwa untuk tanggal ini."));
                }

            } catch (Exception e) {
                SwingUtilities.invokeLater(() ->
                        txtAreaPeristiwa.setText("Gagal mengambil data: " + e.getMessage()));
            }
        }).start();

    }
}
