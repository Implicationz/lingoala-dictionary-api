package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Dictionary;
import com.lingosphinx.dictionary.domain.DictionaryEntry;
import com.lingosphinx.dictionary.domain.DictionaryHeadword;
import com.lingosphinx.dictionary.domain.Lexeme;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DictionaryEntryRepository extends JpaRepository<DictionaryEntry, Long> {
    @EntityGraph(attributePaths = {"lexeme", "lexeme.wordForms"})
    @Override
    Optional<DictionaryEntry> findById(Long id);

    @Query("""
    select 
      e.headword.id as headwordId,
      e.id as entryId,
      lw.notation as lexemeNotation,
      lp.name as lexemePartOfSpeechName,
      ww.notation as wordFormNotation,
      f.name as wordFormFormName
    from DictionaryEntry e
    join e.lexeme l
    join l.word lw
    join l.partOfSpeech lp
    join l.wordForms wf
    join wf.word ww
    join wf.form f
    where ww.notation like concat(:term, '%')
      and e.headword.dictionary = :dictionary
    """)
    List<DictionarySearchHitProjection> findSearchHitsByWordForm(Dictionary dictionary, String term);

    boolean existsByHeadwordAndLexeme(DictionaryHeadword headword, Lexeme lexeme);

}
