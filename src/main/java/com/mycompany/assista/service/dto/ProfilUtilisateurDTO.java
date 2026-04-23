package com.mycompany.assista.service.dto;

import com.mycompany.assista.domain.enumeration.RoleUtilisateur;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.assista.domain.ProfilUtilisateur} entity.
 */
@Schema(description = "Profil étendu de l'utilisateur (complète le User JHipster).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfilUtilisateurDTO implements Serializable {

    private Long id;

    @Size(max = 20)
    private String telephone;

    @NotNull
    private RoleUtilisateur role;

    @NotNull
    private Boolean banni;

    @NotNull
    private Instant dateInscription;

    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    private Double latitude;

    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    private Double longitude;

    @NotNull
    private UserDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public void setRole(RoleUtilisateur role) {
        this.role = role;
    }

    public Boolean getBanni() {
        return banni;
    }

    public void setBanni(Boolean banni) {
        this.banni = banni;
    }

    public Instant getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(Instant dateInscription) {
        this.dateInscription = dateInscription;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProfilUtilisateurDTO)) {
            return false;
        }

        ProfilUtilisateurDTO profilUtilisateurDTO = (ProfilUtilisateurDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, profilUtilisateurDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProfilUtilisateurDTO{" +
            "id=" + getId() +
            ", telephone='" + getTelephone() + "'" +
            ", role='" + getRole() + "'" +
            ", banni='" + getBanni() + "'" +
            ", dateInscription='" + getDateInscription() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", user=" + getUser() +
            "}";
    }
}
