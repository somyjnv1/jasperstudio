package com.example.jasperstudio.api;

import jakarta.validation.constraints.NotBlank;

public class ConvertRequest {
    @NotBlank
    private String jrxmlPath;

    public String getJrxmlPath() {
        return jrxmlPath;
    }

    public void setJrxmlPath(String jrxmlPath) {
        this.jrxmlPath = jrxmlPath;
    }
}
