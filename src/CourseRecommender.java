
public class CourseRecommender {
    private static final String SKRIPSI_CODE = "SKR";

    public static class BlockedCourse {
        private final Course course;
        private final String reason;

        public BlockedCourse(Course course, String reason) {
            this.course = course;
            this.reason = reason;
        }

        public Course getCourse() {
            return course;
        }

        public String getReason() {
            return reason;
        }
    }

    public static class RecommendationResult {
        private final CustomArrayList<Course> eligibleCourses;
        private final CustomArrayList<BlockedCourse> blockedCourses;

        public RecommendationResult(
                CustomArrayList<Course> eligibleCourses,
                CustomArrayList<BlockedCourse> blockedCourses) {
            this.eligibleCourses = eligibleCourses;
            this.blockedCourses = blockedCourses;
        }

        public CustomArrayList<Course> getEligibleCourses() {
            return eligibleCourses;
        }

        public CustomArrayList<BlockedCourse> getBlockedCourses() {
            return blockedCourses;
        }
    }

    public RecommendationResult evaluate(PrerequisiteGraph graph, StudentData student) {
        CustomArrayList<Course> eligible = new CustomArrayList<Course>();
        CustomArrayList<BlockedCourse> blocked = new CustomArrayList<BlockedCourse>();

        CustomArrayList<Course> allCourses = graph.getAllCourses();
        CustomHashSet<String> passed = student.getPassedCourses();
        String targetSemester = student.getSemesterBerikutnya();

        for (int i = 0; i < allCourses.size(); i++) {
            Course course = allCourses.get(i);
            String code = course.getKode();

            if (passed.contains(code)) {
                continue;
            }
            if (!course.isOfferedIn(targetSemester)) {
                continue;
            }

            if (SKRIPSI_CODE.equalsIgnoreCase(code)) {
                evaluateSkripsi(course, allCourses, passed, eligible, blocked);
                continue;
            }

            CustomLinkedList<String> directPrereqs = graph.getDirectPrerequisites(code);
            CustomArrayList<String> unpassedPrereqs = new CustomArrayList<String>();
            CustomLinkedList.Node<String> node = directPrereqs.getHead();
            while (node != null) {
                if (!passed.contains(node.data)) {
                    unpassedPrereqs.add(node.data);
                }
                node = node.next;
            }

            if (unpassedPrereqs.isEmpty()) {
                eligible.add(course);
            } else {
                String reason = "belum lulus " + joinCodes(unpassedPrereqs);
                blocked.add(new BlockedCourse(course, reason));
            }
        }

        sortCoursesBySemesterThenCode(eligible);
        sortBlockedBySemesterThenCode(blocked);

        return new RecommendationResult(eligible, blocked);
    }

    private void evaluateSkripsi(
            Course skripsiCourse,
            CustomArrayList<Course> allCourses,
            CustomHashSet<String> passed,
            CustomArrayList<Course> eligible,
            CustomArrayList<BlockedCourse> blocked) {
        CustomArrayList<String> unpassedMandatory = new CustomArrayList<String>();
        for (int i = 0; i < allCourses.size(); i++) {
            Course c = allCourses.get(i);
            if (!SKRIPSI_CODE.equalsIgnoreCase(c.getKode()) && !passed.contains(c.getKode())) {
                unpassedMandatory.add(c.getKode());
            }
        }

        if (unpassedMandatory.isEmpty()) {
            eligible.add(skripsiCourse);
        } else {
            String reason = "belum lulus semua MK wajib (" + unpassedMandatory.size()
                    + " MK tersisa: " + joinCodes(unpassedMandatory) + ")";
            blocked.add(new BlockedCourse(skripsiCourse, reason));
        }
    }

    private String joinCodes(CustomArrayList<String> codes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < codes.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(codes.get(i));
        }
        return sb.toString();
    }

    private void sortCoursesBySemesterThenCode(CustomArrayList<Course> list) {
        for (int i = 1; i < list.size(); i++) {
            Course key = list.get(i);
            int j = i - 1;
            while (j >= 0 && compareCourse(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    private void sortBlockedBySemesterThenCode(CustomArrayList<BlockedCourse> list) {
        for (int i = 1; i < list.size(); i++) {
            BlockedCourse key = list.get(i);
            int j = i - 1;
            while (j >= 0 && compareCourse(list.get(j).getCourse(), key.getCourse()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    private int compareCourse(Course a, Course b) {
        if (a.getSemester() != b.getSemester()) {
            return a.getSemester() - b.getSemester();
        }
        return a.getKode().compareTo(b.getKode());
    }
}
