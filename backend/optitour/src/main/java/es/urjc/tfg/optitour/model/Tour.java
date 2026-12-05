package es.urjc.tfg.optitour.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

@Entity
public class Tour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    public List<Image> getImages() {
        return images;
    }

    private String name;
    private String description;

    // All tours will be public until development phase 4
    private boolean isPublic = true;
    private double price;

    @ManyToMany()
    private List<PointOfInterest> pois;

    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Image> images = new ArrayList<>();

    public Tour() {
    }

    public Tour(String name, String description, List<PointOfInterest> pois, double price, boolean isPublic) {
        this.name = name;
        this.description = description;
        this.pois = pois;
        this.price = price;
        this.isPublic = isPublic;
    }

    public Tour(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public List<PointOfInterest> getPois() {
        return pois;
    }

    public void setPois(List<PointOfInterest> pois) {
        this.pois = pois;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public double getPrice() {
        return price;
    }
}