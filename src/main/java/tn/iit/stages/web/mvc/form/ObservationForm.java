package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.TypeObservation;

public class ObservationForm {

    @NotNull(message = "Choisissez le type")
    private TypeObservation type = TypeObservation.OBSERVATION;

    @NotBlank(message = "Écrivez votre message")
    @Size(max = 2000, message = "2000 caractères au maximum")
    private String contenu;

    public TypeObservation getType() {
        return type;
    }

    public void setType(TypeObservation type) {
        this.type = type;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}
