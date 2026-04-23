package com.mycompany.assista.service.dto;

import com.mycompany.assista.domain.enumeration.StatutCrise;
import com.mycompany.assista.domain.enumeration.TypeCrise;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.mycompany.assista.domain.Crise} entity.
 */
@Schema(description = "Représente une crise déclarée par une autorité locale.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CriseDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(min = 3, max = 200)
    private String titre;

    @Lob
    private String description;

    @NotNull
    private TypeCrise typeCrise;

    @NotNull
    private StatutCrise statut;

    @NotNull
    private Instant dateDebut;

    private Instant dateFermeture;

    @NotNull
    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    private Double latitude;

    @NotNull
    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    private Double longitude;

    @NotNull
    @Size(max = 100)
    private String commune;

    @NotNull
    @Size(max = 100)
    private String departement;

    @NotNull
    private UserDTO declarant;

    private Set<UserDTO> sinistreses = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TypeCrise getTypeCrise() {
        return typeCrise;
    }

    public void setTypeCrise(TypeCrise typeCrise) {
        this.typeCrise = typeCrise;
    }

    public StatutCrise getStatut() {
        return statut;
    }

    public void setStatut(StatutCrise statut) {
        this.statut = statut;
    }

    public Instant getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Instant dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Instant getDateFermeture() {
        return dateFermeture;
    }

    public void setDateFermeture(Instant dateFermeture) {
        this.dateFermeture = dateFermeture;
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

    public String getCommune() {
        return commune;
    }

    public void setCommune(String commune) {
        this.commune = commune;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public UserDTO getDeclarant() {
        return declarant;
    }

    public void setDeclarant(UserDTO declarant) {
        this.declarant = declarant;
    }

    public Set<UserDTO> getSinistreses() {
        return sinistreses;
    }

    public void setSinistreses(Set<UserDTO> sinistreses) {
        this.sinistreses = sinistreses;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CriseDTO)) {
            return false;
        }

        CriseDTO criseDTO = (CriseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, criseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CriseDTO{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", description='" + getDescription() + "'" +
            ", typeCrise='" + getTypeCrise() + "'" +
            ", statut='" + getStatut() + "'" +
            ", dateDebut='" + getDateDebut() + "'" +
            ", dateFermeture='" + getDateFermeture() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            ", commune='" + getCommune() + "'" +
            ", departement='" + getDepartement() + "'" +
            ", declarant=" + getDeclarant() +
            ", sinistreses=" + getSinistreses() +
            "}";
    }
}
