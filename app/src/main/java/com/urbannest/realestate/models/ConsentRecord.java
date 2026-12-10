package com.urbannest.realestate.models;

public class ConsentRecord {

    private long id = -1L;
    private long customerId = -1L;
    private boolean privacyAcknowledged;
    private boolean marketingConsent;
    private boolean researchConsent;
    private String timestamp = "";
    private String policyVersion = "";

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public boolean isPrivacyAcknowledged() {
        return privacyAcknowledged;
    }

    public void setPrivacyAcknowledged(boolean privacyAcknowledged) {
        this.privacyAcknowledged = privacyAcknowledged;
    }

    public boolean isMarketingConsent() {
        return marketingConsent;
    }

    public void setMarketingConsent(boolean marketingConsent) {
        this.marketingConsent = marketingConsent;
    }

    public boolean isResearchConsent() {
        return researchConsent;
    }

    public void setResearchConsent(boolean researchConsent) {
        this.researchConsent = researchConsent;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp == null ? "" : timestamp;
    }

    public String getPolicyVersion() {
        return policyVersion;
    }

    public void setPolicyVersion(String policyVersion) {
        this.policyVersion = policyVersion == null ? "" : policyVersion;
    }
}
