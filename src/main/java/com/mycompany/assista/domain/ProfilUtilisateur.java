package com.mycompany.assista.domain;

import com.mycompany.assista.domain.enumeration.RoleUtilisateur;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Profil étendu de l'utilisateur (complète le User JHipster).
 */
@Entity
@Table(name = "profil_utilisateur")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProfilUtilisateur implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Size(max = 20)
    @Column(name = "telephone", length = 20)
    private String telephone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private RoleUtilisateur role;

    @NotNull
    @Column(name = "banni", nullable = false)
    private Boolean banni;

    @NotNull
    @Column(name = "date_inscription", nullable = false)
    private Instant dateInscription;

    @DecimalMin(value = "-90")
    @DecimalMax(value = "90")
    @Column(name = "latitude")
    private Double latitude;

    @DecimalMin(value = "-180")
    @DecimalMax(value = "180")
    @Column(name = "longitude")
    private Double longitude;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    @JoinColumn(unique = true)
    private User user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ProfilUtilisateur id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public ProfilUtilisateur telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public RoleUtilisateur getRole() {
        return this.role;
    }

    public ProfilUtilisateur role(RoleUtilisateur role) {
        this.setRole(role);
        return this;
    }

    public void setRole(RoleUtilisateur role) {
        this.role = role;
    }

    public Boolean getBanni() {
        return this.banni;
    }

    public ProfilUtilisateur banni(Boolean banni) {
        this.setBanni(banni);
        return this;
    }

    public void setBanni(Boolean banni) {
        this.banni = banni;
    }

    public Instant getDateInscription() {
        return this.dateInscription;
    }

    public ProfilUtilisateur dateInscription(Instant dateInscription) {
        this.setDateInscription(dateInscription);
        return this;
    }

    public void setDateInscription(Instant dateInscription) {
        this.dateInscription = dateInscription;
    }

    public Double getLatitude() {
        return this.latitude;
    }

    public ProfilUtilisateur latitude(Double latitude) {
        this.setLatitude(latitude);
        return this;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return this.longitude;
    }

    public ProfilUtilisateur longitude(Double longitude) {
        this.setLongitude(longitude);
        return this;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ProfilUtilisateur user(User user) {
        this.setUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProfilUtilisateur)) {
            return false;
        }
        return getId() != null && getId().equals(((ProfilUtilisateur) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProfilUtilisateur{" +
            "id=" + getId() +
            ", telephone='" + getTelephone() + "'" +
            ", role='" + getRole() + "'" +
            ", banni='" + getBanni() + "'" +
            ", dateInscription='" + getDateInscription() + "'" +
            ", latitude=" + getLatitude() +
            ", longitude=" + getLongitude() +
            "}";
    }
}
