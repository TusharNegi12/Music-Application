package com.example.musicapp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.musicapp.model.Song;
import com.example.musicapp.repository.SongRepository;

@Service
public class SongService {
  @Autowired SongRepository repo;
  public List<Song> findAll() { return repo.findAll(); }
  public Song findById(Long id) { return repo.findById(id).orElse(null); }
  public Song save(Song s) { return repo.save(s); }
  public void delete(Long id) { repo.deleteById(id); }
}
