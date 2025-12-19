package com.example.tp;

public class Company {

    private int id;
    private String name;
    private String services;
    private String telephone;
    private String email;
    private String siteWeb;
    private String localisation;
    private int imageResId;// default drawable

    private String imageUri;     // gallery image

    public Company(int id, String name, String services, String telephone, String email, String siteWeb, String localisation, int imageResId,String imageUri) {
        this.id = id;
        this.name = name;
        this.services = services;
        this.telephone = telephone;
        this.email = email;
        this.siteWeb = siteWeb;
        this.localisation = localisation;
        this.imageResId = imageResId;
        this.imageUri = imageUri;
    }

    public Company(String name, String services, String telephone, String email, String siteWeb, String localisation, int imageResId,String imageUri) {
        this.name = name;
        this.services = services;
        this.telephone = telephone;
        this.email = email;
        this.siteWeb = siteWeb;
        this.localisation = localisation;
        this.imageResId = imageResId;
        this.imageUri = imageUri;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getServices() { return services; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public String getSiteWeb() { return siteWeb; }
    public String getLocalisation() { return localisation; }
    public int getImageResId() { return imageResId; }
    public String getImageUri() { return imageUri; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setServices(String services) { this.services = services; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }
    public void setSiteWeb(String siteWeb) { this.siteWeb = siteWeb; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
