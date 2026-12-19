package com.janseva.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;
import java.nio.file.Paths;

@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {

    private String dir = "uploads";
    private long maxBytes = 5 * 1024 * 1024L;
    private String aadhaarTypes = "application/pdf";
    private String photoTypes = "image/jpeg,image/png";

    public Path root() {
        return Paths.get(dir).toAbsolutePath().normalize();
    }

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    public void setMaxBytes(long maxBytes) {
        this.maxBytes = maxBytes;
    }

    public String getAadhaarTypes() {
        return aadhaarTypes;
    }

    public void setAadhaarTypes(String aadhaarTypes) {
        this.aadhaarTypes = aadhaarTypes;
    }

    public String getPhotoTypes() {
        return photoTypes;
    }

    public void setPhotoTypes(String photoTypes) {
        this.photoTypes = photoTypes;
    }
}
