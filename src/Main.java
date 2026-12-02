import java.io.IOException;

public class Main {
    private static final String MATAKULIAH_FILE = "matakuliah.csv";
    private static final String PRASYARAT_FILE = "prasyarat.csv";
    private static final String[] DEFAULT_STUDENT_FILES = {
            "mhs_01.txt", "mhs_02.txt", "mhs_03.txt"
    };

    public static void main(String[] args) {
        try {
            PrerequisiteGraph graph = DataLoader.loadGraph(MATAKULIAH_FILE, PRASYARAT_FILE);

            if (graph.hasCycle()) {
                System.err.println("Peringatan: Terdeteksi siklus pada graf prasyarat!");
                return;
            }

            String[] studentFiles = (args != null && args.length > 0) ? args : DEFAULT_STUDENT_FILES;
            CourseRecommender recommender = new CourseRecommender();

            for (int i = 0; i < studentFiles.length; i++) {
                if (i > 0) {
                    System.out.println();
                }
                processStudentFile(studentFiles[i], graph, recommender);
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca berkas: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Terjadi kesalahan: " + e.getMessage());
        }
    }

    private static void processStudentFile(
            String filePath,
            PrerequisiteGraph graph,
            CourseRecommender recommender) throws IOException {
        StudentData student = DataLoader.loadStudentData(filePath);
        CourseRecommender.RecommendationResult result = recommender.evaluate(graph, student);

        System.out.println("============================================================");
        System.out.println("Mahasiswa           : " + student.getFileName());
        System.out.println("Semester Berikutnya : " + capitalize(student.getSemesterBerikutnya()));
        System.out.println("Jumlah MK Lulus     : " + student.getPassedCourses().size() + " MK");
        System.out.println("============================================================");

        System.out.println("Daftar MK yang bisa diambil:");
        CustomArrayList<Course> eligible = result.getEligibleCourses();
        if (eligible.isEmpty()) {
            System.out.println("(Tidak ada MK yang dapat diambil)");
        } else {
            int totalSks = 0;
            for (int i = 0; i < eligible.size(); i++) {
                Course c = eligible.get(i);
                totalSks += c.getSks();
                System.out.printf("%2d. %-5s %-45s %d SKS%n",
                        i + 1, c.getKode(), c.getNama(), c.getSks());
            }
            System.out.println("Total MK tersedia: " + eligible.size() + " MK (" + totalSks + " SKS)");
        }

        System.out.println();
        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        CustomArrayList<CourseRecommender.BlockedCourse> blocked = result.getBlockedCourses();
        if (blocked.isEmpty()) {
            System.out.println("(Semua MK pada semester ini sudah memenuhi syarat)");
        } else {
            for (int i = 0; i < blocked.size(); i++) {
                CourseRecommender.BlockedCourse b = blocked.get(i);
                System.out.println(b.getCourse().getKode() + ": " + b.getReason());
            }
        }
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1).toLowerCase();
    }
}
