package com.example.bai2.service.impl;

import com.example.bai2.model.dto.ArtworkDTO;
import com.example.bai2.model.entity.Account;
import com.example.bai2.model.entity.Artwork;
import com.example.bai2.repository.AccountRepository;
import com.example.bai2.repository.ArtworkRepository;
import com.example.bai2.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtworkServiceImpl
        implements ArtworkService {

    private final ArtworkRepository artworkRepository;

    private final AccountRepository accountRepository;

    @Override
    public List<ArtworkDTO> getAllArtworks() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String username =
                authentication.getName();

        Account currentUser =
                accountRepository
                        .findByUsername(
                                username
                        )
                        .orElseThrow();

        List<String> roles =
                authentication
                        .getAuthorities()
                        .stream()
                        .map(
                                GrantedAuthority::getAuthority
                        )
                        .toList();

        List<Artwork> artworks =
                artworkRepository.findAll();

        if (roles.contains(
                "ROLE_ADMIN"
        )) {

            return artworks.stream()
                    .map(this::convertToDTO)
                    .toList();
        }

        return artworks.stream()

                .filter(artwork ->

                        artwork.isPublished()

                                ||

                                artwork.getOwner()
                                        .getId()
                                        .equals(
                                                currentUser.getId()
                                        )
                )

                .map(this::convertToDTO)

                .toList();
    }

    private ArtworkDTO convertToDTO(
            Artwork artwork
    ) {

        return ArtworkDTO.builder()
                .id(
                        artwork.getId()
                )
                .title(
                        artwork.getTitle()
                )
                .description(
                        artwork.getDescription()
                )
                .published(
                        artwork.isPublished()
                )
                .ownerUsername(
                        artwork.getOwner()
                                .getUsername()
                )
                .build();
    }
}
