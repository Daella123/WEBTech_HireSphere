package auca.ac.rw.onlineJobPortal.model;

public class RecruiterProfileUpdateDTO {
    private BasicProfileDTO profile;
    private String companyName;
    private String description;
    private String website;

    public BasicProfileDTO getProfile() {
        return profile;
    }

    public void setProfile(BasicProfileDTO profile) {
        this.profile = profile;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }
}



