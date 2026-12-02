import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class DataLoader {

    public static File resolveInputFile(String path) {
        File direct = new File(path);
        if (direct.exists() && direct.isFile()) {
            return direct;
        }
        File parent = new File("..", path);
        if (parent.exists() && parent.isFile()) {
            return parent;
        }
        return direct;
    }

    public static PrerequisiteGraph loadGraph(String matakuliahPath, String prasyaratPath) throws IOException {
        PrerequisiteGraph graph = new PrerequisiteGraph();
        loadCourses(resolveInputFile(matakuliahPath), graph);
        loadPrerequisites(resolveInputFile(prasyaratPath), graph);
        return graph;
    }

    private static void loadCourses(File file, PrerequisiteGraph graph) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                line = stripBom(line).trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 5) {
                    throw new IOException("Format baris matakuliah.csv tidak valid: " + line);
                }
                String kode = parts[0].trim();
                String nama = parts[1].trim();
                int sks = Integer.parseInt(parts[2].trim());
                int semester = Integer.parseInt(parts[3].trim());
                String periode = parts[4].trim();
                graph.addVertex(new Course(kode, nama, sks, semester, periode));
            }
        }
    }

    private static void loadPrerequisites(File file, PrerequisiteGraph graph) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                line = stripBom(line).trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length < 2) {
                    throw new IOException("Format baris prasyarat.csv tidak valid: " + line);
                }
                String prereqCode = parts[0].trim();
                String courseCode = parts[1].trim();
                graph.addEdge(prereqCode, courseCode);
            }
        }
    }

    public static StudentData loadStudentData(String studentFilePath) throws IOException {
        File file = resolveInputFile(studentFilePath);
        String semesterBerikutnya = "";
        CustomHashSet<String> passedCourses = new CustomHashSet<String>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = stripBom(line).trim();
                if (line.isEmpty()) {
                    continue;
                }
                int eqIdx = line.indexOf('=');
                if (eqIdx < 0) {
                    continue;
                }
                String key = line.substring(0, eqIdx).trim();
                String value = line.substring(eqIdx + 1).trim();

                if ("semester_berikutnya".equalsIgnoreCase(key)) {
                    semesterBerikutnya = value;
                } else if ("lulus".equalsIgnoreCase(key) && !value.isEmpty()) {
                    String[] codes = value.split(",");
                    for (int i = 0; i < codes.length; i++) {
                        String code = codes[i].trim();
                        if (!code.isEmpty()) {
                            passedCourses.add(code);
                        }
                    }
                }
            }
        }

        if (semesterBerikutnya.isEmpty()) {
            throw new IOException("Baris 'semester_berikutnya' tidak ditemukan pada: " + file.getName());
        }

        return new StudentData(file.getName(), semesterBerikutnya, passedCourses);
    }

    private static String stripBom(String text) {
        if (text != null && !text.isEmpty() && text.charAt(0) == '\uFEFF') {
            return text.substring(1);
        }
        return text;
    }
}
