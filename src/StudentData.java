public class StudentData {
    private final String fileName;
    private final String semesterBerikutnya;
    private final CustomHashSet<String> passedCourses;

    public StudentData(String fileName, String semesterBerikutnya, CustomHashSet<String> passedCourses) {
        this.fileName = fileName;
        this.semesterBerikutnya = semesterBerikutnya;
        this.passedCourses = passedCourses;
    }

    public String getFileName() {
        return fileName;
    }

    public String getSemesterBerikutnya() {
        return semesterBerikutnya;
    }

    public CustomHashSet<String> getPassedCourses() {
        return passedCourses;
    }
}
