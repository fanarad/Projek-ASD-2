public class Course {
    private final String kode;
    private final String nama;
    private final int sks;
    private final int semester;
    private final String periode;

    public Course(String kode, String nama, int sks, int semester, String periode) {
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.semester = semester;
        this.periode = periode;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public int getSks() {
        return sks;
    }

    public int getSemester() {
        return semester;
    }

    public String getPeriode() {
        return periode;
    }

    public boolean isOfferedIn(String targetSemester) {
        if (targetSemester == null) {
            return false;
        }
        if ("Keduanya".equalsIgnoreCase(periode)) {
            return true;
        }
        return periode.equalsIgnoreCase(targetSemester.trim());
    }
}
