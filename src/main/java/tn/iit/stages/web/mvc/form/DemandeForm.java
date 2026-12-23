package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DemandeForm {

    @NotNull(message = "Choisissez un enseignant")
    private Long enseignantId;

    @Size(max = 1000, message = "1000 caractères au maximum")
    private String message;

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
