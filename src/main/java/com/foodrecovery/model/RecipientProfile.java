package com.foodrecovery.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "recipient_profiles")
public class RecipientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_account_id", nullable = false, unique = true)
    private UserAccount userAccount;

    @Column(nullable = false)
    private Double collectionRadiusMiles;

    @Column(nullable = false)
    private Integer dailyServingDemand;

    @Column(nullable = false)
    private Integer storageCapacityServings;

    @Column(nullable = false)
    private boolean hasRefrigeration;

    public Double getCollectionRadiusMiles() {
        return collectionRadiusMiles;
    }

    public Long getId() {
        return id;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCollectionRadiusMiles(Double collectionRadiusMiles) {
        this.collectionRadiusMiles = collectionRadiusMiles;
    }

    public void setHasFreezer(boolean hasFreezer) {
        this.hasFreezer = hasFreezer;
    }

    public void setCollectionInstructions(String collectionInstructions) {
        this.collectionInstructions = collectionInstructions;
    }

    public void setHasRefrigeration(boolean hasRefrigeration) {
        this.hasRefrigeration = hasRefrigeration;
    }

    public void setStorageCapacityServings(Integer storageCapacityServings) {
        this.storageCapacityServings = storageCapacityServings;
    }

    public void setDailyServingDemand(Integer dailyServingDemand) {
        this.dailyServingDemand = dailyServingDemand;
    }

    public Integer getDailyServingDemand() {
        return dailyServingDemand;
    }

    public Integer getStorageCapacityServings() {
        return storageCapacityServings;
    }

    public boolean isHasRefrigeration() {
        return hasRefrigeration;
    }

    public boolean isHasFreezer() {
        return hasFreezer;
    }

    public String getCollectionInstructions() {
        return collectionInstructions;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public RecipientCategory getRecipientCategory() {
        return recipientCategory;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Column(nullable = false)
    private boolean hasFreezer;

    private String collectionInstructions;

    @Column(nullable = false)
    private String recipientName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecipientCategory recipientCategory;

    @Column(nullable = false)
    private String streetAddress;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String postalCode;

    private Double latitude;
    private Double longitude;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setRecipientCategory(RecipientCategory recipientCategory) {
        this.recipientCategory = recipientCategory;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public void setCity(String city) {
        this.city = city;
    }
    public void setState(String state) {
        this.state = state;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    protected RecipientProfile() {
    }

    public RecipientProfile(UserAccount userAccount) {
        this.userAccount = userAccount;
    }
}
