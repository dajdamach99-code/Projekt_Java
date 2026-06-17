package pl.uwb.taskhub.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import pl.uwb.taskhub.model.Project;

public class ProjectDatesValidator implements ConstraintValidator<ValidProjectDates, Project> {

    @Override
    public boolean isValid(Project project, ConstraintValidatorContext context) {
        if (project == null || project.getStartDate() == null || project.getDeadline() == null) {
            return true;
        }
        return !project.getDeadline().isBefore(project.getStartDate());
    }
}
