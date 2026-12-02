
public class PrerequisiteGraph {
    private final CustomArrayList<Course> courses;
    private final CustomHashMap<String, Course> courseMap;
    private final CustomHashMap<String, CustomLinkedList<String>> adjacencyList;
    private final CustomHashMap<String, CustomLinkedList<String>> reverseAdjacencyList;

    public PrerequisiteGraph() {
        this.courses = new CustomArrayList<Course>();
        this.courseMap = new CustomHashMap<String, Course>();
        this.adjacencyList = new CustomHashMap<String, CustomLinkedList<String>>();
        this.reverseAdjacencyList = new CustomHashMap<String, CustomLinkedList<String>>();
    }

    public void addVertex(Course course) {
        String code = course.getKode();
        if (!courseMap.containsKey(code)) {
            courses.add(course);
            courseMap.put(code, course);
            adjacencyList.put(code, new CustomLinkedList<String>());
            reverseAdjacencyList.put(code, new CustomLinkedList<String>());
        }
    }

    public void addEdge(String prereqCode, String courseCode) {
        if (!courseMap.containsKey(prereqCode) || !courseMap.containsKey(courseCode)) {
            throw new IllegalArgumentException(
                    "Kode MK tidak ditemukan saat menambahkan edge: " + prereqCode + " -> " + courseCode);
        }
        CustomLinkedList<String> nextList = adjacencyList.get(prereqCode);
        if (!nextList.contains(courseCode)) {
            nextList.addLast(courseCode);
        }

        CustomLinkedList<String> prereqList = reverseAdjacencyList.get(courseCode);
        if (!prereqList.contains(prereqCode)) {
            prereqList.addLast(prereqCode);
        }
    }

    public Course getCourse(String code) {
        return courseMap.get(code);
    }

    public boolean containsCourse(String code) {
        return courseMap.containsKey(code);
    }

    public CustomArrayList<Course> getAllCourses() {
        return courses;
    }

    public CustomLinkedList<String> getDirectPrerequisites(String courseCode) {
        CustomLinkedList<String> list = reverseAdjacencyList.get(courseCode);
        return list != null ? list : new CustomLinkedList<String>();
    }

    public CustomLinkedList<String> getNextCourses(String prereqCode) {
        CustomLinkedList<String> list = adjacencyList.get(prereqCode);
        return list != null ? list : new CustomLinkedList<String>();
    }

    public boolean hasCycle() {
        CustomHashMap<String, Integer> state = new CustomHashMap<String, Integer>();
        for (int i = 0; i < courses.size(); i++) {
            state.put(courses.get(i).getKode(), 0);
        }
        for (int i = 0; i < courses.size(); i++) {
            String code = courses.get(i).getKode();
            if (state.get(code) == 0 && dfsDetectCycle(code, state)) {
                return true;
            }
        }
        return false;
    }

    private boolean dfsDetectCycle(String code, CustomHashMap<String, Integer> state) {
        state.put(code, 1);
        CustomLinkedList<String> neighbors = adjacencyList.get(code);
        CustomLinkedList.Node<String> current = neighbors != null ? neighbors.getHead() : null;
        while (current != null) {
            int nextState = state.get(current.data);
            if (nextState == 1) {
                return true;
            }
            if (nextState == 0 && dfsDetectCycle(current.data, state)) {
                return true;
            }
            current = current.next;
        }
        state.put(code, 2);
        return false;
    }
}
