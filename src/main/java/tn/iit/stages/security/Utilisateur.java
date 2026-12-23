package tn.iit.stages.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Role;

/** L'utilisateur connecté, avec ce dont les pages ont besoin. */
public class Utilisateur extends User {

    private static final long serialVersionUID = 1L;

    private final Role role;
    private final Long personneId;
    private final String nomComplet;

    public Utilisateur(Compte compte, String nomComplet) {
        super(compte.getEmail(), compte.getMotDePasse(),
                List.of(new SimpleGrantedAuthority("ROLE_" + compte.getRole())));
        this.role = compte.getRole();
        this.personneId = compte.getPersonneId();
        this.nomComplet = nomComplet;
    }

    public Role getRole() {
        return role;
    }

    public Long getPersonneId() {
        return personneId;
    }

    public String getNomComplet() {
        return nomComplet;
    }
}
