package com.example.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RootResponse {
    private List<BookDTO> results;

    public List<BookDTO> getResults() { return results; }
    public void setResults(List<BookDTO> results) { this.results = results; }
}
