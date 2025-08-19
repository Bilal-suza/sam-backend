package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;

@Entity
@Table(name = "land_location")
public class LandLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer locationid;

    @OneToOne
    @JoinColumn(name = "landid", nullable = false)
    @JsonIgnore
    private Land land;

    @Column(nullable = false)
    private Double size;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String shehia;

    @Column(name = "plot_number", nullable = false)
    private String plotNumber;

    @Column(nullable = false, columnDefinition = "POINT")
    private Point<G2D> geom;

    // Getters and Setters
    public Integer getLocationid() { return locationid; }
    public void setLocationid(Integer locationid) { this.locationid = locationid; }
    public Land getLand() { return land; }
    public void setLand(Land land) { this.land = land; }
    public Double getSize() { return size; }
    public void setSize(Double size) { this.size = size; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getShehia() { return shehia; }
    public void setShehia(String shehia) { this.shehia = shehia; }
    public String getPlotNumber() { return plotNumber; }
    public void setPlotNumber(String plotNumber) { this.plotNumber = plotNumber; }
    public Point<G2D> getGeom() { return geom; }
    public void setGeom(Point<G2D> geom) { this.geom = geom; }

    // Helper methods for GIS coordinates
    public Double getLatitude() {
        return geom != null ? geom.getPosition().getCoordinate(1) : null; // Y-coordinate
    }

    public Double getLongitude() {
        return geom != null ? geom.getPosition().getCoordinate(0) : null; // X-coordinate
    }

    public void setCoordinates(Double longitude, Double latitude) {
        this.geom = new Point<>(new G2D(longitude, latitude), org.geolatte.geom.crs.CoordinateReferenceSystems.WGS84);
    }
}