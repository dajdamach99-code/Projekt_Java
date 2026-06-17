package pl.uwb.taskhub.model;

public enum TaskStatus {
    TODO("Do zrobienia"),
    IN_PROGRESS("W trakcie"),
    DONE("Gotowe");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
