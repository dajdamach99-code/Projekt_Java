package pl.uwb.taskhub.model;

public enum ProjectStatus {
    PLANNED("Planowany"),
    IN_PROGRESS("W trakcie"),
    DONE("Zakończony"),
    ARCHIVED("Archiwalny");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
