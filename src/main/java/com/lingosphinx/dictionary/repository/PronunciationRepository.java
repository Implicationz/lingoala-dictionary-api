package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Pronunciation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PronunciationRepository extends JpaRepository<Pronunciation, Long> {
    Optional<Pronunciation> findByText(String text);

    List<Pronunciation> findByTextIn(Collection<String> texts);
}
