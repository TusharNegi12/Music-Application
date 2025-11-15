package com.example.musicapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.musicapp.model.Song;

public interface SongRepository extends JpaRepository<Song, Long> { }
