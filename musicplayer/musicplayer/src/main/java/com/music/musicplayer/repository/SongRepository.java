package com.music.musicplayer.repository;

import com.music.musicplayer.model.Song;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {
}
