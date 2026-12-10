package com.example.matthewray.sochallenge25;

import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record HaikuWord(int id, String word, PartOfSpeech partOfSpeech, int numSyllables) {
    public static enum PartOfSpeech {
        // We put these types first because we need one of each in each haiku
        NOUN(1),
        VERB(2),
        ADJECTIVE(4),
        ADVERB(8),
        // Then the others
        CONJUNCTION(16),
        DETERMINER(32),
        INTERJECTION(64),
        PREPOSITION(128),
        PRONOUN(256);

        private final int bitmaskValue;

        private PartOfSpeech(int bitmaskValue) {
            this.bitmaskValue = bitmaskValue;
        }

        public int getBitmaskValue() {
            return bitmaskValue;
        }

        public static final int REQUIRED_PARTS_BITMASK = (NOUN.bitmaskValue | VERB.bitmaskValue | ADJECTIVE.bitmaskValue
                | ADVERB.bitmaskValue);
    }

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public HaikuWord(
            @JsonProperty("id") int id,
            @JsonProperty("word") String word,
            @JsonProperty("part_of_speech") String partOfSpeech,
            @JsonProperty("syllables") int numSyllables) {
        final PartOfSpeech pos = PartOfSpeech.valueOf(partOfSpeech.toUpperCase(Locale.US));
        this(id, word, pos, numSyllables);
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName()
                + "[#" + Integer.toString(id)
                + ", \"" + word + "\""
                + ", " + partOfSpeech.toString()
                + ", " + Integer.toString(numSyllables) + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (o == null || !(o instanceof HaikuWord)) {
            return false;
        }
        final HaikuWord oWord = (HaikuWord) o;
        return (this.id == oWord.id())
                && this.word.equals(oWord.word())
                && (this.numSyllables == oWord.numSyllables())
                && this.partOfSpeech.equals(oWord.partOfSpeech());
    }
}
