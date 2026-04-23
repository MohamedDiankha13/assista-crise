package com.mycompany.assista.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.assista.domain.Information} entity.
 */
@Schema(description = "Information publiée par une autorité ou un agent.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InformationDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(min = 3, max = 200)
    private String titre;

    @Lob
    private String contenu;

    @NotNull
    private Instant datePublication;

    private Instant dateMiseAJour;

    @NotNull
    private Boolean archivee;

    @NotNull
    private CriseDTO crise;

    @NotNull
    private UserDTO auteur;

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

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Instant getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(Instant datePublication) {
        this.datePublication = datePublication;
    }

    public Instant getDateMiseAJour() {
        return dateMiseAJour;
    }

    public void setDateMiseAJour(Instant dateMiseAJour) {
        this.dateMiseAJour = dateMiseAJour;
    }

    public Boolean getArchivee() {
        return archivee;
    }

    public void setArchivee(Boolean archivee) {
        this.archivee = archivee;
    }

    public CriseDTO getCrise() {
        return crise;
    }

    public void setCrise(CriseDTO crise) {
        this.crise = crise;
    }

    public UserDTO getAuteur() {
        return auteur;
    }

    public void setAuteur(UserDTO auteur) {
        this.auteur = auteur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InformationDTO)) {
            return false;
        }

        InformationDTO informationDTO = (InformationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, informationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InformationDTO{" +
            "id=" + getId() +
            ", titre='" + getTitre() + "'" +
            ", contenu='" + getContenu() + "'" +
            ", datePublication='" + getDatePublication() + "'" +
            ", dateMiseAJour='" + getDateMiseAJour() + "'" +
            ", archivee='" + getArchivee() + "'" +
            ", crise=" + getCrise() +
            ", auteur=" + getAuteur() +
            "}";
    }
}
