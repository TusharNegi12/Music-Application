package com.example.musicapp.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.example.musicapp.model.Song;
import com.example.musicapp.service.SongService;

@Controller
@RequestMapping("/songs")
public class SongController {

    @Autowired
    private SongService svc;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("songs", svc.findAll());
        return "songs/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("song", new Song());
        return "songs/form";
    }

    // ✅ Prevent 405 error if someone GETs /songs/save by mistake
    @GetMapping("/save")
    public String handleGetSave() {
        return "redirect:/songs/add";
    }
    @PutMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<?> updateSong(
            @PathVariable Long id,
            @ModelAttribute Song updatedSong,
            @RequestParam(value = "audio", required = false) MultipartFile audio) {

        Song existingSong = svc.findById(id);
        if (existingSong == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Song not found.");
        }

        existingSong.setTitle(updatedSong.getTitle());
        existingSong.setArtist(updatedSong.getArtist());
        existingSong.setGenre(updatedSong.getGenre());

        if (audio != null && !audio.isEmpty()) {
            try {
                String filename = UUID.randomUUID() + "-" + audio.getOriginalFilename();
                Path uploadDir = Paths.get("src/main/resources/static/audio");
                Files.createDirectories(uploadDir);
                Path destination = uploadDir.resolve(filename);
                Files.copy(audio.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
                existingSong.setFilePath(filename);
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload audio file.");
            }
        }

        svc.save(existingSong);
        return ResponseEntity.ok("Song updated successfully.");
    }

    @PostMapping("/save")
    public String save(Song song, @RequestParam("audio") MultipartFile audio, Model model) {
        if (audio != null && !audio.isEmpty()) {
            try {
                String filename = UUID.randomUUID() + "-" + audio.getOriginalFilename();
                Path uploadDir = Paths.get("src/main/resources/static/audio");
                Files.createDirectories(uploadDir);

                Path destination = uploadDir.resolve(filename);
                Files.copy(audio.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

                song.setFilePath(filename);
            } catch (IOException e) {
                model.addAttribute("error", "Failed to upload audio file.");
                e.printStackTrace();
                return "songs/form";
            }
        }

        svc.save(song);
        return "redirect:/songs";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Song song = svc.findById(id);
        if (song == null) {
            model.addAttribute("error", "Song not found.");
            return "redirect:/songs";
        }
        model.addAttribute("song", song);
        return "songs/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model model) {
        Song song = svc.findById(id);
        if (song == null) {
            model.addAttribute("error", "Song not found.");
            return "redirect:/songs";
        }
        svc.delete(id);
        return "redirect:/songs";
    }

    // ✅ Optional global error handler
    @ExceptionHandler(Exception.class)
    public ModelAndView handleAllExceptions(Exception ex) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("message", ex.getMessage());
        return mav;
    }
}
