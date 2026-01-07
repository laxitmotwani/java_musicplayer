package com.music.musicplayer.controller;

import com.music.musicplayer.model.Song;
import com.music.musicplayer.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "*")
public class SongController {

    @Autowired
    private SongRepository songRepository;

    // -------------------- GET ALL SONGS --------------------
    @GetMapping
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    // -------------------- GET SONG BY ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<Song> getSong(@PathVariable Long id) {
        return songRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // -------------------- UPLOAD SONG FILE --------------------
    @PostMapping("/{id}/upload")
    public ResponseEntity<String> uploadSongFile(@PathVariable Long id,
                                                 @RequestParam("file") MultipartFile file) throws IOException {

        Optional<Song> songOpt = songRepository.findById(id);
        if (songOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Absolute project path → always correct!
        String uploadDirPath = System.getProperty("user.dir") + File.separator + "uploads";
        File uploadDir = new File(uploadDirPath);

        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Save file inside uploads folder
        String filePath = uploadDirPath + File.separator + file.getOriginalFilename();
        File destinationFile = new File(filePath);

        file.transferTo(destinationFile);

        // Save fileName in DB
        Song song = songOpt.get();
        song.setFileName(file.getOriginalFilename());
        songRepository.save(song);

        return ResponseEntity.ok("File uploaded successfully!");
    }

    // -------------------- STREAM SONG TO FRONTEND --------------------
    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSong(@PathVariable Long id) throws IOException {

        Optional<Song> songOpt = songRepository.findById(id);
        if (songOpt.isEmpty() || songOpt.get().getFileName() == null) {
            return ResponseEntity.notFound().build();
        }

        String fileName = songOpt.get().getFileName();
        String filePath = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + fileName;

        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .contentLength(file.length())
                .body(resource);
    }
}
