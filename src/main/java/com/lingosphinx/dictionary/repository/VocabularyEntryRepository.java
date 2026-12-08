package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Vocabulary;
import com.lingosphinx.dictionary.domain.VocabularyEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VocabularyEntryRepository extends JpaRepository<VocabularyEntry, Long>, JpaSpecificationExecutor<VocabularyEntry> {
    @EntityGraph(attributePaths = {"dictionaryEntry", "dictionaryEntry.lexeme", "dictionaryEntry.lexeme.wordForms", "dictionaryEntry.lexeme.wordForms.form"})
    List<VocabularyEntry> findAllByVocabulary(Vocabulary vocabulary);


    @Query("""
    select 
      e.id as entryId,
      e.proficiency as entryProficiency,
      lw.notation as lexemeNotation,
      lp.name as lexemePartOfSpeechName,
      ww.notation as wordFormNotation,
      f.name as wordFormFormName
    from VocabularyEntry e
    join e.dictionaryEntry de
    join de.lexeme l
    join l.word lw
    join l.partOfSpeech lp
    join l.wordForms wf
    join wf.word ww
    join wf.form f
    where ww.notation like concat(:term, '%')
      and e.vocabulary = :vocabulary
    """)
    List<VocabularySearchHitProjection> findSearchHitsByWordForm(Vocabulary vocabulary, String term);
}
