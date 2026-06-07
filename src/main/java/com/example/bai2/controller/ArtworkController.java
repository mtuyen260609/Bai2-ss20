package com.example.bai2.controller;

import com.example.bai2.model.dto.ArtworkDTO;
import com.example.bai2.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
@RequiredArgsConstructor
public class ArtworkController {

    private final ArtworkService artworkService;

    @GetMapping
    public ResponseEntity<List<ArtworkDTO>>
    getAllArtworks() {

        return ResponseEntity.ok(
                artworkService.getAllArtworks()
        );
    }
}
