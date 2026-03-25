package com.chidinma.civic_complaint_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class CreateComplaintRequest {
    @NotBlank @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotBlank
    private String category;

    @NotBlank
    private String address;

    private Double latitude;
    private Double longitude;

    private List<MultipartFile> images;
}
